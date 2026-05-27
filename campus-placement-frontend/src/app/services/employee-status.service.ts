import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { EmployeeStatus } from '../models/employee-status';

@Injectable({
  providedIn: 'root'
})
export class EmployeeStatusService {

  private baseUrl = 'http://localhost:9090/api/status'; // ✅ CORRECT URL

  constructor(private http: HttpClient) {}

  getAllStatuses(): Observable<EmployeeStatus[]> {
    return this.http.get<EmployeeStatus[]>(this.baseUrl);
  }
}
