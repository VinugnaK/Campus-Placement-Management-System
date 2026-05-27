import { Component, Output, EventEmitter } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';

export type Page =
  | 'login'
  | 'home'
  | 'drives'
  | 'students'
  | 'stream-course'
  | 'job'
  | 'college'          // ✅ ADDED
  | 'interviews'
  | 'my-interviews'
  | 'employee'
  | 'calendar'
  | 'dashboard'
  | 'reports'
  | 'tier-round'
  |'interview';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css'],
})
export class HomeComponent {
  @Output() navigate = new EventEmitter<Page>();

  constructor(private router: Router) {}

  goToPage(page: Page): void {
    this.navigate.emit(page);

    switch (page) {
      case 'drives':
        this.router.navigate(['/drives']);
        break;

      case 'students':
        this.router.navigate(['/students']);
        break;

      case 'stream-course':
        this.router.navigate(['/stream-course']);
        break;
      case 'tier-round':
        this.router.navigate(['/tier-round']); 
        break;

      case 'job':
        this.router.navigate(['/job']);
        break;

      // ✅ ADDED
      case 'college':
        this.router.navigate(['/colleges']);
        break;

      case 'interviews':
        this.router.navigate(['/interviews']);
        break;

      case 'my-interviews':
        this.router.navigate(['/my-interviews']);
        break;

      case 'employee':
        this.router.navigate(['/employees']);
        break;

      case 'calendar':
        this.router.navigate(['/calendar']);
        break;

      case 'dashboard':
        this.router.navigate(['/dashboard']);
        break;

      case 'reports':
        this.router.navigate(['/reports']);
        break;

      case 'home':
        this.router.navigate(['/home']);
        break;

      case 'interview':
        this.router.navigate(['/interview']);
        break;

      case 'login':
        this.router.navigate(['/login']);
        break;
    }
  }
}