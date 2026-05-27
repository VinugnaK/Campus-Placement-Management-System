import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

interface Report {
  type: string;
  description: string;
  date: string;
  status: string;
}

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reports.component.html',
  styleUrls: ['./reports.component.css']
})
export class ReportsComponent {
  issueType: string = '';
  description: string = '';

  // Example previous reports
  previousReports: Report[] = [
    { type: 'Technical Issue', description: 'System crashed during login', date: '2026-01-10', status: 'Resolved' },
    { type: 'Access Problem', description: 'Unable to access dashboard', date: '2026-01-12', status: 'In Progress' }
  ];

  // Back button
  backToHome() {
    alert('Back to Home clicked');
  }

  // Submit report
  submitReport() {
    if (this.issueType && this.description) {
      const newReport: Report = {
        type: this.issueType,
        description: this.description,
        date: new Date().toISOString().split('T')[0],
        status: 'Pending'
      };
      this.previousReports.unshift(newReport); // add to top
      alert('Report submitted successfully!');
      this.issueType = '';
      this.description = '';
    } else {
      alert('Please enter issue type and description.');
    }
  }
}
