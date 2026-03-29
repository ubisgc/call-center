import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { SuppressionRule } from './models';

@Injectable({ providedIn: 'root' })
export class SuppressionService {
  private http = inject(HttpClient);
  private base = environment.apiBaseUrl;

  getRules(): Observable<SuppressionRule[]> {
    return this.http.get<SuppressionRule[]>(`${this.base}/admin/suppressions`);
  }
  createRule(body: Omit<SuppressionRule, 'id'>): Observable<SuppressionRule> {
    return this.http.post<SuppressionRule>(`${this.base}/admin/suppressions`, body);
  }
  deleteRule(id: string): Observable<void> {
    return this.http.delete<void>(`${this.base}/admin/suppressions/${id}`);
  }
}
