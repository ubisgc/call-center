export type MemberRole = 'DEVELOPER' | 'PRODUCT_OWNER' | 'MANAGER';
export type IncidentStatus = 'OPEN' | 'ACKNOWLEDGED' | 'RESOLVED';
export type CallOutcome = 'ANSWERED' | 'NO_ANSWER' | 'BUSY' | 'FAILED' | 'ACKNOWLEDGED' | 'INITIATED';

export interface TeamMember {
  id: string;
  name: string;
  maskedPhone: string;
  role: MemberRole;
}

export interface Team {
  id: string;
  name: string;
  displayName: string;
  callCapPerHour: number;
  members: TeamMember[];
}

export interface OnCallEntry {
  id: string;
  member: TeamMember;
  validFrom: string;
  validUntil: string | null;
}

export interface CallAttempt {
  id: string;
  attemptNumber: number;
  targetName: string;
  targetPhone: string;
  outcome: CallOutcome;
  initiatedAt: string;
  endedAt: string | null;
  durationSeconds: number | null;
  dtmfResponse: string | null;
}

export interface Incident {
  id: string;
  teamName: string;
  alertName: string;
  stf: string;
  description: string;
  status: IncidentStatus;
  openedAt: string;
  acknowledgedAt: string | null;
  acknowledgedBy: string | null;
  attempts: CallAttempt[];
}

export interface IncidentPage {
  content: Incident[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface SuppressionRule {
  id: string;
  teamName: string | null;
  alertNamePattern: string;
  stfPattern: string | null;
  reason: string;
  validFrom: string;
  validUntil: string | null;
}
