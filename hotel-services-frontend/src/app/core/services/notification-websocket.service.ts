import { computed, Injectable, signal, OnDestroy } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { WsNotification, NotificationResponse } from '../models/notification.model';
import { environment } from '../../../environments/environment';
import { AuthService } from './auth.service';

const API_URL = `${environment.apiUrl}/notifications`;

interface NotificationSession {
  token: string;
  departementId: number | null;
}

@Injectable({ providedIn: 'root' })
export class NotificationWebSocketService implements OnDestroy {
  // ── Signaux réactifs ───────────────────────────────────────────────────────
  private readonly session = signal<NotificationSession | null>(null);
  private readonly messages = signal<WsNotification[]>([]);
  private readonly unread = signal(0);
  private readonly socketConnected = signal(false);
  readonly notifications = computed(() => this.isCurrentSession(this.session()) ? this.messages() : []);
  readonly unreadCount = computed(() => this.isCurrentSession(this.session()) ? this.unread() : 0);
  readonly connected = computed(() => this.isCurrentSession(this.session()) && this.socketConnected());

  private ws: WebSocket | null = null;
  private reconnectTimer: ReturnType<typeof setTimeout> | null = null;

  constructor(private http: HttpClient, private auth: AuthService) {}

  private isCurrentSession(session: NotificationSession | null): session is NotificationSession {
    return session !== null && this.session() === session && this.auth.getToken() === session.token;
  }

  // ── Connexion ──────────────────────────────────────────────────────────────
  connect(token: string, departementId?: number | null): void {
    if (this.auth.getToken() !== token) return;
    let session = this.session();
    if (session?.token !== token) {
      this.disconnect();
      session = { token, departementId: departementId ?? null };
      this.session.set(session);
    }

    // Charger immédiatement l'historique et le compteur depuis la BDD
    this.loadHistory();

    // Ouvrir le socket s'il n'est pas déjà actif
    if (!this.ws || this.ws.readyState === WebSocket.CLOSED || this.ws.readyState === WebSocket.CLOSING) {
      this.openSocket(session);
    }
  }

  loadHistory(): void {
    const session = this.session();
    if (!this.isCurrentSession(session)) return;

    this.fetchHistory().subscribe({
      next: (history) => {
        if (!this.isCurrentSession(session) || !Array.isArray(history)) return;
        const items: WsNotification[] = history.map(h => ({
          idNotification: h.idNotification,
          type: h.type || 'NOTIFICATION',
          titre: h.titre,
          message: h.message,
          idDemande: h.idDemande,
          referenceDemande: h.referenceDemande,
          timestamp: h.dateCreation,
          read: !!h.dateLecture,
        }));
        // La réponse HTTP peut arriver après un événement WebSocket reçu à la
        // connexion. Fusionner pour ne pas faire disparaître cette notification.
        const knownIds = new Set(items.map(item => item.idNotification));
        const liveItems = this.messages().filter(item => {
          if (item.idNotification) return !knownIds.has(item.idNotification);
          return !items.some(saved => saved.titre === item.titre
            && saved.message === item.message
            && saved.idDemande === item.idDemande);
        });
        this.messages.set([...liveItems, ...items].slice(0, 100));
      },
      error: (err) => console.warn('Notifications history fetch error:', err)
    });

    this.fetchUnreadCount().subscribe({
      next: (count) => {
        if (this.isCurrentSession(session)) this.unread.set(count);
      },
      error: () => {}
    });
  }

  private openSocket(session: NotificationSession): void {
    if (!this.isCurrentSession(session)) return;

    const url = new URL(environment.notificationWebSocketUrl, window.location.href);
    url.protocol = url.protocol === 'https:' ? 'wss:' : url.protocol === 'http:' ? 'ws:' : url.protocol;
    url.searchParams.set('token', session.token);
    if (session.departementId) url.searchParams.set('departementId', String(session.departementId));

    let socket: WebSocket;
    try {
      socket = new WebSocket(url.toString());
    } catch {
      this.scheduleReconnect(session);
      return;
    }
    this.ws = socket;
    const isCurrentSocket = () => this.ws === socket && this.isCurrentSession(session);

    socket.onopen = () => {
      if (!isCurrentSocket()) return;
      this.socketConnected.set(true);
      this.clearReconnectTimer();
      // Récupérer les notifications reçues pendant une coupure réseau.
      this.loadHistory();
    };

    socket.onmessage = (evt: MessageEvent<string>) => {
      if (!isCurrentSocket()) return;
      try {
        const data: WsNotification = JSON.parse(evt.data);
        if (data.type === 'CONNECTED') {
          this.socketConnected.set(true);
          return;
        }
        if (data.type === 'PONG') return;

        // Nouvelle notification reçue en temps réel
        this.messages.update(list => [{ ...data, read: false }, ...list].slice(0, 100));
        this.unread.update(n => n + 1);
      } catch {
        // Ignorer les trames mal formatées
      }
    };

    socket.onerror = () => {
      if (isCurrentSocket()) this.socketConnected.set(false);
    };

    socket.onclose = () => {
      if (!isCurrentSocket()) return;
      this.ws = null;
      this.socketConnected.set(false);
      this.scheduleReconnect(session);
    };
  }

  disconnect(): void {
    this.session.set(null);
    this.clearReconnectTimer();
    const socket = this.ws;
    this.ws = null;
    socket?.close();
    this.socketConnected.set(false);
    this.messages.set([]);
    this.unread.set(0);
  }

  markAllRead(): void {
    if (!this.isCurrentSession(this.session())) return;
    this.messages.update(list => list.map(n => ({ ...n, read: true })));
    this.unread.set(0);
    this.http.patch(`${API_URL}/mark-all-read`, {}).subscribe({
      error: (e) => console.warn('markAllRead error:', e)
    });
  }

  markOneRead(notif: WsNotification): void {
    if (!this.isCurrentSession(this.session()) || notif.read || !this.messages().includes(notif)) return;
    this.messages.update(list => list.map(item => item === notif ? { ...item, read: true } : item));
    this.unread.update(n => Math.max(0, n - 1));
    if (notif.idNotification) {
      this.http.patch(`${API_URL}/${notif.idNotification}/read`, {}).subscribe({
        error: (e) => console.warn('markOneRead error:', e)
      });
    }
  }

  // ── API REST complémentaire ────────────────────────────────────────────────
  fetchHistory(): Observable<NotificationResponse[]> {
    return this.http.get<NotificationResponse[]>(API_URL);
  }

  fetchUnreadCount(): Observable<number> {
    return this.http.get<{ unreadCount: number }>(`${API_URL}/unread-count`).pipe(
      map(res => res?.unreadCount ?? 0)
    );
  }

  private scheduleReconnect(session: NotificationSession): void {
    this.clearReconnectTimer();
    this.reconnectTimer = setTimeout(() => {
      this.openSocket(session);
    }, 4000);
  }

  private clearReconnectTimer(): void {
    if (this.reconnectTimer !== null) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
  }

  ngOnDestroy(): void {
    this.disconnect();
  }
}
