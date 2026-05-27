import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { Subject, filter, takeUntil } from 'rxjs';
import { HeaderComponent } from './components/header/header.component';
import { SidebarComponent } from './components/sidebar/sidebar.component';
import { AuthService } from './services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, HeaderComponent, SidebarComponent],
  templateUrl: './app-root.component.html',
  styleUrl: './app-root.component.css'
})
export class AppRootComponent implements OnInit, OnDestroy {
  showHeader = false;
  showSidebar = false;
  sidebarOpen = false;
  showMenuButton = false;

  private readonly destroy$ = new Subject<void>();
  private loadingSession = false;

  constructor(
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.updateLayout(this.router.url);

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntil(this.destroy$)
      )
      .subscribe((event) => {
        this.updateLayout(event.urlAfterRedirects);
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  private updateLayout(url: string): void {
    this.showHeader = !url.startsWith('/login');
    this.showSidebar = this.showHeader;
    this.sidebarOpen = false;
    this.showMenuButton = !this.isHomeRoute(url);

    if (this.showHeader) {
      this.ensureSessionUser();
    }
  }

  toggleSidebar(): void {
    this.sidebarOpen = !this.sidebarOpen;
  }

  closeSidebar(): void {
    this.sidebarOpen = false;
  }

  private isHomeRoute(url: string): boolean {
    return url.startsWith('/home') || url.startsWith('/panelist-home');
  }

  private ensureSessionUser(): void {
    if (this.loadingSession || this.authService.getCurrentUser()) {
      return;
    }

    this.loadingSession = true;

    this.authService.getSessionUser().subscribe({
      next: (user: any) => {
        this.authService.setCurrentUser(user);
        this.loadingSession = false;
      },
      error: () => {
        this.loadingSession = false;
        this.authService.setCurrentUser(null);
        this.router.navigate(['/login']);
      }
    });
  }
}
