import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, tap } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private baseUrl = '/api/auth';

  private currentUserSubject = new BehaviorSubject<any>(null);
  currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {}

  login(email: string, password: string) {
    return this.http.post(
      `${this.baseUrl}/login`,
      { email, password },
      { withCredentials: true }
    ).pipe(
      tap((user: any) => {
        this.currentUserSubject.next(user);
      })
    );
  }

  getCurrentUser() {
    return this.currentUserSubject.value;
  }

  setCurrentUser(user: any) {
    this.currentUserSubject.next(user);
  }

  clearSession() {
    this.currentUserSubject.next(null);
    localStorage.removeItem('currentUser');
    localStorage.removeItem('user');
    localStorage.removeItem('authUser');
    sessionStorage.clear();
  }

  logout() {
    this.clearSession();

    return this.http.post(
      `${this.baseUrl}/logout`,
      {},
      { withCredentials: true }
    ).pipe(
      tap(() => {
        this.clearSession();
      })
    );
  }

  getSessionUser() {
    return this.http.get(
      `${this.baseUrl}/me`,
      { withCredentials: true }
    );
  }
}
