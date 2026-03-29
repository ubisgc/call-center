import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { TeamService } from '../../core/team.service';
import { Team } from '../../core/models';
import { TeamFormDialogComponent } from './team-form-dialog.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';

@Component({
  selector: 'app-team-list',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule, MatIconModule],
  template: `
    <div class="page-container">
      <div class="page-header">
        <h1 class="page-title">Teams</h1>
        <button mat-flat-button (click)="createTeam()" style="background:#0e2436;color:#fff">
          <mat-icon>add</mat-icon> New Team
        </button>
      </div>
      <div class="card">
        @if (teams.length === 0) {
          <div class="empty-state">
            <mat-icon>groups</mat-icon>
            <p>No teams yet. Create your first team.</p>
          </div>
        } @else {
          <table mat-table [dataSource]="teams">
            <ng-container matColumnDef="displayName">
              <th mat-header-cell *matHeaderCellDef>Display Name</th>
              <td mat-cell *matCellDef="let t" style="font-weight:600">{{t.displayName}}</td>
            </ng-container>
            <ng-container matColumnDef="name">
              <th mat-header-cell *matHeaderCellDef>Identifier</th>
              <td mat-cell *matCellDef="let t"><code style="font-size:12px;background:#f5f6f8;padding:2px 6px;border-radius:4px">{{t.name}}</code></td>
            </ng-container>
            <ng-container matColumnDef="callCapPerHour">
              <th mat-header-cell *matHeaderCellDef>Call Cap/hr</th>
              <td mat-cell *matCellDef="let t">{{t.callCapPerHour}}</td>
            </ng-container>
            <ng-container matColumnDef="members">
              <th mat-header-cell *matHeaderCellDef>Members</th>
              <td mat-cell *matCellDef="let t">{{t.members.length}}</td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef></th>
              <td mat-cell *matCellDef="let t" (click)="$event.stopPropagation()">
                <button mat-icon-button (click)="deleteTeam(t, $event)" title="Delete">
                  <mat-icon style="color:#dc2626">delete</mat-icon>
                </button>
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="cols"></tr>
            <tr mat-row *matRowDef="let row; columns: cols;" (click)="openTeam(row)" style="cursor:pointer"></tr>
          </table>
        }
      </div>
    </div>
  `
})
export class TeamListComponent implements OnInit {
  private teamService = inject(TeamService);
  private dialog = inject(MatDialog);
  private router = inject(Router);

  teams: Team[] = [];
  cols = ['displayName', 'name', 'callCapPerHour', 'members', 'actions'];

  ngOnInit() { this.load(); }

  load() { this.teamService.getTeams().subscribe(t => this.teams = t); }

  openTeam(team: Team) { this.router.navigate(['/teams', team.id]); }

  createTeam() {
    this.dialog.open(TeamFormDialogComponent, { width: '400px' }).afterClosed().subscribe(result => {
      if (result) this.teamService.createTeam(result).subscribe(() => this.load());
    });
  }

  deleteTeam(team: Team, event: Event) {
    event.stopPropagation();
    this.dialog.open(ConfirmDialogComponent, {
      data: { message: `Delete team "${team.displayName}"?` }
    }).afterClosed().subscribe(ok => {
      if (ok) this.teamService.deleteTeam(team.id).subscribe(() => this.load());
    });
  }
}
