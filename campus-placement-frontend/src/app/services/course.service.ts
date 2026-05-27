import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { Course } from '../models/course.model';

@Injectable({
  providedIn: 'root'
})
export class CourseService {
  private apiUrl = '/api/courses';

  constructor(private http: HttpClient) {}

  // GET /courses
  getAllCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(this.apiUrl).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  // GET /courses/{id}
  getCourseById(id: number): Observable<Course> {
    return this.http.get<Course>(`${this.apiUrl}/${id}`).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  // POST /courses
  
  


// CourseService
createCourse(payload: Course) {
  return this.http.post<Course>(this.apiUrl, { courseName: payload.courseName })
    .pipe(catchError((e) => this.handleError(e)));
}


  // PUT /courses/{id}
  updateCourse(id: number, payload: Course): Observable<Course> {
    return this.http.put<Course>(`${this.apiUrl}/${id}`, payload).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  // DELETE /courses/{id}
  deleteCourse(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  private handleError(err: HttpErrorResponse) {
    const msg =
      (typeof err.error === 'string' && err.error) ||
      err.error?.message ||
      err.message ||
      `HTTP ${err.status}: ${err.statusText}`;

    return throwError(() => new Error(msg));
  }
}