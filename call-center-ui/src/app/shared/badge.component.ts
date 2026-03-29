import { Component, Input } from '@angular/core';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-badge',
  standalone: true,
  imports: [NgClass],
  template: `<span class="badge" [ngClass]="'badge-' + value.toLowerCase()">{{label ?? value}}</span>`,
  host: { style: 'display:inline' }
})
export class BadgeComponent {
  @Input() value!: string;
  @Input() label?: string;
}
