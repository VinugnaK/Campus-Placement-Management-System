import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { Stream } from '../models/stream.model';

@Injectable({
  providedIn: 'root'
})
export class StreamService {
  private apiUrl = '/api/streams';
  constructor(private http: HttpClient) {}

  // GET /streams
  getAllStreams(): Observable<Stream[]> {
    return this.http.get<Stream[]>(this.apiUrl).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  // GET /streams/{id}
  getStreamById(id: number): Observable<Stream> {
    return this.http.get<Stream>(`${this.apiUrl}/${id}`).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  // POST /streams
  // StreamService
createStream(payload: Stream) {
  return this.http.post<Stream>(this.apiUrl, { streamName: payload.streamName })
    .pipe(catchError((e) => this.handleError(e)));
}




  // PUT /streams/{id}
  updateStream(id: number, payload: Stream): Observable<Stream> {
    return this.http.put<Stream>(`${this.apiUrl}/${id}`, payload).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  // DELETE /streams/{id}
  deleteStream(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      catchError((e) => this.handleError(e))
    );
  }

  private handleError(err: HttpErrorResponse) {
    // best-effort readable message
    const msg =
      (typeof err.error === 'string' && err.error) ||
      err.error?.message ||
      err.message ||
      `HTTP ${err.status}: ${err.statusText}`;

    return throwError(() => new Error(msg));
  }
}