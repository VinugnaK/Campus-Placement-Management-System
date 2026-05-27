import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-panelist-home',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './panelist-home.html',
  styleUrls: ['./panelist-home.css']
})
export class PanelistHomeComponent {
  constructor(private router: Router) {}

 // panelist-home.component.ts
goToPage(page: string, event: MouseEvent): void {  
  event.stopPropagation();  
  this.router.navigate(['/' + page]);
}

  goToInterviewManagement(): void {
    this.router.navigate(['/panelist-interview-management']);
  }

  goToMyInterview(): void {
    this.router.navigate(['/my-interviews']);
  }
}