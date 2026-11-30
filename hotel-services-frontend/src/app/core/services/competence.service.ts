import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Competence, EmployeCompetence, ServiceCompetence } from '../models/competence.model';

@Injectable({ providedIn: 'root' })
export class CompetenceService {
  private readonly apiUrl = `${environment.apiUrl}/competences`;
  private readonly usersUrl = `${environment.apiUrl}/admin/utilisateurs`;

  constructor(private http: HttpClient) {}

  getAll(): Observable<Competence[]> { return this.http.get<Competence[]>(this.apiUrl); }
  create(data: Pick<Competence, 'nom' | 'description'>): Observable<Competence> {
    return this.http.post<Competence>(this.apiUrl, data);
  }
  update(id: number, data: Pick<Competence, 'nom' | 'description'>): Observable<Competence> {
    return this.http.put<Competence>(`${this.apiUrl}/${id}`, data);
  }
  delete(id: number): Observable<void> { return this.http.delete<void>(`${this.apiUrl}/${id}`); }
  getForEmployee(userId: number): Observable<EmployeCompetence[]> {
    return this.http.get<EmployeCompetence[]>(`${this.usersUrl}/${userId}/competences`);
  }
  assignToEmployee(userId: number, data: { idCompetence: number; niveau: string; certification?: string; dateExpiration?: string }): Observable<EmployeCompetence> {
    return this.http.post<EmployeCompetence>(`${this.usersUrl}/${userId}/competences`, data);
  }
  removeFromEmployee(userId: number, competenceId: number): Observable<void> {
    return this.http.delete<void>(`${this.usersUrl}/${userId}/competences/${competenceId}`);
  }
  getForService(serviceId: number): Observable<ServiceCompetence[]> {
    return this.http.get<ServiceCompetence[]>(`${environment.apiUrl}/services/${serviceId}/competences`);
  }
  requireForService(serviceId: number, data: { idCompetence: number; niveauMinimum: string; obligatoire: boolean }): Observable<ServiceCompetence> {
    return this.http.post<ServiceCompetence>(`${environment.apiUrl}/services/${serviceId}/competences`, data);
  }
  removeFromService(serviceId: number, competenceId: number): Observable<void> {
    return this.http.delete<void>(`${environment.apiUrl}/services/${serviceId}/competences/${competenceId}`);
  }
}
