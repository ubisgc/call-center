import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Incident, IncidentPage } from './models';

@Injectable({ providedIn: 'root' })
export class IncidentService {
  private http = inject(HttpClient);
  private base = environment.apiBaseUrl;

  getIncidents(params: { team?: string; status?: string; page?: number; size?: number }): Observable<IncidentPage> {
    let p = new HttpParams()
      .set('page', params.page ?? 0)
      .set('size', params.size ?? 20);
    if (params.team) p = p.set('team', params.team);
    if (params.status) p = p.set('status', params.status);
    return this.http.get<IncidentPage>(`${this.base}/admin/incidents`, { params: p });
  }

  getIncident(id: string): Observable<Incident> {
    return this.http.get<Incident>(`${this.base}/admin/incidents/${id}`);
  }

  acknowledge(id: string, acknowledgedBy: string): Observable<void> {
    return this.http.post<void>(`${this.base}/admin/incidents/${id}/acknowledge`, { acknowledgedBy });
  }
}
