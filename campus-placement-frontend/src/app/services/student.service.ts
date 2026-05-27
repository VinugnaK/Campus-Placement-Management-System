import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { StudentDto } from '../models/student.model';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private studentsUrl = '/api/students';
  private registerUrl = '/api/studentr/register';

  constructor(private http: HttpClient) {}

  getAllStudents(): Observable<StudentDto[]> {
    return this.http.get(this.studentsUrl, { responseType: 'text' }).pipe(
      map((txt: string) => {
        const parsed = this.parseJson(txt);
        const list = parsed?.content ?? parsed?.data ?? parsed;
        return Array.isArray(list) ? (list as StudentDto[]) : [];
      }),
      catchError((e) => this.handleError(e))
    );
  }

  getStudentById(id: number): Observable<StudentDto> {
    return this.http.get(`${this.studentsUrl}/${id}`, { responseType: 'text' }).pipe(
      map((txt: string) => {
        const parsed = this.parseJson(txt);
        return (parsed?.data ?? parsed) as StudentDto;
      }),
      catchError((e) => this.handleError(e))
    );
  }

  addStudent(payload: any): Observable<void> {
    return this.http.post(this.registerUrl, payload, { responseType: 'text' }).pipe(
      map(() => void 0),
      catchError((e) => this.handleError(e))
    );
  }

  updateStudent(id: number, payload: any): Observable<StudentDto> {
    return this.http.put(`${this.studentsUrl}/${id}`, payload, { responseType: 'text' }).pipe(
      map((txt: string) => {
        const parsed = this.parseJson(txt);
        return (parsed?.data ?? parsed) as StudentDto;
      }),
      catchError((e) => this.handleError(e))
    );
  }

  deleteStudent(id: number): Observable<void> {
    return this.http.delete(`${this.studentsUrl}/${id}`, { responseType: 'text' }).pipe(
      map(() => void 0),
      catchError((e) => this.handleError(e))
    );
  }

  private parseJson(txt: string): any {
    if (!txt || !txt.trim()) return null;
    return JSON.parse(txt);
  }

  private handleError(err: unknown) {
    console.error('[StudentService] HTTP error:', err);

    if (err instanceof HttpErrorResponse) {
      let msg = `HTTP ${err.status}: ${err.statusText}`;

      if (err.status === 0) {
        msg = 'Cannot reach server. Is the backend running on port 9090?';
      } else if (typeof err.error === 'string') {
        try {
          const parsed = JSON.parse(err.error);
          msg = parsed.message ?? parsed.error ?? msg;
        } catch {
          msg = err.error || msg;
        }
      } else if ((err.error as any)?.message) {
        msg = (err.error as any).message;
      }

      return throwError(() => new Error(msg));
    }

    if (err instanceof Error) {
      return throwError(() => err);
    }

    return throwError(() => new Error('Unknown error occurred'));
  }
}