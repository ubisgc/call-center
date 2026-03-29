import { Component, OnInit, inject } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatDialog } from '@angular/material/dialog';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatIconModule, MatListModule],
  template: `
    <div class="shell">
      <nav class="sidebar">
        <div class="sidebar-header">
          <span class="sidebar-title">Call Center</span>
          <span class="sidebar-version">v0.1.1</span>
        </div>
        <mat-nav-list class="sidebar-nav">
          <a mat-list-item routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}">
            <mat-icon matListItemIcon>dashboard</mat-icon>
            <span matListItemTitle>Dashboard</span>
          </a>
          <a mat-list-item routerLink="/teams" routerLinkActive="active">
            <mat-icon matListItemIcon>groups</mat-icon>
            <span matListItemTitle>Teams</span>
          </a>
          <a mat-list-item routerLink="/incidents" routerLinkActive="active">
            <mat-icon matListItemIcon>warning_amber</mat-icon>
            <span matListItemTitle>Incidents</span>
          </a>
          <a mat-list-item routerLink="/suppressions" routerLinkActive="active">
            <mat-icon matListItemIcon>block</mat-icon>
            <span matListItemTitle>Suppressions</span>
          </a>
        </mat-nav-list>
        <div class="sidebar-footer">
          <a mat-list-item (click)="openApiKeyDialog()" style="cursor:pointer">
            <mat-icon matListItemIcon>key</mat-icon>
            <span matListItemTitle>API Key</span>
          </a>
        </div>
      </nav>
      <main class="content">
        <router-outlet />
      </main>
    </div>
  `,
  styles: [`
    .shell { display: flex; height: 100vh; overflow: hidden; }
    .sidebar {
      width: 240px; min-width: 240px;
      background: #0e2436; color: #fff;
      display: flex; flex-direction: column;
      font-family: 'Titillium Web', sans-serif;
    }
    .sidebar-header { padding: 24px 20px 12px; border-bottom: 1px solid rgba(255,255,255,0.1); }
    .sidebar-title { display: block; font-size: 17px; font-weight: 700; color: #fff; }
    .sidebar-version { font-size: 11px; color: rgba(255,255,255,0.45); }
    .sidebar-nav { flex: 1; padding-top: 8px; }
    .sidebar .mat-mdc-list-item { color: rgba(255,255,255,0.75) !important; border-radius: 6px; margin: 2px 8px; }
    .sidebar .mat-mdc-list-item:hover { background: rgba(255,255,255,0.08) !important; }
    .sidebar .mat-mdc-list-item.active { background: rgba(255,255,255,0.15) !important; color: #fff !important; }
    .sidebar .mat-icon { color: rgba(255,255,255,0.6) !important; }
    .sidebar .mat-mdc-list-item.active .mat-icon { color: #fff !important; }
    .sidebar-footer { padding: 8px 0 16px; border-top: 1px solid rgba(255,255,255,0.1); }
    .sidebar-footer .mat-mdc-list-item { color: rgba(255,255,255,0.6) !important; }
    .content { flex: 1; overflow: auto; background: #f5f6f8; }
  `]
})
export class AppComponent implements OnInit {
  private auth = inject(AuthService);
  private dialog = inject(MatDialog);

  ngOnInit() {
    if (!this.auth.hasToken()) this.openApiKeyDialog();
  }

  openApiKeyDialog() {
    import('./features/api-key-dialog/api-key-dialog.component').then(m =>
      this.dialog.open(m.ApiKeyDialogComponent, { disableClose: true, width: '360px' })
    );
  }
}
