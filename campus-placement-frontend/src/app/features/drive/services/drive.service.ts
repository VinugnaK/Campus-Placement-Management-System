import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of, throwError } from 'rxjs';
import { map } from 'rxjs/operators';
import {
  DriveSummary,
  DriveDetail,
  OnlineDriveDetail,
  OfflineDriveDetail,
  CreateOfflineDrivePayload,
  CreateOnlineDrivePayload,
  UpdateOfflineDrivePayload,
  UpdateOnlineDrivePayload
} from '../models/drive.model';

@Injectable({
  providedIn: 'root'
})
export class DriveService {
  private readonly baseUrl = '/api';

  constructor(private http: HttpClient) {}

  getAllDrives(): Observable<DriveSummary[]> {
    return this.http.get<any[]>(
      `${this.baseUrl}/rpall/drives`,
      { withCredentials: true }
    ).pipe(
      map((rows) => (Array.isArray(rows) ? rows : []).map((row) => this.normalizeSummary(row)))
    );
  }

  getDriveById(id: number): Observable<DriveDetail> {
    return this.http.get<DriveDetail>(
      `${this.baseUrl}/recruiter/drives/${id}`,
      { withCredentials: true }
    );
  }

  scheduleOfflineDrive(payload: CreateOfflineDrivePayload): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/rpostaff/drives/offline`,
      payload,
      { withCredentials: true }
    );
  }

  scheduleOnlineDrive(payload: CreateOnlineDrivePayload): Observable<void> {
    return this.http.post<void>(
      `${this.baseUrl}/rposton/drives/online`,
      payload,
      { withCredentials: true }
    );
  }

  updateOfflineDrive(id: number, payload: UpdateOfflineDrivePayload): Observable<void> {
    return this.http.put<void>(
      `${this.baseUrl}/rputoff/drives/offline/${id}`,
      payload,
      { withCredentials: true }
    );
  }

  updateOnlineDrive(id: number, payload: UpdateOnlineDrivePayload): Observable<void> {
    return this.http.put<void>(
      `${this.baseUrl}/rputon/drives/online/${id}`,
      payload,
      { withCredentials: true }
    );
  }

  isOnlineDrive(detail: DriveDetail): detail is OnlineDriveDetail {
    return Array.isArray((detail as OnlineDriveDetail).college);
  }

  isOfflineDrive(detail: DriveDetail): detail is OfflineDriveDetail {
    return !Array.isArray((detail as OnlineDriveDetail).college);
  }

  resolveDriveId(summary: DriveSummary): Observable<number> {
    const directId = this.extractDriveId(summary);

    if (directId) {
      return of(directId);
    }

    return throwError(() => new Error('Drive id missing from drive list response'));
  }

  private normalizeSummary(row: any): DriveSummary {
    return {
      id: this.toOptionalNumber(row?.id),
      driveId: this.toOptionalNumber(row?.driveId),
      driveID: this.toOptionalNumber(row?.driveID),
      driveType: String(row?.driveType ?? row?.drive_type ?? row?.type ?? '').trim(),
      driveStatus: {
        statusName: String(
          row?.driveStatus?.statusName ??
          row?.driveStatus ??
          row?.statusName ??
          row?.drive_status ??
          row?.driveStatusName ??
          ''
        ).trim()
      },
      startDate: String(row?.startDate ?? row?.start_date ?? '').trim(),
      endDate: String(row?.endDate ?? row?.end_date ?? '').trim(),
      collegeNames: this.normalizeSummaryCollegeNames(row),
      streamName: row?.streamName,
      appliedCount: Number(row?.appliedCount ?? row?.applied_count ?? 0)
    };
  }

  private normalizeSummaryCollegeNames(row: any): { collegeName: string } {
    const rawCollegeNames =
      row?.collegeNames?.collegeName ??
      row?.collegeName?.collegeName ??
      row?.collegeName ??
      row?.college_names ??
      row?.college;

    if (Array.isArray(rawCollegeNames)) {
      return {
        collegeName: rawCollegeNames
          .map((college) => this.extractCollegeName(college))
          .filter(Boolean)
          .join(', ')
      };
    }

    return {
      collegeName: this.extractCollegeName(rawCollegeNames)
    };
  }

  private extractCollegeName(value: any): string {
    if (value == null) return '';
    if (typeof value === 'string') return value.trim();
    return String(value?.collegeName ?? value?.name ?? '').trim();
  }

  private extractDriveId(summary: DriveSummary): number {
    return this.toOptionalNumber(summary?.id) ||
      this.toOptionalNumber(summary?.driveId) ||
      this.toOptionalNumber(summary?.driveID) ||
      0;
  }

  private toOptionalNumber(value: any): number | undefined {
    const parsed = Number(value);
    return Number.isFinite(parsed) && parsed > 0 ? parsed : undefined;
  }

}
