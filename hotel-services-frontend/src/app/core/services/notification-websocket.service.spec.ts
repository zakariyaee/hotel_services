import { signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Subject } from 'rxjs';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { NotificationResponse } from '../models/notification.model';
import { AuthService } from './auth.service';
import { NotificationWebSocketService } from './notification-websocket.service';

describe('NotificationWebSocketService', () => {
  afterEach(() => vi.unstubAllGlobals());

  it('isole les messages, le compteur et les réponses en vol entre deux comptes', () => {
    const sockets: TestSocket[] = [];
    class TestSocket {
      static readonly CLOSED = 3;
      static readonly CLOSING = 2;
      readonly readyState = 1;
      readonly close = vi.fn();
      onmessage?: (event: { data: string }) => void;

      constructor() {
        sockets.push(this);
      }

      emit(type: string, titre: string) {
        this.onmessage?.({ data: JSON.stringify({ type, titre }) });
      }
    }
    vi.stubGlobal('WebSocket', TestSocket);

    const activeToken = signal('client');
    const auth = { getToken: activeToken } as unknown as AuthService;
    const clientHistory = new Subject<NotificationResponse[]>();
    const personnelHistory = new Subject<NotificationResponse[]>();
    const clientCount = new Subject<{ unreadCount: number }>();
    const personnelCount = new Subject<{ unreadCount: number }>();
    const http = {
      get: vi.fn()
        .mockReturnValueOnce(clientHistory)
        .mockReturnValueOnce(clientCount)
        .mockReturnValueOnce(personnelHistory)
        .mockReturnValueOnce(personnelCount)
    } as unknown as HttpClient;

    const service = new NotificationWebSocketService(http, auth);
    service.connect('client');
    sockets[0].emit('DEMANDE_CREEE_CLIENT', 'Demande confirmée');
    expect(service.unreadCount()).toBe(1);
    expect(service.notifications()).toHaveLength(1);

    activeToken.set('personnel');
    expect(service.notifications()).toEqual([]);
    expect(service.unreadCount()).toBe(0);

    service.connect('personnel');
    expect(sockets[0].close).toHaveBeenCalledOnce();
    expect(sockets).toHaveLength(2);
    sockets[0].emit('TACHE_ASSIGNEE_CLIENT', 'Demande assignée');
    clientHistory.next([{ idNotification: 1, titre: 'Demande confirmée' } as NotificationResponse]);
    clientCount.next({ unreadCount: 99 });
    expect(service.notifications()).toEqual([]);
    expect(service.unreadCount()).toBe(0);

    sockets[1].emit('RETARD', 'Demande en retard');
    expect(service.notifications().map(notification => notification.titre)).toEqual(['Demande en retard']);
    expect(service.unreadCount()).toBe(1);
    service.disconnect();
  });
});
