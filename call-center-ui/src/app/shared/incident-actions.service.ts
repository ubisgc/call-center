import { Injectable, inject } from '@angular/core';
import { Incident } from '../core/models';
import { IncidentService } from '../core/incident.service';

@Injectable({ providedIn: 'root' })
export class IncidentActionsService {
  private incidentService = inject(IncidentService);

  acknowledge(incident: Incident, event: Event, onDone: () => void) {
    event.stopPropagation();
    const name = prompt('Acknowledged by:');
    if (name) this.incidentService.acknowledge(incident.id, name).subscribe(onDone);
  }
}
