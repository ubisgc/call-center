import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent) },
  { path: 'teams', loadComponent: () => import('./features/teams/team-list.component').then(m => m.TeamListComponent) },
  { path: 'teams/:id', loadComponent: () => import('./features/teams/team-detail.component').then(m => m.TeamDetailComponent) },
  { path: 'incidents', loadComponent: () => import('./features/incidents/incident-list.component').then(m => m.IncidentListComponent) },
  { path: 'incidents/:id', loadComponent: () => import('./features/incidents/incident-detail.component').then(m => m.IncidentDetailComponent) },
  { path: 'suppressions', loadComponent: () => import('./features/suppressions/suppression-list.component').then(m => m.SuppressionListComponent) },
  { path: '**', redirectTo: '' },
];
