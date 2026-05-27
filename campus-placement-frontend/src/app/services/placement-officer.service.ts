import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { PlacementOfficer } from '../models/college.model';

@Injectable({ providedIn: 'root' })
export class PlacementOfficerService {
  private baseUrl = '/api/placementofficers';

  constructor(private http: HttpClient) {}

  create(payload: PlacementOfficer): Observable<PlacementOfficer> {
    return this.http
      .post<PlacementOfficer>(this.baseUrl, payload)
      .pipe(catchError(this.handleError));
  }

  update(id: number, payload: PlacementOfficer): Observable<PlacementOfficer> {
    return this.http
      .put<PlacementOfficer>(`${this.baseUrl}/${id}`, payload)
      .pipe(catchError(this.handleError));
  }

  private handleError(err: HttpErrorResponse) {
    const msg =
      err?.error?.message ||
      (typeof err?.error === 'string' ? err.error : null) ||
      `Request failed (${err.status}): ${err.statusText || 'Unknown error'}`;
    return throwError(() => new Error(msg));
  }
}