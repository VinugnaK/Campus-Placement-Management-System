export interface SlotDetailsDriveDay {
  driveDate?: string;
  startTime?: string;
  endTime?: string;
}

export interface SlotDetails {
  driveDay?: SlotDetailsDriveDay;
}

export interface MyInterview {
  studentId: number;
  studentName: string;
  email?: string;
  collegeName?: string;
  collegeTier?: number;
  roundName?: string;
  date?: string;
  slot?: SlotDetails | null;
  interviewStatus?: string;
  feedback?: string;
  techSkillsRecommendation?: string;
}

export interface MyInterviewListResponse {
  interviews: MyInterview[];
}

export interface MyInterviewFeedbackResponse {
  roundName?: string;
  date?: string;
  slot?: SlotDetails | null;
  interviewStatus?: string;
  feedback?: string;
  techSkillsRecommendation?: string;
}

export interface StudentCollege {
  id?: number;
  name?: string;
  location?: string | null;
  tier?: any;
  placementOfficer?: any;
}

export interface StudentCourse {
  id?: number;
  courseName?: string;
}

export interface StudentStream {
  id?: number;
  streamName?: string;
}

export interface StudentDetail {
  id?: number;
  jobName?: string;
  college?: StudentCollege | null;
  course?: StudentCourse | null;
  stream?: StudentStream | null;

  fullName?: string;
  firstName?: string;
  lastName?: string;
  gender?: string;
  cgpa?: number;
  resumeLink?: string;
  email?: string;
  phoneNumber?: string;
  rollNo?: number | string;
  batch?: string;
  dob?: string;
  tenthPercent?: number;
  tenthYearOfPassing?: number;
  twelfthPercent?: number;
  twelfthYearOfPassing?: number;
  currentBacklogs?: number;
  alternateEmail?: string;
  alternatePhone?: string;
}