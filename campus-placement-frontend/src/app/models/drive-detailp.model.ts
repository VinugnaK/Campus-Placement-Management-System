export interface DriveDetail {
  driveType: { mode: 'Online' | 'Offline'; };
  driveStatus: { statusName: string; };
  startDate: string;
  endDate: string;
  colleges?: College[];
  college?: College;
  jobs: Job[];
  panelistRequirement: PanelistRequirement[];
  driveDays: DriveDay[];
  alreadyApplied: boolean;
  appliedSlots?: AppliedSlot[];   // ← ADD
  appliedDates?: string[];        // ← ADD
}

export interface College {
  collegeName: string;
  tier: string;
  location: string;
}

export interface Job {
  jobTitle: string;
  branch?: string;
  streamName?: string;
  courseNames?: string[];
  stream?: {
    streamName?: string;
    name?: string;
  };
  minCgpa: number;
  package: string;
  min10thPercent: number;
  min12thPercent: number;
  maxBacklogs: number;
}

export interface PanelistRequirement {
  date: string;
  panelistRequirement: {
    hrRequired: number;
    hrApplied: number;
    technicalRequired: number;
    technicalApplied: number;
    g13Required: number;
    g13Applied: number;
  };
}

export interface DriveDay {
  driveDay?: { driveDate: string };
  driveDate?: string;
  slots?: Slot[];
}

export interface Slot {
  startTime: string;
  endTime: string;
}

// ← ADD
export interface AppliedSlot {
  date: string;
  startTime: string;
  endTime: string;
}
