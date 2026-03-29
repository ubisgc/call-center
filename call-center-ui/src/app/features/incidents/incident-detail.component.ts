import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { IncidentService } from '../../core/incident.service';
import { Incident } from '../../core/models';

import { BadgeComponent } from '../../shared/badge.component';

@Component({
  selector: 'app-incident-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, MatButtonModule, MatIconModule, BadgeComponent],
  template: `
    @if (incident) {
      <div class="page-container">
        <div class="breadcrumb">
          <a routerLink="/incidents" style="color:#0e2436;text-decoration:none">Incidents</a>
          <span style="color:#6b7280;margin:0 8px">/</span>
          <span style="color:#6b7280">{{incident.alertName}}</span>
        </div>

        <div class="page-header" style="margin-top:12px">
          <h1 class="page-title">{{incident.alertName}}</h1>
          @if (incident.status === 'OPEN') {
            <button mat-flat-button (click)="acknowledge()" style="background:#0e2436;color:#fff">
              <mat-icon>check</mat-icon> Acknowledge
            </button>
          }
        </div>

        <div class="card" style="margin-bottom:24px">
          <div class="meta-grid">
            <div class="meta-item"><span class="meta-label">Status</span><app-badge [value]="incident.status" /></div>
            <div class="meta-item"><span class="meta-label">Team</span><span>{{incident.teamName}}</span></div>
            <div class="meta-item"><span class="meta-label">STF</span><span>{{incident.stf}}</span></div>
            <div class="meta-item"><span class="meta-label">Opened</span><span>{{incident.openedAt | date:'dd/MM/yyyy HH:mm:ss'}}</span></div>
            @if (incident.acknowledgedBy) {
              <div class="meta-item"><span class="meta-label">Acknowledged By</span><span>{{incident.acknowledgedBy}}</span></div>
              <div class="meta-item"><span class="meta-label">Acknowledged At</span><span>{{incident.acknowledgedAt | date:'dd/MM/yyyy HH:mm:ss'}}</span></div>
            }
            <div class="meta-item full-width"><span class="meta-label">Description</span><span>{{incident.description}}</span></div>
          </div>
        </div>

        <div class="card">
          <h2 style="margin:0 0 20px;font-size:15px;font-weight:700;color:#0e2436">
            Call Attempts ({{incident.attempts.length}})
          </h2>
          @if (incident.attempts.length === 0) {
            <div class="empty-state"><mat-icon>phone_disabled</mat-icon><p>No call attempts yet.</p></div>
          } @else {
            <div class="timeline">
              @for (a of incident.attempts; track a.id) {
                <div class="timeline-item">
                  <div class="timeline-dot">#{{a.attemptNumber}}</div>
                  <div class="timeline-content">
                    <div class="timeline-header">
                      <app-badge [value]="a.outcome" [label]="a.outcome.replace('_',' ')" />
                      <span class="timeline-name">{{a.targetName}}</span>
                      <span class="timeline-phone" style="font-family:monospace;font-size:12px;color:#6b7280">{{a.targetPhone}}</span>
                    </div>
                    <div class="timeline-meta">
                      <span>{{a.initiatedAt | date:'dd/MM HH:mm:ss'}}</span>
                      @if (a.durationSeconds != null) { <span>· {{a.durationSeconds}}s</span> }
                      @if (a.dtmfResponse) { <span>· DTMF: <code>{{a.dtmfResponse}}</code></span> }
                    </div>
                  </div>
                </div>
              }
            </div>
          }
        </div>
      </div>
    }
  `,
  styles: [`
    .breadcrumb { font-size: 14px; }
    .meta-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 16px; }
    .meta-item { display: flex; flex-direction: column; gap: 4px; }
    .meta-item.full-width { grid-column: 1/-1; }
    .meta-label { font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px; color: #6b7280; }
    .timeline { display: flex; flex-direction: column; gap: 0; }
    .timeline-item { display: flex; gap: 16px; padding: 16px 0; border-bottom: 1px solid #eeeeee; }
    .timeline-item:last-child { border-bottom: none; }
    .timeline-dot { width: 32px; height: 32px; min-width: 32px; border-radius: 50%; background: #0e2436; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 11px; font-weight: 700; }
    .timeline-content { flex: 1; }
    .timeline-header { display: flex; align-items: center; gap: 10px; margin-bottom: 4px; flex-wrap: wrap; }
    .timeline-name { font-weight: 600; }
    .timeline-meta { font-size: 12px; color: #6b7280; display: flex; gap: 8px; }
  `]
})
export class IncidentDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private incidentService = inject(IncidentService);

  incident?: Incident;

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.incidentService.getIncident(id).subscribe(i => this.incident = i);
  }

  acknowledge() {
    if (!this.incident) return;
    const name = prompt('Acknowledged by:');
    if (name) {
      this.incidentService.acknowledge(this.incident.id, name).subscribe(() => {
        const id = this.route.snapshot.paramMap.get('id')!;
        this.incidentService.getIncident(id).subscribe(i => this.incident = i);
      });
    }
  }
}
