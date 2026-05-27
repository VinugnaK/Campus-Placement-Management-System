export interface Job {
  id?: number;        // optional for new jobs
  jobRole: string;
  employeeId: number;
  tier: number;
}
export interface Employee {
  id: number;
  name: string;
}