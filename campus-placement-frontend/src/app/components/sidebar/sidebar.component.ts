import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { NavigationEnd, Router, RouterLink } from '@angular/router';
import { Subject, filter, takeUntil } from 'rxjs';
import { AuthService } from '../../services/auth.service';

interface NavItem {
  label: string;
  path: string;
  matchPrefixes: string[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css'
})
export class SidebarComponent implements OnInit, OnDestroy {
  visibleItems: NavItem[] = [];
  isPanelist = false;

  private currentUrl = '';
  private readonly destroy$ = new Subject<void>();

  private readonly recruiterItems: NavItem[] = [
    { label: 'Home', path: '/home', matchPrefixes: ['/home'] },
    { label: 'Employee Management', path: '/employees', matchPrefixes: ['/employees'] },
    { label: 'Student Management', path: '/students', matchPrefixes: ['/students'] },
    { label: 'Stream & Course Management', path: '/stream-course', matchPrefixes: ['/stream-course'] },
    { label: 'College Management', path: '/colleges', matchPrefixes: ['/colleges'] },
    { label: 'Job Management', path: '/job', matchPrefixes: ['/job'] },
    { label: 'Tier Round Management', path: '/tier-round', matchPrefixes: ['/tier-round'] },
    { label: 'Drive Management', path: '/drives', matchPrefixes: ['/drives', '/drive/schedule'] },
    { label: 'Interview Management', path: '/interview', matchPrefixes: ['/interview'] }
  ];

  private readonly panelistItems: NavItem[] = [
    { label: 'Home', path: '/panelist-home', matchPrefixes: ['/panelist-home'] },
    { label: 'Drive Management', path: '/drivep', matchPrefixes: ['/drivep'] },
    { label: 'Interview Management', path: '/panelist-interview-management', matchPrefixes: ['/panelist-interview-management'] },
    { label: 'My Interviews', path: '/my-interviews', matchPrefixes: ['/my-interviews'] }
  ];

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.currentUrl = this.router.url;

    this.authService.currentUser$
      .pipe(takeUntil(this.destroy$))
      .subscribe((user) => {
        this.isPanelist = this.isPanelistRole(user?.role);
        this.refreshVisibleItems();
      });

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntil(this.destroy$)
      )
      .subscribe((event) => {
        this.currentUrl = event.urlAfterRedirects;
        this.refreshVisibleItems();
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private refreshVisibleItems(): void {
    const sourceItems = this.isPanelist ? this.panelistItems : this.recruiterItems;
    this.visibleItems = sourceItems.filter((item) => !this.isCurrentSection(item));
  }

  private isCurrentSection(item: NavItem): boolean {
    return item.matchPrefixes.some((prefix) => this.currentUrl.startsWith(prefix));
  }

  private isPanelistRole(role: string | null | undefined): boolean {
    const normalized = String(role || '').trim().toLowerCase();
    return normalized === 'pannelist' || normalized === 'panelist';
  }
}
