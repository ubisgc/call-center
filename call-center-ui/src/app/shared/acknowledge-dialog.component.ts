import { Component, OnInit, inject } from '@angular/core';
import { MatDialogModule, MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { TeamService } from '../core/team.service';
import { TeamMember } from '../core/models';

@Component({
  selector: 'app-acknowledge-dialog',
  standalone: true,
  imports: [MatDialogModule, MatFormFieldModule, MatSelectModule, MatButtonModule, FormsModule],
  template: `
    <h2 mat-dialog-title>Acknowledge</h2>
    <mat-dialog-content>
      <mat-form-field appearance="outline" style="width:100%;padding-top:8px">
        <mat-label>Acknowledged by</mat-label>
        <mat-select [(ngModel)]="selectedMemberName">
          @for (m of members; track m.id) {
            <mat-option [value]="m.name">{{m.name}}</mat-option>
          }
        </mat-select>
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancel</button>
      <button mat-flat-button [disabled]="!selectedMemberName" (click)="confirm()"
        style="background:#0e2436;color:#fff">Confirm</button>
    </mat-dialog-actions>
  `
})
export class AcknowledgeDialogComponent implements OnInit {
  private teamService = inject(TeamService);
  private ref = inject(MatDialogRef<AcknowledgeDialogComponent>);
  private data = inject<{ teamName: string }>(MAT_DIALOG_DATA);

  members: TeamMember[] = [];
  selectedMemberName = '';

  ngOnInit() {
    this.teamService.getTeams().subscribe(teams => {
      const team = teams.find(t => t.name === this.data.teamName);
      this.members = team?.members ?? [];
    });
  }

  confirm() { this.ref.close(this.selectedMemberName); }
}
