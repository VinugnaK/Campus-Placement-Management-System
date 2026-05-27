import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { EmployeeService } from '../../services/employee.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrl: './profile.component.css'
})
export class ProfileComponent implements OnInit, OnDestroy {
  user: any = null;
  resetOpen = false;
  savingPassword = false;
  passwordError = '';
  passwordSuccess = '';
  passwordForm = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  };

  private readonly destroy$ = new Subject<void>();

  constructor(
    private authService: AuthService,
    private employeeService: EmployeeService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$
      .pipe(takeUntil(this.destroy$))
      .subscribe((user) => {
        this.user = user;
      });

    if (!this.authService.getCurrentUser()) {
      this.authService.getSessionUser().subscribe({
        next: (user) => this.authService.setCurrentUser(user),
        error: () => this.router.navigate(['/login'])
      });
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get userName(): string {
    return this.user?.name || this.user?.fullName || this.user?.employeeName || 'User';
  }

  get userRole(): string {
    const role = String(this.user?.role || '').trim().toLowerCase();

    if (role === 'pannelist' || role === 'panelist') {
      return 'Panelist';
    }

    if (role === 'recruiter') {
      return 'Recruiter';
    }

    return role ? role.charAt(0).toUpperCase() + role.slice(1) : 'User';
  }

  get dashboardRoute(): string {
    return this.userRole === 'Panelist' ? '/panelist-home' : '/home';
  }

  get trimmedNewPassword(): string {
    return this.passwordForm.newPassword.trim();
  }

  get passwordChecks() {
    const password = this.trimmedNewPassword;
    return {
      minLength: password.length >= 8,
      uppercase: /[A-Z]/.test(password),
      lowercase: /[a-z]/.test(password),
      number: /\d/.test(password),
      special: /[^A-Za-z0-9]/.test(password),
      noSpaces: !/\s/.test(password)
    };
  }

  get isPasswordStrong(): boolean {
    const checks = this.passwordChecks;
    return (
      checks.minLength &&
      checks.uppercase &&
      checks.lowercase &&
      checks.number &&
      checks.special &&
      checks.noSpaces
    );
  }

  get doPasswordsMatch(): boolean {
    return (
      !!this.passwordForm.confirmPassword &&
      this.passwordForm.newPassword === this.passwordForm.confirmPassword
    );
  }

  get canSubmitPasswordChange(): boolean {
    return (
      !this.savingPassword &&
      !!this.passwordForm.oldPassword.trim() &&
      !!this.trimmedNewPassword &&
      this.isPasswordStrong &&
      this.doPasswordsMatch
    );
  }

  goBack(): void {
    this.router.navigate([this.dashboardRoute]);
  }

  toggleResetPassword(): void {
    this.resetOpen = !this.resetOpen;
    this.passwordError = '';
    this.passwordSuccess = '';

    if (!this.resetOpen) {
      this.resetPasswordForm();
    }

    this.cdr.detectChanges();
  }

  changePassword(): void {
    this.passwordError = '';
    this.passwordSuccess = '';

    if (!this.passwordForm.oldPassword.trim()) {
      this.passwordError = 'Enter your current password.';
      return;
    }

    if (!this.passwordForm.newPassword.trim()) {
      this.passwordError = 'Enter a new password.';
      return;
    }

    if (!this.isPasswordStrong) {
      this.passwordError =
        'New password must be at least 8 characters and include uppercase, lowercase, number, special character, and no spaces.';
      return;
    }

    if (this.passwordForm.newPassword !== this.passwordForm.confirmPassword) {
      this.passwordError = 'New password and confirm password do not match.';
      return;
    }

    this.savingPassword = true;
    this.cdr.detectChanges();

    this.employeeService.changeMyPassword({
      oldPassword: this.passwordForm.oldPassword.trim(),
      newPassword: this.passwordForm.newPassword.trim()
    }).subscribe({
      next: (response) => {
        this.passwordSuccess = response?.message || 'Password updated successfully.';
        this.savingPassword = false;
        this.resetPasswordForm();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.passwordError = err?.error?.message || err?.error || 'Failed to update password.';
        this.savingPassword = false;
        this.cdr.detectChanges();
      }
    });
  }

  private resetPasswordForm(): void {
    this.passwordForm = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    };
  }
}
