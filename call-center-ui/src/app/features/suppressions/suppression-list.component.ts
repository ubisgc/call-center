import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDialog } from '@angular/material/dialog';
import { SuppressionService } from '../../core/suppression.service';
import { SuppressionRule } from '../../core/models';
import { ConfirmDialogComponent } from '../../shared/confirm-dialog.component';
import { SuppressionFormDialogComponent } from './suppression-form-dialog.component';

@Component({
  selector: 'app-suppression-list',
  standalone: true,
  imports: [CommonModule, MatTableModule, MatButtonModule, MatIconModule],
  template: `
    <div class="page-container">
      <div class="page-header">
        <h1 class="page-title">Suppression Rules</h1>
        <button mat-flat-button (click)="newRule()" style="background:#0e2436;color:#fff">
          <mat-icon>add</mat-icon> New Rule
        </button>
      </div>
      <div class="card">
        @if (rules.length === 0) {
          <div class="empty-state">
            <mat-icon>block</mat-icon>
            <p>No suppression rules.</p>
          </div>
        } @else {
          <table mat-table [dataSource]="rules">
            <ng-container matColumnDef="teamName">
              <th mat-header-cell *matHeaderCellDef>Team</th>
              <td mat-cell *matCellDef="let r">{{r.teamName || 'All Teams'}}</td>
            </ng-container>
            <ng-container matColumnDef="alertNamePattern">
              <th mat-header-cell *matHeaderCellDef>Alert Pattern</th>
              <td mat-cell *matCellDef="let r"><code style="font-size:12px;background:#f5f6f8;padding:2px 6px;border-radius:4px">{{r.alertNamePattern}}</code></td>
            </ng-container>
            <ng-container matColumnDef="stfPattern">
              <th mat-header-cell *matHeaderCellDef>STF Pattern</th>
              <td mat-cell *matCellDef="let r">
                @if (r.stfPattern) {
                  <code style="font-size:12px;background:#f5f6f8;padding:2px 6px;border-radius:4px">{{r.stfPattern}}</code>
                } @else { <span style="color:#6b7280">–</span> }
              </td>
            </ng-container>
            <ng-container matColumnDef="reason">
              <th mat-header-cell *matHeaderCellDef>Reason</th>
              <td mat-cell *matCellDef="let r">{{r.reason}}</td>
            </ng-container>
            <ng-container matColumnDef="validFrom">
              <th mat-header-cell *matHeaderCellDef>From</th>
              <td mat-cell *matCellDef="let r" style="font-size:13px">{{r.validFrom | date:'dd/MM/yy HH:mm'}}</td>
            </ng-container>
            <ng-container matColumnDef="validUntil">
              <th mat-header-cell *matHeaderCellDef>Until</th>
              <td mat-cell *matCellDef="let r" style="font-size:13px">
                {{r.validUntil ? (r.validUntil | date:'dd/MM/yy HH:mm') : 'Indefinite'}}
              </td>
            </ng-container>
            <ng-container matColumnDef="actions">
              <th mat-header-cell *matHeaderCellDef></th>
              <td mat-cell *matCellDef="let r">
                <button mat-icon-button (click)="deleteRule(r)" title="Delete">
                  <mat-icon style="color:#dc2626">delete</mat-icon>
                </button>
              </td>
            </ng-container>
            <tr mat-header-row *matHeaderRowDef="cols"></tr>
            <tr mat-row *matRowDef="let row; columns: cols;"></tr>
          </table>
        }
      </div>
    </div>
  `
})
export class SuppressionListComponent implements OnInit {
  private suppressionService = inject(SuppressionService);
  private dialog = inject(MatDialog);

  rules: SuppressionRule[] = [];
  cols = ['teamName', 'alertNamePattern', 'stfPattern', 'reason', 'validFrom', 'validUntil', 'actions'];

  ngOnInit() { this.load(); }
  load() { this.suppressionService.getRules().subscribe(r => this.rules = r); }

  newRule() {
    this.dialog.open(SuppressionFormDialogComponent, { width: '440px' }).afterClosed().subscribe(result => {
      if (result) this.suppressionService.createRule(result).subscribe(() => this.load());
    });
  }

  deleteRule(rule: SuppressionRule) {
    this.dialog.open(ConfirmDialogComponent, {
      data: { message: `Delete suppression rule for "${rule.alertNamePattern}"?` }
    }).afterClosed().subscribe(ok => {
      if (ok) this.suppressionService.deleteRule(rule.id).subscribe(() => this.load());
    });
  }
}
