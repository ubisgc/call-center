import { Component, Input } from '@angular/core';
import { NgClass } from '@angular/common';
import { MemberRole } from '../core/models';

@Component({
  selector: 'app-role-badge',
  standalone: true,
  imports: [NgClass],
  template: `<span class="badge" [ngClass]="'badge-' + role.toLowerCase()">{{role.replace('_', ' ')}}</span>`,
  host: { style: 'display:inline' }
})
export class RoleBadgeComponent {
  @Input() role!: MemberRole;
}
