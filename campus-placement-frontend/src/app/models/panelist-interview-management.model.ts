export interface DriveStatusObj {
  statusName?: string;
}

export interface CollegeNamesObj {
  collegeName?: string;
}

export interface CollegeObj {
  collegeName?: string;
}

export interface DriveCard {
  id?: number | null;
  driveId?: number | null;
  startDate?: string | null;
  endDate?: string | null;
  driveType?: 'ONLINE' | 'OFFLINE' | string | null;
  driveStatus?: DriveStatusObj | null;

  // rpall/drives shape
  collegeNames?: CollegeNamesObj | null;

  // /panelists/drives shape
  colleges?: CollegeObj[] | null;

  appliedCount?: number | null;
}

export interface PanelistDriveStudentResponse {
  driveId?: number | null;
  driveType?: string | null;
  students?: DriveStudentRaw[];
}

export interface DriveStudentRaw {
  studentId?: number | null;
  studentName?: string | null;
  email?: string | null;
  currentRound?: string | null;
  interviewStatus?: string | null;
  onlineSlotId?: number | null;
  resumeLink?: string | null;
  collegeName?: string | null;
  date?: string | null;
  slotStartTime?: string | null;
  slotEndTime?: string | null;
}

export interface SlotDetailsDriveDay {
  driveDate?: string | null;
  startTime?: string | null;
  endTime?: string | null;
}

export interface SlotDetails {
  driveDay?: SlotDetailsDriveDay | null;
}

export interface MyInterview {
  studentId?: number | null;
  studentName?: string | null;
  email?: string | null;
  collegeName?: string | null;
  collegeTier?: number | null;
  roundName?: string | null;
  date?: string | null;
  slot?: SlotDetails | null;
  interviewStatus?: string | null;
  feedback?: string | null;
  techSkillsRecommendation?: string | null;
}

export interface MyInterviewListResponse {
  interviews?: MyInterview[];
}

export interface MyInterviewFeedbackResponse {
  roundName?: string | null;
  date?: string | null;
  slot?: SlotDetails | null;
  interviewStatus?: string | null;
  feedback?: string | null;
  techSkillsRecommendation?: string | null;
}

export interface StudentTimelineItem {
  roundName?: string | null;
  interviewerName?: string | null;
  date?: string | null;
  status?: string | null;
  feedback?: string | null;
}

export interface StudentProfileResponse {
  studentId?: number | null;
  firstName?: string | null;
  lastName?: string | null;
  gender?: string | null;
  resumeLink?: string | null;
  email?: string | null;
  phoneNumber?: string | null;
  rollNo?: number | null;
  batch?: string | null;
  cgpa?: number | null;
  collegeName?: string | null;
  collegeTier?: string | null;
  courseName?: string | null;
  streamName?: string | null;
  tenthPercent?: number | null;
  twelfthPercent?: number | null;
  tenthYearOfPassing?: number | null;
  twelfthYearOfPassing?: number | null;
  currentBacklogs?: number | null;
  interviewTimeline?: StudentTimelineItem[] | null;
}

export interface GiveFeedbackRequest {
  interviewStatusId: number;
  techSkillsRecommendation: string;
  feedback: string;
}

export interface GiveFeedbackResponse {
  message?: string | null;
  nextRoundCreated?: boolean | null;
}

export interface InterviewStatusOption {
  id: number;
  label: string;
}

export interface InterviewStudentCard {
  studentId: number | null;
  studentName: string;
  email: string;
  collegeName: string;
  collegeTier: string;
  roundName: string;
  interviewStatusRaw: string;
  date: string;
  slotStartTime: string;
  slotEndTime: string;
  resumeLink: string;

  isMine: boolean;
  isAssignedOnline: boolean;
  driveType: 'ONLINE' | 'OFFLINE' | string;
  hasFeedback: boolean;
  isRejected: boolean;
  isCompleted: boolean;
  interviewedByOthers: boolean;
  timelineLoaded: boolean;
  interviewerName: string;
  timelineItems: StudentTimelineItem[];

  badgeText: 'Not Interviewed' | 'Interviewed by me' | 'Interviewed by others' | 'Completed' | 'Rejected' | 'Pending';
  actionType: 'start' | 'viewFeedback' | 'giveFeedback' | 'none';
}