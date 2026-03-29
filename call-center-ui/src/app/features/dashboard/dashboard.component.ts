import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { IncidentService } from '../../core/incident.service';
import { Incident } from '../../core/models';
import { BadgeComponent } from '../../shared/badge.component';
import { IncidentActionsService } from '../../shared/incident-actions.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, MatTableModule, MatButtonModule, MatIconModule, BadgeComponent],
  template: `
    <div class="page-container">
      <div class="page-header">
        <h1 class="page-title">Dashboard</h1>
      </div>

      <div class="summary-row">
        <div class="summary-card open-card">
          <div class="summary-count">{{openCount}}</div>
          <div class="summary-label">Open Incidents</div>
          <mat-icon class="summary-icon">warning_amber</mat-icon>
        </div>
        <div class="summary-card ack-card">
          <div class="summary-count">{{ackCount}}</div>
          <div class="summary-label">Acknowledged</div>
          <mat-icon class="summary-icon">check_circle</mat-icon>
        </div>
        <div class="summary-card resolved-card">
          <div class="summary-count">{{resolvedCount}}</div>
          <div class="summary-label">Resolved</div>
          <mat-icon class="summary-icon">task_alt</mat-icon>
        </div>
      </div>

      <div class="card" style="margin-top:24px">
        <h2 style="margin:0 0 16px;font-size:16px;font-weight:700;color:#0e2436">Recent Open Incidents</h2>
        @if (openIncidents.length === 0) {
          <div class="empty-state">
            <mat-icon>check_circle</mat-icon>
            <p>No open incidents</p>
          </div>
        } @else {
          <table mat-table [dataSource]="openIncidents">
            <ng-container matColumnDef="alertName">
              <th mat-header-cell *matHeaderCellDef>Alert</th>
              <td mat-cell *matCellDef="let i">{{i.alertName}}</td>
            </ng-container>
            <ng-container matColumnDef="teamName">
              <th mat-header-cell *matHeaderCellDef>Team</th>
              <td mat-cell *matCellDef="let i">{{i.teamName}}</td>
            </ng-container>
            <ng-container matColumnDef="status">
              <th mat-header-cell *matHeaderCellDef>Status</th>
              <td mat-cell *matCellDef="let i"><app-badge [value]="i.status" /></td>
            </ng-container>
            <ng-container matColumnDef="openedAt">
              <th mat-header-cell *matHeaderCellDef>Opened</th>
              <td mat-cell *matCellDef="let i">{{i.openedAt | date:'dd/MM/yyyy HH:mm'}}</td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef></th>
              <td mat-cell *matCellDef="let i">
                <button mat-flat-button style="background:#0e2436;color:#fff;font-size:12px;height:32px"
                  (click)="acknowledge(i, $event)">Acknowledge</button>
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="cols"></tr>
            <tr mat-row *matRowDef="let row; columns: cols;" [routerLink]="['/incidents', row.id]" style="cursor:pointer"></tr>
          </table>
        }
      </div>
    </div>
  `,
  styles: [`
    .summary-row { display: flex; gap: 16px; }
    .summary-card {
      flex: 1; border-radius: 8px; padding: 20px 24px; position: relative; overflow: hidden;
      box-shadow: 0 1px 3px rgba(0,0,0,0.08); color: #fff;
    }
    .open-card { background: #dc2626; }
    .ack-card { background: #d97706; }
    .resolved-card { background: #16a34a; }
    .summary-count { font-size: 40px; font-weight: 700; line-height: 1; }
    .summary-label { font-size: 14px; margin-top: 4px; opacity: 0.9; }
    .summary-icon { position: absolute; right: 20px; top: 50%; transform: translateY(-50%); font-size: 40px; width: 40px; height: 40px; opacity: 0.25; }
  `]
})
export class DashboardComponent implements OnInit {
  private incidentService = inject(IncidentService);
  private incidentActions = inject(IncidentActionsService);
  private dialog = inject(MatDialog);

  openIncidents: Incident[] = [];
  openCount = 0;
  ackCount = 0;
  resolvedCount = 0;
  cols = ['alertName', 'teamName', 'status', 'openedAt', 'actions'];

  ngOnInit() {
    this.incidentService.getIncidents({ status: 'OPEN', size: 10 }).subscribe(p => {
      this.openCount = p.totalElements;
      this.openIncidents = p.content;
    });
    this.incidentService.getIncidents({ status: 'ACKNOWLEDGED', size: 1 }).subscribe(p => this.ackCount = p.totalElements);
    this.incidentService.getIncidents({ status: 'RESOLVED', size: 1 }).subscribe(p => this.resolvedCount = p.totalElements);
  }

  acknowledge(incident: Incident, event: Event) {
    this.incidentActions.acknowledge(incident, event, () => this.ngOnInit());
  }
}
