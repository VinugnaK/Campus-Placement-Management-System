export interface DriveP {
  id: number;           // ← add whatever field name the API returns
  driveType: string;
  driveStatus: { statusName: string; };
  startDate: string;
  endDate: string;
  colleges?: { collegeName: string; }[];
  collegeNames?: { collegeName: string; };
  appliedCount: number;
}