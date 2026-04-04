import { Injectable, inject } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { Incident } from '../core/models';
import { IncidentService } from '../core/incident.service';
import { AcknowledgeDialogComponent } from './acknowledge-dialog.component';

@Injectable({ providedIn: 'root' })
export class IncidentActionsService {
  private incidentService = inject(IncidentService);
  private dialog = inject(MatDialog);

  acknowledge(incident: Incident, event: Event, onDone: () => void) {
    event.stopPropagation();
    this.dialog.open(AcknowledgeDialogComponent, { data: { teamName: incident.teamName }, width: '320px' })
      .afterClosed()
      .subscribe(name => {
        if (name) this.incidentService.acknowledge(incident.id, name).subscribe(onDone);
      });
  }
}
