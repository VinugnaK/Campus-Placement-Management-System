import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { DriveP } from '../models/drivep.model';

@Injectable({ providedIn: 'root' })
export class DrivePService {

  private baseUrl = 'http://localhost:9090';

  constructor(private http: HttpClient) {}

  getAllDrives(): Observable<DriveP[]> {
    return this.http.get<DriveP[]>(`${this.baseUrl}/rpall/drives`, { withCredentials: true });
  }

  getMyDrives(): Observable<DriveP[]> {
    return this.http.get<DriveP[]>(`${this.baseUrl}/panelist/my-drives`, { withCredentials: true });
  }

}