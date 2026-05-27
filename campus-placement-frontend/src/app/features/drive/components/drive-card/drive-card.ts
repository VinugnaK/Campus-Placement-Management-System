import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DriveSummary } from '../../models/drive.model';

@Component({
  selector: 'app-drive-card',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './drive-card.html',
  styleUrl: './drive-card.css'
})
export class DriveCardComponent {
  @Input() drive!: DriveSummary;
  @Input() index = 0;
  @Input() resolving = false;

  @Output() view = new EventEmitter<DriveSummary>();

  get driveMode(): string {
    return (this.drive?.driveType || '').toUpperCase();
  }

  get status(): string {
    return this.drive?.driveStatus?.statusName || '';
  }

  get colleges(): string {
    return this.drive?.collegeNames?.collegeName || 'No college';
  }

  onView(): void {
    if (this.resolving) return;
    this.view.emit(this.drive);
  }
}