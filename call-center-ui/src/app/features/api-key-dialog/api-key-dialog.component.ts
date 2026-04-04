import { Component, inject } from '@angular/core';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-api-key-dialog',
  standalone: true,
  imports: [MatDialogModule, MatFormFieldModule, MatInputModule, MatButtonModule, FormsModule],
  template: `
    <h2 mat-dialog-title style="color:#0e2436;font-family:'Titillium Web',sans-serif">Enter API Key</h2>
    <mat-dialog-content>
      <p style="color:#6b7280;font-size:14px;margin-bottom:16px">Enter the admin Bearer token to access the API.</p>
      <mat-form-field appearance="outline" style="width:100%">
        <mat-label>Bearer Token</mat-label>
        <input matInput [(ngModel)]="token" type="password" placeholder="Enter your admin API key" (keyup.enter)="save()" />
      </mat-form-field>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-flat-button (click)="save()" [disabled]="!token.trim()"
        style="background:#0e2436;color:#fff;font-family:'Titillium Web',sans-serif">
        Save
      </button>
    </mat-dialog-actions>
  `
})
export class ApiKeyDialogComponent {
  token = '';
  private auth = inject(AuthService);
  private ref = inject(MatDialogRef<ApiKeyDialogComponent>);

  save() {
    if (this.token.trim()) {
      this.auth.setToken(this.token.trim());
      this.ref.close();
    }
  }
}
