import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { IncidentService } from '../../core/incident.service';
import { TeamService } from '../../core/team.service';
import { Incident, Team } from '../../core/models';
import { BadgeComponent } from '../../shared/badge.component';
import { IncidentActionsService } from '../../shared/incident-actions.service';

@Component({
  selector: 'app-incident-list',
  standalone: true,
  imports: [CommonModule, FormsModule, MatTableModule, MatPaginatorModule, MatSelectModule, MatFormFieldModule, MatButtonModule, MatIconModule, BadgeComponent],
  template: `
    <div class="page-container">
      <div class="page-header">
        <h1 class="page-title">Incidents</h1>
      </div>

      <div class="card" style="margin-bottom:16px">
        <div style="display:flex;gap:16px;flex-wrap:wrap;align-items:center">
          <mat-form-field appearance="outline" style="min-width:180px">
            <mat-label>Team</mat-label>
            <mat-select [(ngModel)]="filterTeam" (ngModelChange)="applyFilter()">
              <mat-option value="">All Teams</mat-option>
              @for (t of teams; track t.id) {
                <mat-option [value]="t.name">{{t.displayName}}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline" style="min-width:160px">
            <mat-label>Status</mat-label>
            <mat-select [(ngModel)]="filterStatus" (ngModelChange)="applyFilter()">
              <mat-option value="">All Statuses</mat-option>
              <mat-option value="OPEN">Open</mat-option>
              <mat-option value="ACKNOWLEDGED">Acknowledged</mat-option>
              <mat-option value="RESOLVED">Resolved</mat-option>
            </mat-select>
          </mat-form-field>
        </div>
      </div>

      <div class="card">
        @if (incidents.length === 0) {
          <div class="empty-state">
            <mat-icon>check_circle</mat-icon>
            <p>No incidents found.</p>
          </div>
        } @else {
          <table mat-table [dataSource]="incidents">
            <ng-container matColumnDef="alertName">
              <th mat-header-cell *matHeaderCellDef>Alert</th>
              <td mat-cell *matCellDef="let i" style="font-weight:600;max-width:200px;overflow:hidden;text-overflow:ellipsis">{{i.alertName}}</td>
            </ng-container>
            <ng-container matColumnDef="teamName">
              <th mat-header-cell *matHeaderCellDef>Team</th>
              <td mat-cell *matCellDef="let i">{{i.teamName}}</td>
            </ng-container>
            <ng-container matColumnDef="stf">
              <th mat-header-cell *matHeaderCellDef>STF</th>
              <td mat-cell *matCellDef="let i" style="font-size:12px;color:#6b7280">{{i.stf}}</td>
            </ng-container>
            <ng-container matColumnDef="status">
              <th mat-header-cell *matHeaderCellDef>Status</th>
              <td mat-cell *matCellDef="let i"><app-badge [value]="i.status" /></td>
            </ng-container>
            <ng-container matColumnDef="openedAt">
              <th mat-header-cell *matHeaderCellDef>Opened</th>
              <td mat-cell *matCellDef="let i" style="font-size:13px">{{i.openedAt | date:'dd/MM HH:mm'}}</td>
            </ng-container>
            <ng-container matColumnDef="acknowledgedBy">
              <th mat-header-cell *matHeaderCellDef>Acked By</th>
              <td mat-cell *matCellDef="let i" style="font-size:13px;color:#6b7280">{{i.acknowledgedBy || '–'}}</td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef></th>
              <td mat-cell *matCellDef="let i" (click)="$event.stopPropagation()">
                @if (i.status === 'OPEN') {
                  <button mat-flat-button style="background:#0e2436;color:#fff;font-size:11px;height:30px" (click)="acknowledge(i, $event)">
                    Acknowledge
                  </button>
                }
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="cols"></tr>
            <tr mat-row *matRowDef="let row; columns: cols;" (click)="open(row)" style="cursor:pointer"></tr>
          </table>
          <mat-paginator [length]="totalElements" [pageSize]="pageSize" [pageSizeOptions]="[10,20,50]"
            (page)="onPage($event)" showFirstLastButtons />
        }
      </div>
    </div>
  `
})
export class IncidentListComponent implements OnInit {
  private incidentService = inject(IncidentService);
  private teamService = inject(TeamService);
  private incidentActions = inject(IncidentActionsService);
  private router = inject(Router);

  incidents: Incident[] = [];
  teams: Team[] = [];
  filterTeam = '';
  filterStatus = '';
  page = 0;
  pageSize = 20;
  totalElements = 0;
  cols = ['alertName', 'teamName', 'stf', 'status', 'openedAt', 'acknowledgedBy', 'actions'];

  ngOnInit() {
    this.teamService.getTeams().subscribe(t => this.teams = t);
    this.loadIncidents();
  }

  loadIncidents() {
    this.incidentService.getIncidents({
      team: this.filterTeam || undefined,
      status: this.filterStatus || undefined,
      page: this.page,
      size: this.pageSize
    }).subscribe(p => {
      this.incidents = p.content;
      this.totalElements = p.totalElements;
    });
  }

  applyFilter() { this.page = 0; this.loadIncidents(); }
  onPage(e: PageEvent) { this.page = e.pageIndex; this.pageSize = e.pageSize; this.loadIncidents(); }
  open(i: Incident) { this.router.navigate(['/incidents', i.id]); }

  acknowledge(incident: Incident, event: Event) {
    this.incidentActions.acknowledge(incident, event, () => this.loadIncidents());
  }
}
