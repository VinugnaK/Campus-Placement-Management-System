import { CommonModule } from '@angular/common';
import { Component, ElementRef, EventEmitter, HostListener, Input, OnDestroy, OnInit, Output } from '@angular/core';
import { Router } from '@angular/router';
import { Subject, takeUntil } from 'rxjs';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit, OnDestroy {
  @Input() showMenuButton = true;
  @Output() menuToggle = new EventEmitter<void>();

  employeeName = '';
  employeeRole = '';
  isOpen = false;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private router: Router,
    private authService: AuthService,
    private elementRef: ElementRef<HTMLElement>
  ) {}

  ngOnInit(): void {
    this.authService.currentUser$
      .pipe(takeUntil(this.destroy$))
      .subscribe((user: any) => {
        this.employeeName = this.resolveName(user);
        this.employeeRole = this.resolveRole(user?.role);
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  toggleDropdown(): void {
    this.isOpen = !this.isOpen;
  }

  toggleSidebar(): void {
    this.menuToggle.emit();
  }

  goToProfile(): void {
    this.isOpen = false;
    this.router.navigate(['/profile']);
  }

  logout(): void {
    this.isOpen = false;
    this.authService.clearSession();

    this.authService.logout().subscribe({
      next: () => {
        this.router.navigate(['/login'], { replaceUrl: true });
      },
      error: () => {
        this.authService.clearSession();
        this.router.navigate(['/login'], { replaceUrl: true });
      }
    });
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (!this.elementRef.nativeElement.contains(event.target as Node)) {
      this.isOpen = false;
    }
  }

  private resolveName(user: any): string {
    return (
      user?.name ||
      user?.fullName ||
      user?.employeeName ||
      user?.username ||
      user?.email ||
      'User'
    );
  }

  private resolveRole(role: string | null | undefined): string {
    const normalized = String(role || '').trim().toLowerCase();

    if (normalized === 'pannelist' || normalized === 'panelist') {
      return 'Panelist';
    }

    if (normalized === 'recruiter') {
      return 'Recruiter';
    }

    if (!normalized) {
      return 'User';
    }

    return normalized.charAt(0).toUpperCase() + normalized.slice(1);
  }
}
