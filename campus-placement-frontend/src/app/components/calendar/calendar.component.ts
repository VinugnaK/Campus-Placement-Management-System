import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

interface CalendarEvent {
  title: string;
  type: 'Online' | 'Offline' | 'Full';
  date: string; // ISO string or simple format for demo
}

@Component({
  selector: 'app-calendar',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './calendar.component.html',
  styleUrls: ['./calendar.component.css']
})
export class CalendarComponent {
  // Weekday labels
  weekdays: string[] = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];

  // Dummy days of a month
  days: number[] = Array.from({ length: 30 }, (_, i) => i + 1);

  // Dummy events
  events: CalendarEvent[] = [
    { title: 'Technical Drive', type: 'Online', date: '2026-01-10' },
    { title: 'HR Interview', type: 'Offline', date: '2026-01-15' },
    { title: 'Placement Seminar', type: 'Full', date: '2026-01-20' }
  ];

  selectedDayEvents: CalendarEvent[] = [];

  // Go back to home (can emit event or navigate)
  backToHome() {
    alert('Back to Home clicked');
  }

  // Get events for a specific day
  eventsOnDate(day: number): CalendarEvent[] {
    const dayStr = `2026-01-${day.toString().padStart(2, '0')}`;
    return this.events.filter(event => event.date === dayStr);
  }

  // Select a day to show events
  selectDay(day: number) {
    this.selectedDayEvents = this.eventsOnDate(day);
  }
}
