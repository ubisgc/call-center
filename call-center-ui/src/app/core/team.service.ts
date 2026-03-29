import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Team, TeamMember, OnCallEntry } from './models';

@Injectable({ providedIn: 'root' })
export class TeamService {
  private http = inject(HttpClient);
  private base = environment.apiBaseUrl;

  getTeams(): Observable<Team[]> { return this.http.get<Team[]>(`${this.base}/admin/teams`); }
  getTeam(id: string): Observable<Team> { return this.http.get<Team>(`${this.base}/admin/teams/${id}`); }
  createTeam(body: { name: string; displayName: string; callCapPerHour: number }): Observable<Team> {
    return this.http.post<Team>(`${this.base}/admin/teams`, body);
  }
  updateTeam(id: string, body: { displayName?: string; callCapPerHour?: number }): Observable<Team> {
    return this.http.put<Team>(`${this.base}/admin/teams/${id}`, body);
  }
  deleteTeam(id: string): Observable<void> { return this.http.delete<void>(`${this.base}/admin/teams/${id}`); }

  addMember(teamId: string, body: { name: string; phone: string; role: string }): Observable<TeamMember> {
    return this.http.post<TeamMember>(`${this.base}/admin/teams/${teamId}/members`, body);
  }
  removeMember(teamId: string, memberId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/admin/teams/${teamId}/members/${memberId}`);
  }

  getOnCall(teamId: string): Observable<OnCallEntry[]> {
    return this.http.get<OnCallEntry[]>(`${this.base}/admin/teams/${teamId}/oncall`);
  }
  addOnCall(teamId: string, body: { memberId: string; validFrom: string; validUntil?: string }): Observable<void> {
    return this.http.post<void>(`${this.base}/admin/teams/${teamId}/oncall`, body);
  }
  removeOnCall(teamId: string, entryId: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/admin/teams/${teamId}/oncall/${entryId}`);
  }
}
