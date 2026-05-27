import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

interface StatCard {
  title: string;
  value: number | string;
}

interface Update {
  message: string;
  date: string;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent {
  // Sample stats
  stats: StatCard[] = [
    { title: 'Total Drives', value: 5 },
    { title: 'Interviews Scheduled', value: 12 },
    { title: 'Students Placed', value: 7 },
    { title: 'Pending Reports', value: 2 }
  ];

  // Sample updates
  updates: Update[] = [
    { message: 'New drive added for IIT Delhi', date: '2026-01-10' },
    { message: 'Interview slots updated for NIT Calicut', date: '2026-01-11' },
    { message: 'Report submitted for access issues', date: '2026-01-12' }
  ];

  // Back button to Home
  backToHome() {
    alert('Back to Home clicked');
  }
}
