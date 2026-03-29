import { Component, Inject, inject } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { provideNativeDateAdapter } from '@angular/material/core';
import { TeamMember } from '../../core/models';

@Component({
  selector: 'app-add-oncall-dialog',
  standalone: true,
  providers: [provideNativeDateAdapter()],
  imports: [
    CommonModule, ReactiveFormsModule, MatDialogModule,
    MatFormFieldModule, MatInputModule, MatSelectModule,
    MatButtonModule, MatDatepickerModule
  ],
  template: `
    <h2 mat-dialog-title>Add On-Call Entry</h2>
    <mat-dialog-content>
      <form [formGroup]="form" style="display:flex;flex-direction:column;gap:12px;padding-top:8px;min-width:340px">

        <mat-form-field appearance="outline">
          <mat-label>Member</mat-label>
          <mat-select formControlName="memberId">
            @for (m of data.members; track m.id) {
              <mat-option [value]="m.id">{{m.name}}</mat-option>
            }
          </mat-select>
        </mat-form-field>

        <div style="font-size:13px;font-weight:600;color:#374151">Valid From</div>
        <div style="display:flex;gap:8px">
          <mat-form-field appearance="outline" style="flex:1">
            <mat-label>Date</mat-label>
            <input matInput [matDatepicker]="fromPicker" formControlName="validFromDate" />
            <mat-datepicker-toggle matIconSuffix [for]="fromPicker" />
            <mat-datepicker #fromPicker />
          </mat-form-field>
          <mat-form-field appearance="outline" style="width:120px">
            <mat-label>Time</mat-label>
            <input matInput type="time" formControlName="validFromTime" />
          </mat-form-field>
        </div>

        <div style="font-size:13px;font-weight:600;color:#374151">
          Valid Until <span style="font-weight:400;color:#6b7280">(optional)</span>
        </div>
        <div style="display:flex;gap:8px">
          <mat-form-field appearance="outline" style="flex:1">
            <mat-label>Date</mat-label>
            <input matInput [matDatepicker]="untilPicker" formControlName="validUntilDate" />
            <mat-datepicker-toggle matIconSuffix [for]="untilPicker" />
            <mat-datepicker #untilPicker />
          </mat-form-field>
          <mat-form-field appearance="outline" style="width:120px">
            <mat-label>Time</mat-label>
            <input matInput type="time" formControlName="validUntilTime" />
          </mat-form-field>
        </div>

      </form>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-button mat-dialog-close>Cancel</button>
      <button mat-flat-button [disabled]="form.invalid" (click)="submit()"
        style="background:#0e2436;color:#fff">Add</button>
    </mat-dialog-actions>
  `
})
export class AddOnCallDialogComponent {
  private ref = inject(MatDialogRef<AddOnCallDialogComponent>);
  form = inject(FormBuilder).group({
    memberId: ['', Validators.required],
    validFromDate: [null as Date | null, Validators.required],
    validFromTime: ['00:00', Validators.required],
    validUntilDate: [null as Date | null],
    validUntilTime: ['00:00']
  });

  constructor(@Inject(MAT_DIALOG_DATA) public data: { members: TeamMember[] }) {}

  submit() {
    if (this.form.valid) {
      const v = this.form.getRawValue();
      this.ref.close({
        memberId: v.memberId,
        validFrom: this.combineDateTime(v.validFromDate!, v.validFromTime!),
        validUntil: v.validUntilDate ? this.combineDateTime(v.validUntilDate, v.validUntilTime!) : undefined
      });
    }
  }

  private combineDateTime(date: Date, time: string): string {
    const [hours, minutes] = time.split(':').map(Number);
    const combined = new Date(date);
    combined.setHours(hours, minutes, 0, 0);
    return combined.toISOString();
  }
}
