import { Component, Input } from '@angular/core';
import { NgClass } from '@angular/common';
import { CallOutcome } from '../core/models';

@Component({
  selector: 'app-outcome-badge',
  standalone: true,
  imports: [NgClass],
  template: `<span class="badge" [ngClass]="cssClass()">{{outcome.replace('_', ' ')}}</span>`,
  host: { style: 'display:inline' }
})
export class OutcomeBadgeComponent {
  @Input() outcome!: CallOutcome;

  cssClass(): string {
    if (this.outcome === 'ANSWERED' || this.outcome === 'ACKNOWLEDGED') return 'badge-answered';
    if (this.outcome === 'NO_ANSWER') return 'badge-no_answer';
    if (this.outcome === 'BUSY') return 'badge-busy';
    if (this.outcome === 'FAILED') return 'badge-failed';
    return 'badge-initiated';
  }
}
