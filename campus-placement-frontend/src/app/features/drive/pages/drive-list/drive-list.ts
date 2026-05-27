import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { DriveCardComponent } from '../../components/drive-card/drive-card';
import { DriveService } from '../../services/drive.service';
import { DriveSummary } from '../../models/drive.model';

@Component({
  selector: 'app-drive-list',
  standalone: true,
  imports: [CommonModule, FormsModule, DriveCardComponent],
  templateUrl: './drive-list.html',
  styleUrl: './drive-list.css'
})
export class DriveList implements OnInit {
  drives: DriveSummary[] = [];
  filteredDrives: DriveSummary[] = [];
  pagedDrives: DriveSummary[] = [];
  loading = false;
  error = '';
  searchText = '';
  resolvingIndex: number | null = null;
  readonly pageSize = 9;
  currentPage = 1;

  constructor(
    private driveService: DriveService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadDrives();
  }

  loadDrives(): void {
    this.loading = true;
    this.error = '';
    this.drives = [];
    this.filteredDrives = [];
    this.pagedDrives = [];
    this.currentPage = 1;

    this.driveService.getAllDrives().subscribe({
      next: (data) => {
        this.drives = Array.isArray(data) ? data : [];
        this.filteredDrives = [...this.drives];
        this.updatePagedDrives();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to load drives:', err);
        this.error = 'Failed to load drives';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  applyFilter(): void {
    const q = this.searchText.trim().toLowerCase();

    if (!q) {
      this.filteredDrives = [...this.drives];
      this.currentPage = 1;
      this.updatePagedDrives();
      this.cdr.detectChanges();
      return;
    }

    this.filteredDrives = this.drives.filter((drive) => {
      const college = drive.collegeNames?.collegeName?.toLowerCase() || '';
      const type = drive.driveType?.toLowerCase() || '';
      const status = drive.driveStatus?.statusName?.toLowerCase() || '';
      const start = drive.startDate?.toLowerCase() || '';
      const end = drive.endDate?.toLowerCase() || '';

      return (
        college.includes(q) ||
        type.includes(q) ||
        status.includes(q) ||
        start.includes(q) ||
        end.includes(q)
      );
    });

    this.currentPage = 1;
    this.updatePagedDrives();
    this.cdr.detectChanges();
  }

  get totalPages(): number {
    return Math.max(1, Math.ceil(this.filteredDrives.length / this.pageSize));
  }

  get pageNumbers(): number[] {
    return Array.from({ length: this.totalPages }, (_, index) => index + 1);
  }

  goToPage(page: number): void {
    if (page < 1 || page > this.totalPages || page === this.currentPage) {
      return;
    }

    this.currentPage = page;
    this.updatePagedDrives();
    window.scrollTo({ top: 0, behavior: 'smooth' });
    this.cdr.detectChanges();
  }

  private updatePagedDrives(): void {
    const startIndex = (this.currentPage - 1) * this.pageSize;
    const endIndex = startIndex + this.pageSize;
    this.pagedDrives = this.filteredDrives.slice(startIndex, endIndex);
  }

  openDrive(drive: DriveSummary, index: number): void {
    this.resolvingIndex = index;
    this.error = '';

    this.driveService.resolveDriveId(drive).subscribe({
      next: (id) => {
        this.resolvingIndex = null;
        this.router.navigate(['/drives', id]);
      },
      error: (err) => {
        console.error('Could not find matching drive details:', err);
        this.resolvingIndex = null;
        this.error = 'Could not find matching drive details';
        this.cdr.detectChanges();
      }
    });
  }

  goToScheduleDrive(): void {
    this.router.navigate(['/drive/schedule']);
  }

  trackByIndex(index: number): number {
    return index;
  }
}
