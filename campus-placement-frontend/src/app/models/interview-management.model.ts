export interface InterviewDrive {
  id: number;
  driveType: string;
  driveStatus?: {
    statusName: string;
  } | null;
  startDate: string;
  endDate: string;
  appliedCount: number;
  colleges?: { collegeName: string }[] | null;
  collegeNames?: { collegeName: string } | null;
}

export interface InterviewManagement {
  studentId: number;
  studentName: string;
  collegeName: string;
  collegeTier: number;
  currentRound: string;
  driveStatus?: {
    statusName: string;
  } | null;
}

export interface StudentProfile {
  studentId: number;
  firstName: string;
  lastName: string;
  gender: string;
  resumeLink: string;
  email: string;
  phoneNumber: string;
  rollNo: number;
  batch: string;
  cgpa: number;
  collegeName: string;
  collegeTier: string;
  courseName: string;
  streamName: string;
  tenthPercent: number;
  tenthYearOfPassing: number;
  twelfthPercent: number;
  twelfthYearOfPassing: number;
  currentBacklogs: number;
  interviewTimeline: InterviewTimeline[];
}

export interface InterviewTimeline {
  roundName: string;
  interviewerName: string | null;
  date: string | null;
  status: string;
  scores: RoundScores | null;
  feedback: string | null;
}

export interface RoundScores {
  logicalScore: number;
  aptitudeScore: number;
  numericalScore: number;
}

export interface WrittenTestMarksRequest {
  aptitude: number;
  logical: number;
  numerical: number;
}
