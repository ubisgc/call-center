import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatDialog } from '@angular/material/dialog';
import { TeamService } from '../../core/team.service';
import { Team, OnCallEntry } from '../../core/models';
import { BadgeComponent } from '../../shared/badge.component';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';
import { AddMemberDialogComponent } from './add-member-dialog.component';
import { AddOnCallDialogComponent } from './add-oncall-dialog.component';

@Component({
  selector: 'app-team-detail',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, MatTableModule, MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule, BadgeComponent],
  template: `
    @if (team) {
      <div class="page-container">
        <div class="breadcrumb">
          <a routerLink="/teams" style="color:#0e2436;text-decoration:none">Teams</a>
          <span style="color:#6b7280;margin:0 8px">/</span>
          <span style="color:#6b7280">{{team.displayName}}</span>
        </div>

        <div class="page-header" style="margin-top:12px">
          <h1 class="page-title">{{team.displayName}}</h1>
        </div>

        <!-- Edit team -->
        <div class="card" style="margin-bottom:24px">
          <h2 style="margin:0 0 16px;font-size:15px;font-weight:700;color:#0e2436">Team Settings</h2>
          <div style="display:flex;gap:16px;align-items:flex-end;flex-wrap:wrap">
            <mat-form-field appearance="outline" style="flex:1;min-width:200px">
              <mat-label>Display Name</mat-label>
              <input matInput [(ngModel)]="editDisplayName" />
            </mat-form-field>
            <mat-form-field appearance="outline" style="width:160px">
              <mat-label>Call Cap / Hour</mat-label>
              <input matInput [(ngModel)]="editCallCap" type="number" min="1" />
            </mat-form-field>
            <button mat-flat-button (click)="saveTeam()" style="background:#0e2436;color:#fff;margin-bottom:22px">Save</button>
          </div>
        </div>

        <!-- Members -->
        <div class="card" style="margin-bottom:24px">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
            <h2 style="margin:0;font-size:15px;font-weight:700;color:#0e2436">Members</h2>
            <button mat-flat-button (click)="addMember()" style="background:#0e2436;color:#fff">
              <mat-icon>person_add</mat-icon> Add Member
            </button>
          </div>
          @if (team.members.length === 0) {
            <div class="empty-state"><mat-icon>person_off</mat-icon><p>No members yet.</p></div>
          } @else {
            <table mat-table [dataSource]="team.members">
              <ng-container matColumnDef="name">
                <th mat-header-cell *matHeaderCellDef>Name</th>
                <td mat-cell *matCellDef="let m" style="font-weight:600">{{m.name}}</td>
              </ng-container>
              <ng-container matColumnDef="role">
                <th mat-header-cell *matHeaderCellDef>Role</th>
                <td mat-cell *matCellDef="let m"><app-badge [value]="m.role" [label]="m.role.replace('_', ' ')" /></td>
              </ng-container>
              <ng-container matColumnDef="phone">
                <th mat-header-cell *matHeaderCellDef>Phone</th>
                <td mat-cell *matCellDef="let m" style="font-family:monospace;font-size:13px">{{m.maskedPhone}}</td>
              </ng-container>
              <ng-container matColumnDef="actions">
                <th mat-header-cell *matHeaderCellDef></th>
                <td mat-cell *matCellDef="let m">
                  <button mat-icon-button (click)="removeMember(m.id)" title="Remove"><mat-icon style="color:#dc2626">person_remove</mat-icon></button>
                </td>
              </ng-container>
              <tr mat-header-row *matHeaderRowDef="memberCols"></tr>
              <tr mat-row *matRowDef="let row; columns: memberCols;"></tr>
            </table>
          }
        </div>

        <!-- On-Call Schedule -->
        <div class="card">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
            <h2 style="margin:0;font-size:15px;font-weight:700;color:#0e2436">On-Call Schedule</h2>
            <button mat-flat-button (click)="addOnCall()" style="background:#0e2436;color:#fff">
              <mat-icon>schedule</mat-icon> Add Entry
            </button>
          </div>
          @if (onCallEntries.length === 0) {
            <div class="empty-state"><mat-icon>event_busy</mat-icon><p>No on-call entries.</p></div>
          } @else {
            <table mat-table [dataSource]="onCallEntries">
              <ng-container matColumnDef="member">
                <th mat-header-cell *matHeaderCellDef>Member</th>
                <td mat-cell *matCellDef="let e" style="font-weight:600">{{e.member.name}}</td>
              </ng-container>
              <ng-container matColumnDef="from">
                <th mat-header-cell *matHeaderCellDef>From</th>
                <td mat-cell *matCellDef="let e">{{e.validFrom | date:'dd/MM/yyyy HH:mm'}}</td>
              </ng-container>
              <ng-container matColumnDef="until">
                <th mat-header-cell *matHeaderCellDef>Until</th>
                <td mat-cell *matCellDef="let e">{{e.validUntil ? (e.validUntil | date:'dd/MM/yyyy HH:mm') : 'Indefinite'}}</td>
              </ng-container>
              <ng-container matColumnDef="actions">
                <th mat-header-cell *matHeaderCellDef></th>
                <td mat-cell *matCellDef="let e">
                  <button mat-icon-button (click)="removeOnCall(e.id)" title="Remove"><mat-icon style="color:#dc2626">delete</mat-icon></button>
                </td>
              </ng-container>
              <tr mat-header-row *matHeaderRowDef="onCallCols"></tr>
              <tr mat-row *matRowDef="let row; columns: onCallCols;"></tr>
            </table>
          }
        </div>
      </div>
    }
  `,
  styles: [`.breadcrumb { font-size: 14px; }`]
})
export class TeamDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private teamService = inject(TeamService);
  private dialog = inject(MatDialog);

  team?: Team;
  onCallEntries: OnCallEntry[] = [];
  editDisplayName = '';
  editCallCap = 5;
  memberCols = ['name', 'role', 'phone', 'actions'];
  onCallCols = ['member', 'from', 'until', 'actions'];
  private teamId = '';

  ngOnInit() {
    this.teamId = this.route.snapshot.paramMap.get('id')!;
    this.loadTeam();
    this.loadOnCall();
  }

  private loadTeam() {
    this.teamService.getTeam(this.teamId).subscribe(t => {
      this.team = t;
      this.editDisplayName = t.displayName;
      this.editCallCap = t.callCapPerHour;
    });
  }

  private loadOnCall() {
    this.teamService.getOnCall(this.teamId).subscribe(e => this.onCallEntries = e);
  }

  saveTeam() {
    if (!this.team) return;
    this.teamService.updateTeam(this.team.id, {
      displayName: this.editDisplayName,
      callCapPerHour: this.editCallCap
    }).subscribe(() => this.loadTeam());
  }

  addMember() {
    this.dialog.open(AddMemberDialogComponent, { width: '400px' }).afterClosed().subscribe(result => {
      if (result) this.teamService.addMember(this.teamId, result).subscribe(() => this.loadTeam());
    });
  }

  removeMember(memberId: string) {
    this.dialog.open(ConfirmDialogComponent, { data: { message: 'Remove this member?' } })
      .afterClosed().subscribe(ok => {
        if (ok) this.teamService.removeMember(this.teamId, memberId).subscribe(() => this.loadTeam());
      });
  }

  addOnCall() {
    if (!this.team) return;
    this.dialog.open(AddOnCallDialogComponent, {
      width: '400px',
      data: { members: this.team.members }
    }).afterClosed().subscribe(result => {
      if (result) this.teamService.addOnCall(this.teamId, result).subscribe(() => this.loadOnCall());
    });
  }

  removeOnCall(entryId: string) {
    this.dialog.open(ConfirmDialogComponent, { data: { message: 'Remove this on-call entry?' } })
      .afterClosed().subscribe(ok => {
        if (ok) this.teamService.removeOnCall(this.teamId, entryId).subscribe(() => this.loadOnCall());
      });
  }
}
