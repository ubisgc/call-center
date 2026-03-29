import { Component, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-team-form-dialog',
  standalone: true,
  imports: [ReactiveFormsModule, MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
    <h2 mat-dialog-title>New Team</h2>
    <mat-dialog-content>
      <form [formGroup]="form" style="display:flex;flex-direction:column;gap:8px;padding-top:8px">
        <mat-form-field appearance="outline">
          <mat-label>Name (identifier)</mat-label>
          <input matInput formControlName="name" placeholder="payments" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Display Name</mat-label>
          <input matInput formControlName="displayName" placeholder="Payments Team" />
        </mat-form-field>
        <mat-form-field appearance="outline">
          <mat-label>Call Cap / Hour</mat-label>
          <input matInput formControlName="callCapPerHour" type="number" min="1" placeholder="5" />
        </mat-form-field>
      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancel</button>
      <button mat-flat-button [disabled]="form.invalid" (click)="submit()"
        style="background:#0e2436;color:#fff">Create</button>
    </mat-dialog-actions>
  `
})
export class TeamFormDialogComponent {
  private ref = inject(MatDialogRef<TeamFormDialogComponent>);
  form = inject(FormBuilder).nonNullable.group({
    name: ['', Validators.required],
    displayName: ['', Validators.required],
    callCapPerHour: [5, [Validators.required, Validators.min(1)]]
  });

  submit() {
    if (this.form.valid) this.ref.close(this.form.getRawValue());
  }
}
