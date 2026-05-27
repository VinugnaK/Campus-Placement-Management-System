import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { catchError, Observable, throwError } from 'rxjs';
import { College } from '../models/college.model';

@Injectable({ providedIn: 'root' })
export class CollegeService {
  private baseUrl = '/api/colleges';

  constructor(private http: HttpClient) {}

  // backend really uses only name filter
  getAll(name?: string): Observable<College[]> {
    let params = new HttpParams();

    if (name && name.trim()) {
      params = params.set('name', name.trim());
    }

    return this.http.get<College[]>(this.baseUrl, { params }).pipe(
      catchError(this.handleError)
    );
  }

  getById(id: number): Observable<College> {
    return this.http.get<College>(`${this.baseUrl}/${id}`).pipe(
      catchError(this.handleError)
    );
  }

  create(payload: { name: string; location: string; tier: number }): Observable<College> {
    return this.http.post<College>(this.baseUrl, payload).pipe(
      catchError(this.handleError)
    );
  }

  update(id: number, payload: { name: string; location: string; tier: number }): Observable<College> {
    return this.http.put<College>(`${this.baseUrl}/${id}`, payload).pipe(
      catchError(this.handleError)
    );
  }

  remove(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`).pipe(
      catchError(this.handleError)
    );
  }

  private handleError(err: HttpErrorResponse) {
    const msg =
      err?.error?.message ||
      (typeof err?.error === 'string' ? err.error : null) ||
      `Request failed (${err.status}): ${err.statusText || 'Unknown error'}`;
    return throwError(() => new Error(msg));
  }
}