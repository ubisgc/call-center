import { Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-suppression-form-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>New Suppression Rule</h2>
    <mat-dialog-content>
      <form [formGroup]="form" style="display:flex;flex-direction:column;gap:8px;padding-top:8px;min-width:340px">
        <mat-form-field appearance="outline">
          <mat-label>Team Name (optional, blank = all teams)</mat-label>
          <input matInput formControlName="teamName" placeholder="payments" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Alert Name Pattern (regex)</mat-label>
          <input matInput formControlName="alertNamePattern" placeholder=".*disk.*" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>STF Pattern (optional regex)</mat-label>
          <input matInput formControlName="stfPattern" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Reason</mat-label>
          <input matInput formControlName="reason" placeholder="Planned maintenance" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Valid From</mat-label>
          <input matInput formControlName="validFrom" type="datetime-local" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Valid Until (optional)</mat-label>
          <input matInput formControlName="validUntil" type="datetime-local" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancel</button>
      <button mat-flat-button [disabled]="form.invalid" (click)="submit()"
        style="background:#0e2436;color:#fff">Create Rule</button>
    </mat-dialog-actions>
  `
})
export class SuppressionFormDialogComponent {
  private ref = inject(MatDialogRef<SuppressionFormDialogComponent>);
  form = inject(FormBuilder).nonNullable.group({
    teamName: [''],
    alertNamePattern: ['', Validators.required],
    stfPattern: [''],
    reason: ['', Validators.required],
    validFrom: ['', Validators.required],
    validUntil: ['']
  });

  submit() {
    if (this.form.valid) {
      const v = this.form.getRawValue();
      this.ref.close({
        teamName: v.teamName || null,
        alertNamePattern: v.alertNamePattern,
        stfPattern: v.stfPattern || null,
        reason: v.reason,
        validFrom: new Date(v.validFrom).toISOString(),
        validUntil: v.validUntil ? new Date(v.validUntil).toISOString() : null
      });
    }
  }
}
