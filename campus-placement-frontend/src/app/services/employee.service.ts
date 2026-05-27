import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import {
  ChangePasswordRequest,
  ChangePasswordResponse,
  Employee,
  EmployeeDashboardResponse,
  EmployeeDetailResponse,
  EmployeeStatus
} from '../models/employee.model';

@Injectable({
  providedIn: 'root'
})
export class EmployeeService {
  private apiUrl = '/api/employees';
  private statusUrl = '/api/empstatus';

  constructor(private http: HttpClient) {}

  // For Job Management dropdown/list
  getEmployees(): Observable<Employee[]> {
    return this.http.get<any>(this.apiUrl).pipe(
      map((data: any) => {
        const rows = Array.isArray(data)
          ? data
          : Array.isArray(data?.content)
          ? data.content
          : Array.isArray(data?.data)
          ? data.data
          : Array.isArray(data?.employees)
          ? data.employees
          : [];

        return rows
          .map((e: any) => ({
            id: Number(e?.id || 0),
            name: String(e?.name || '').trim(),
            email: String(e?.email || '').trim(),
            phoneNumber: String(e?.phoneNumber || '').trim(),
            password: '',
            gender: String(e?.gender || '').trim(),
            bu: String(e?.bu || '').trim(),
            level: String(e?.level || '').trim(),
            employeeStatusId: e?.employeeStatusId ? Number(e.employeeStatusId) : undefined,
            pannelistType: e?.pannelistType ?? null
          }))
          .filter((e: Employee) => Number(e.id) > 0)
          .map((e: Employee) => ({
            ...e,
            name: e.name || `Employee #${e.id}`
          }));
      })
    );
  }

  // Employee Management Dashboard
  getEmployeeDashboard(search: string = ''): Observable<EmployeeDashboardResponse> {
    let params = new HttpParams();
    if (search.trim()) {
      params = params.set('search', search.trim());
    }
    return this.http.get<EmployeeDashboardResponse>(this.apiUrl, { params });
  }

  // Detail view
  getEmployeeById(
    id: number,
    tab: 'overview' | 'activity' = 'overview'
  ): Observable<EmployeeDetailResponse> {
    const params = new HttpParams().set('tab', tab);
    return this.http.get<EmployeeDetailResponse>(`${this.apiUrl}/${id}`, { params });
  }

  // Role list
  getEmployeeStatuses(): Observable<EmployeeStatus[]> {
    return this.http.get<EmployeeStatus[]>(this.statusUrl);
  }

  // Add new employee
  addEmployee(employee: Employee): Observable<Employee> {
    const payload: Employee = {
      name: employee.name?.trim() || '',
      email: employee.email?.trim() || '',
      phoneNumber: employee.phoneNumber?.trim() || '',
      gender: employee.gender || '',
      bu: employee.bu?.trim() || '',
      level: employee.level?.trim() || '',
      employeeStatusId: employee.employeeStatusId ? Number(employee.employeeStatusId) : undefined,
      pannelistType: employee.pannelistType?.trim() || null
    };

    return this.http.post<Employee>(this.apiUrl, payload);
  }

  // Update employee
  updateEmployee(id: number, employee: Employee): Observable<Employee> {
    const payload: Employee = {
      name: employee.name?.trim() || '',
      email: employee.email?.trim() || '',
      phoneNumber: employee.phoneNumber?.trim() || '',
      gender: employee.gender || '',
      bu: employee.bu?.trim() || '',
      level: employee.level?.trim() || '',
      employeeStatusId: employee.employeeStatusId ? Number(employee.employeeStatusId) : undefined,
      pannelistType: employee.pannelistType?.trim() || null
    };

    // send password only if entered
    if (employee.password && employee.password.trim()) {
      payload.password = employee.password.trim();
    }

    return this.http.put<Employee>(`${this.apiUrl}/${id}`, payload);
  }

  deleteEmployee(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  changeMyPassword(payload: ChangePasswordRequest): Observable<ChangePasswordResponse> {
    return this.http.put<ChangePasswordResponse>(`${this.apiUrl}/me/password`, payload);
  }
}
