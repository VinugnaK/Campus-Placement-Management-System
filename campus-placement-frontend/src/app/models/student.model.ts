// src/app/models/student.model.ts

export interface CollegeRef {
  id?: number | null;
  name?: string | null;
  location?: string | null;
  tier?: number | string | null;
  placementOfficer?: string | null;
}

export interface CourseRef {
  id?: number | null;
  courseName?: string | null;
}

export interface StreamRef {
  id?: number | null;
  streamName?: string | null;
}

export interface StudentDto {
  id?: number | null;
  driveJobId?: number | null; // optional, not relied on now
  jobName?: string | null;

  college?: CollegeRef | null;
  course?: CourseRef | null;
  stream?: StreamRef | null;

  fullName?: string | null;
  firstName?: string | null;
  lastName?: string | null;
  gender?: string | null;
  cgpa?: number | null;
  resumeLink?: string | null;
  email?: string | null;
  phoneNumber?: string | null;
  rollNo?: number | null;
  batch?: string | null;
  dob?: string | null;
  tenthPercent?: number | null;
  tenthYearOfPassing?: number | null;
  twelfthPercent?: number | null;
  twelfthYearOfPassing?: number | null;
  currentBacklogs?: number | null;
  alternateEmail?: string | null;
  alternatePhone?: string | null;
}