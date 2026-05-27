export interface DriveStatusValue {
  value: string;
}

export interface CollegeNameItem {
  collegeName: string;
}

export interface StreamNameItem {
  streamName: string;
}

export interface CourseNameItem {
  courseName: string;
}

export interface DriveJobPayload {
  jobTitle: string;
  streamName?: string;
  courseNames?: string[];
  branch?: string | CourseNameItem | null;
  stream?: string | StreamNameItem | null;
  package: number | string;
  min10thPercent: number;
  min12thPercent: number;
  minCgpa: number;
  maxBacklogs: number;
}

export interface PanelistRequirementValue {
  hrRequired: number;
  technicalRequired: number;
  g13Required: number;
}

export interface PanelistRequirementByDayPayload {
  date: string;
  panelistRequirement: PanelistRequirementValue;
}

export interface SlotPayload {
  startTime: string;
  endTime: string;
}

export interface DriveDayPayload {
  driveDate: string;
}

export interface DriveDaySlotPayload {
  driveDay: DriveDayPayload;
  slots: SlotPayload[];
}

export interface CreateOfflineDrivePayload {
  startDate: string;
  endDate: string;
  college: {
    collegeName: string;
  };
  jobs: DriveJobPayload[];
  panelistRequirement: PanelistRequirementByDayPayload[];
}

export interface CreateOnlineDrivePayload {
  startDate: string;
  endDate: string;
  collegeName: CollegeNameItem[];
  jobs: DriveJobPayload[];
  panelistRequirement: PanelistRequirementByDayPayload[];
  slots: DriveDaySlotPayload[];
}

export interface UpdateOfflineDrivePayload {
  startDate: string;
  endDate: string;
  driveStatus: string;
  jobs: DriveJobPayload[];
  panelistRequirement: PanelistRequirementByDayPayload[];
}

export interface UpdateOnlineDrivePayload {
  startDate: string;
  endDate: string;
  driveStatus: string;
  jobs: DriveJobPayload[];
  slots: DriveDaySlotPayload[];
  panelistRequirement: PanelistRequirementByDayPayload[];
}

/* existing read models */

export interface DriveSummary {
  id?: number;
  driveId?: number;
  driveID?: number;
  driveType: string;
  driveStatus: {
    statusName: string;
  };
  startDate: string;
  endDate: string;
  collegeNames: {
    collegeName: string;
  };
  streamName?: string;
  appliedCount: number;
}

export interface CollegeItem {
  collegeName: string;
  tier: string;
  location: string;
}

export interface PanelistRequirementByDayView {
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

export interface DriveDaySlotView {
  driveDay: {
    driveDate: string;
  };
  slots: {
    startTime: string;
    endTime: string;
  }[];
}

export interface OnlineSlotView {
  date: string;
  startTime: string;
  endTime: string;
  employeeName: string;
  role: string;
}

export interface OfflineAvailabilityView {
  EmployeeName?: string;
  employeeName?: string;
  role: string;
  availableDates: string[];
}

export interface DriveDetailBase {
  driveType: {
    mode: string;
  };
  driveStatus: {
    statusName: string;
  };
  startDate: string;
  endDate: string;
  jobs: DriveJobPayload[];
  panelistDrive: PanelistRequirementByDayView[];
}

export interface OnlineDriveDetail extends DriveDetailBase {
  college: CollegeItem[];
  slots: DriveDaySlotView[];
  onlineslots: OnlineSlotView[];
}

export interface OfflineDriveDetail extends DriveDetailBase {
  college: CollegeItem;
  panelistAvailabilityy: OfflineAvailabilityView[];
}

export type DriveDetail = OnlineDriveDetail | OfflineDriveDetail;
