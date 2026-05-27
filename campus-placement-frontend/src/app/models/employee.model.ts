export interface Employee {
  id?: number;
  name: string;
  email?: string;
  phoneNumber?: string;
  gender?: string;
  bu?: string;
  level?: string;
  employeeStatusId?: number;
  pannelistType?: string | null;
  password?: string;
}

export interface EmployeeCard {
  id: number;
  name: string;
  bu?: string;
  level?: string;
  employeeStatusId?: number;
}

export interface EmployeeCounts {
  all: number;
  recruiter: number;
  pannelist: number;
  viewer: number;
}

export interface EmployeeDashboardResponse {
  employees: EmployeeCard[];
  counts: EmployeeCounts;
}

export interface EmployeeOverviewTab {
  email?: string;
  phoneNumber?: string;
  gender?: string;
}

export interface EmployeeActivityItem {
  title?: string;
  subtitle?: string;
  time?: string;
}

export interface EmployeeDetailResponse {
  id: number;
  name: string;
  bu?: string;
  level?: string;
  designation?: string;
  interviewCount: number;
  driveCount: number;
  overviewTab?: EmployeeOverviewTab;
  activityTab?: EmployeeActivityItem[];
}

export interface EmployeeStatus {
  id: number;
  designation: string;
}

export interface ChangePasswordRequest {
  oldPassword: string;
  newPassword: string;
}

export interface ChangePasswordResponse {
  message?: string;
}
