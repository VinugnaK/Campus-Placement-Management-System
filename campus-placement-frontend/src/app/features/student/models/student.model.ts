// src/app/features/student/models/student.model.ts

// ----------------------------
// College DTO
// ----------------------------
export interface CollegeDto {
  id: number;
  name: string;
  location?: string;
  tier?: string;
  placementOfficer?: string;
}

// ----------------------------
// Course DTO
// ----------------------------
export interface CourseDto {
  id: number;
  courseName: string;
}

// ----------------------------
// Stream DTO
// ----------------------------
export interface StreamDto {
  id: number;
  streamName: string;
}

// ----------------------------
// Student DTO (matches backend exactly)
// ----------------------------
export interface StudentDto {

  id: number;

  driveJobId?: number | null;

  college: CollegeDto;
  course: CourseDto;
  stream: StreamDto;

  fullName?: string;
  firstName: string;
  lastName?: string;

  gender: string;

  cgpa: number;

  resumeLink: string;

  email: string;

  phoneNumber: string;

  rollNo: number;

  batch: string;

  dob: string; // Spring LocalDate → string in Angular

  tenthPercent: number;

  tenthYearOfPassing: number;

  twelfthPercent: number;

  twelfthYearOfPassing: number;

  currentBacklogs?: number;

  alternateEmail?: string;

  alternatePhone?: string;
}