import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import {
  DriveCard,
  PanelistDriveStudentResponse,
  MyInterviewListResponse,
  MyInterviewFeedbackResponse,
  StudentProfileResponse,
  GiveFeedbackRequest,
  GiveFeedbackResponse,
  InterviewStatusOption
} from '../models/panelist-interview-management.model';

@Injectable({
  providedIn: 'root'
})
export class PanelistInterviewManagementService {
  constructor(private http: HttpClient) {}

  getInterviewStatusOptions(): Observable<InterviewStatusOption[]> {
    return this.http.get<any[]>('/api/interview-statuses', {
      withCredentials: true
    }).pipe(
      map((rows) => this.normalizeInterviewStatuses(rows)),
      catchError(() =>
        this.http.get<any[]>('/api/interview-status', {
          withCredentials: true
        }).pipe(
          map((rows) => this.normalizeInterviewStatuses(rows)),
          catchError((err) => {
            console.error('GET interview status options failed', err);
            return of([
              { id: 1, label: 'Completed' },
              { id: 2, label: 'Rejected' },
              { id: 3, label: 'Pending' }
            ]);
          })
        )
      )
    );
  }

  // keep rpall for drive cards
  getAllDrives(): Observable<DriveCard[]> {
    return this.http.get<DriveCard[]>('/api/rpall/drives', {
      withCredentials: true
    });
  }

  // helper endpoint: tries to get panelist drives with ids
  getPanelistDrivesWithIds(): Observable<DriveCard[]> {
    return this.http.get<DriveCard[]>('/api/panelists/drives', {
      withCredentials: true
    }).pipe(
      catchError((err) => {
        console.error('GET /api/panelists/drives failed', err);
        return of([]);
      })
    );
  }

  // resolve driveId by matching visible rpall card with panelist drive list
  resolveDriveId(drive: DriveCard): Observable<number | null> {
    if (drive.driveId != null) {
      return of(Number(drive.driveId));
    }

    if (drive.id != null) {
      return of(Number(drive.id));
    }

    return this.getPanelistDrivesWithIds().pipe(
      map((rows) => {
        const targetCollege = (drive.collegeNames?.collegeName ?? '')
          .trim()
          .toLowerCase();
        const targetType = (drive.driveType ?? '')
          .toString()
          .trim()
          .toLowerCase();
        const targetStatus = (drive.driveStatus?.statusName ?? '')
          .trim()
          .toLowerCase();
        const targetStart = (drive.startDate ?? '').trim();
        const targetEnd = (drive.endDate ?? '').trim();

        const exact = rows.find((row) => {
          const rowCollege = (row.collegeNames?.collegeName ?? '')
            .trim()
            .toLowerCase();
          const rowType = (row.driveType ?? '')
            .toString()
            .trim()
            .toLowerCase();
          const rowStatus = (row.driveStatus?.statusName ?? '')
            .trim()
            .toLowerCase();
          const rowStart = (row.startDate ?? '').trim();
          const rowEnd = (row.endDate ?? '').trim();

          return (
            rowCollege === targetCollege &&
            rowType === targetType &&
            rowStatus === targetStatus &&
            rowStart === targetStart &&
            rowEnd === targetEnd
          );
        });

        if (exact?.driveId != null) return Number(exact.driveId);
        if (exact?.id != null) return Number(exact.id);

        const loose = rows.find((row) => {
          const rowCollege = (row.collegeNames?.collegeName ?? '')
            .trim()
            .toLowerCase();
          const rowType = (row.driveType ?? '')
            .toString()
            .trim()
            .toLowerCase();
          const rowStart = (row.startDate ?? '').trim();
          const rowEnd = (row.endDate ?? '').trim();

          return (
            rowCollege === targetCollege &&
            rowType === targetType &&
            rowStart === targetStart &&
            rowEnd === targetEnd
          );
        });

        if (loose?.driveId != null) return Number(loose.driveId);
        if (loose?.id != null) return Number(loose.id);

        return null;
      }),
      catchError((err) => {
        console.error('resolveDriveId failed', err);
        return of(null);
      })
    );
  }

  getStudentsByDrive(driveId: number): Observable<PanelistDriveStudentResponse> {
    return this.http.get<PanelistDriveStudentResponse>(
      `/api/panelists/drives/${driveId}/students`,
      { withCredentials: true }
    );
  }

  getMyInterviews(): Observable<MyInterviewListResponse> {
    return this.http.get<MyInterviewListResponse>(
      '/api/panelists/my-interviews',
      { withCredentials: true }
    );
  }

  getMyFeedback(studentId: number): Observable<MyInterviewFeedbackResponse> {
    return this.http.get<MyInterviewFeedbackResponse>(
      `/api/panelists/students/${studentId}/feedback`,
      { withCredentials: true }
    );
  }

  getStudentProfile(studentId: number): Observable<StudentProfileResponse> {
    return this.http.get<StudentProfileResponse>(
      `/api/students/${studentId}/profile`,
      { withCredentials: true }
    );
  }

  startInterview(studentId: number): Observable<void> {
    return this.http.post<void>(
      `/api/panelists/students/${studentId}/interviews/start`,
      {},
      { withCredentials: true }
    );
  }

  submitFeedback(
    studentId: number,
    payload: GiveFeedbackRequest
  ): Observable<GiveFeedbackResponse> {
    return this.http.post<GiveFeedbackResponse>(
      `/api/panelists/students/${studentId}/interviews/feedback`,
      payload,
      { withCredentials: true }
    );
  }

  private normalizeInterviewStatuses(rows: any[] | null | undefined): InterviewStatusOption[] {
    const list = Array.isArray(rows) ? rows : [];

    const normalized = list
      .map((row: any) => ({
        id: Number(row?.id ?? row?.statusId ?? row?.interviewStatusId ?? 0),
        label: String(
          row?.label ??
          row?.statusName ??
          row?.interviewStatus ??
          row?.name ??
          ''
        ).trim()
      }))
      .filter((row) => row.id > 0 && !!row.label);

    const interviewLike = normalized.filter((row) => {
      const label = row.label.toLowerCase();
      return label.includes('complete') || label.includes('reject') || label.includes('pending');
    });

    return interviewLike.length ? interviewLike : normalized;
  }
}
