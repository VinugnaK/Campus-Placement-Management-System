import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-panelist-home',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './panelist-home.html',
  styleUrl: './panelist-home.css'
})
export class PanelistHomeComponent {
  constructor(private router: Router) {}

  goToDrives() {
    this.router.navigate(['/drives']);
  }

  goToInterviewManagement() {
    this.router.navigate(['/panelist-interview-management']);
  }

  goToMyInterview() {
    this.router.navigate(['/my-interviews']);
  }
}