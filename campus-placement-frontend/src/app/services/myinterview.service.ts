import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import {
  MyInterviewListResponse,
  MyInterviewFeedbackResponse
} from '../models/myinterview.model';

@Injectable({
  providedIn: 'root'
})
export class MyInterviewService {
  private panelistBaseUrl = '/api/panelists';

  constructor(private http: HttpClient) {}

  getMyInterviews(): Observable<MyInterviewListResponse> {
    return this.http
      .get<MyInterviewListResponse>(`${this.panelistBaseUrl}/my-interviews`)
      .pipe(catchError(this.handleError));
  }

  getFeedback(studentId: number): Observable<MyInterviewFeedbackResponse> {
    return this.http
      .get<MyInterviewFeedbackResponse>(`${this.panelistBaseUrl}/students/${studentId}/feedback`)
      .pipe(catchError(this.handleError));
  }

  private handleError(error: HttpErrorResponse) {
    let message = 'Something went wrong';

    if (typeof error.error === 'string' && error.error.trim()) {
      message = error.error;
    } else if (error.error?.message) {
      message = error.error.message;
    } else if (error.status === 401) {
      message = 'Unauthorized. Please login again.';
    } else if (error.status === 403) {
      message = 'You are not allowed to access this interview.';
    } else if (error.status === 404) {
      message = 'Feedback not found.';
    } else if (error.status) {
      message = `Request failed with status ${error.status}`;
    }

    return throwError(() => new Error(message));
  }
}