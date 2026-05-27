import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import {
  InterviewDrive,
  StudentProfile,
  InterviewManagement,
  WrittenTestMarksRequest
} from '../models/interview-management.model';

@Injectable({
  providedIn: 'root'
})
export class InterviewManagementService {

  private baseUrl = 'http://localhost:9090';

  constructor(private http: HttpClient) {}

  getAllDrives(): Observable<InterviewDrive[]> {
    return this.http.get<any[]>(
      `${this.baseUrl}/rpall/drives`,
      { withCredentials: true }
    ).pipe(
      map((res) => (res ?? []).map((item: any) => ({
        id: Number(item?.id ?? item?.driveId ?? item?.driveID ?? 0),
        driveType: String(item?.driveType ?? item?.drive_type ?? item?.type ?? '').trim(),
        driveStatus: this.normalizeDriveStatus(item),
        startDate: String(item?.startDate ?? item?.start_date ?? '-').trim(),
        endDate: String(item?.endDate ?? item?.end_date ?? '-').trim(),
        appliedCount: Number(item?.appliedCount ?? item?.applied_count ?? 0),
        colleges: Array.isArray(item?.colleges) ? item.colleges : null,
        collegeNames: item?.collegeNames ?? item?.collegeName ?? null
      })).filter((item) => item.id > 0))
    );
  }

  getStudentsByDrive(driveId: number): Observable<InterviewManagement[]> {
    return this.http.get<any>(
      `${this.baseUrl}/student-list-from-drive/${driveId}`,
      { withCredentials: true }
    ).pipe(
      map((res) => {
        const rows = Array.isArray(res)
          ? res
          : Array.isArray(res?.data)
            ? res.data
            : Array.isArray(res?.students)
              ? res.students
              : [];

        return rows.map((item: any) => ({
          studentId: Number(item?.studentId ?? item?.id ?? item?.studentID ?? item?.student_id ?? 0),
          studentName: this.getStudentName(item),
          collegeName: String(
            item?.collegeName ??
            item?.college_name ??
            item?.college ??
            item?.collegeNames?.collegeName ??
            '-'
          ).trim(),
          collegeTier: this.getCollegeTier(item),
          currentRound: String(
            item?.currentRound ??
            item?.roundName ??
            item?.round ??
            item?.interviewRound ??
            item?.current_round ??
            ''
          ).trim(),
          driveStatus: this.normalizeDriveStatus(item)
        })).filter((item: InterviewManagement) => item.studentId > 0);
      })
    );
  }

  private normalizeDriveStatus(item: any): { statusName: string } | null {
    const rawStatus =
      item?.driveStatus?.statusName ??
      item?.driveStatus ??
      item?.statusName ??
      item?.drive_status ??
      item?.driveStatusName ??
      null;

    if (!rawStatus) {
      return null;
    }

    return {
      statusName: String(rawStatus).trim()
    };
  }

  private getStudentName(item: any): string {
    const fullName = item?.studentName ?? item?.name ?? item?.fullName;
    if (fullName) {
      return String(fullName).trim();
    }

    const firstName = String(item?.firstName ?? item?.first_name ?? '').trim();
    const lastName = String(item?.lastName ?? item?.last_name ?? '').trim();
    return `${firstName} ${lastName}`.trim();
  }

  private getCollegeTier(item: any): number {
    const rawTier =
      item?.collegeTier ??
      item?.college_tier ??
      item?.tier ??
      item?.tierNumber ??
      item?.college?.tier ??
      item?.collegeDetails?.tier;

    const parsedTier = Number(rawTier);
    return Number.isFinite(parsedTier) ? parsedTier : 0;
  }

  getStudentProfile(studentId: number): Observable<StudentProfile> {
    return this.http.get<StudentProfile>(
      `${this.baseUrl}/students/${studentId}/profile`,
      { withCredentials: true }
    );
  }

  submitWrittenTestMarks(studentId: number, body: WrittenTestMarksRequest): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/api/students/${studentId}/interviews/written-test/evaluate`,
      body,
      { withCredentials: true }
    );
  }
}
