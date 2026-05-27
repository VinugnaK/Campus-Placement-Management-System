import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { DriveService } from '../../services/drive.service';
import {
  DriveDetail,
  DriveJobPayload,
  PanelistRequirementByDayView,
  OfflineAvailabilityView,
  DriveDaySlotView,
  OnlineSlotView
} from '../../models/drive.model';

@Component({
  selector: 'app-drive-details',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './drive-details.html',
  styleUrl: './drive-details.css'
})
export class DriveDetailsComponent implements OnInit {
  driveId!: number;
  detail: DriveDetail | null = null;
  loading = false;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private driveService: DriveService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.driveId = Number(this.route.snapshot.paramMap.get('id'));

    if (!this.driveId) {
      this.error = 'Invalid drive id';
      return;
    }

    this.loadDrive();
  }

  loadDrive(): void {
    this.loading = true;
    this.error = '';
    this.detail = null;

    this.driveService.getDriveById(this.driveId).subscribe({
      next: (res) => {
        this.detail = res;
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Failed to load drive details:', err);
        this.error = 'Failed to load drive details';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  get isOnline(): boolean {
    return !!this.detail && this.driveService.isOnlineDrive(this.detail);
  }

  get isOffline(): boolean {
    return !!this.detail && this.driveService.isOfflineDrive(this.detail);
  }

  get mode(): string {
    return this.detail?.driveType?.mode?.toUpperCase() || '';
  }

  get status(): string {
    return this.detail?.driveStatus?.statusName || '';
  }

  get jobs(): DriveJobPayload[] {
    return this.detail?.jobs || [];
  }

  getJobStreamName(job: DriveJobPayload): string {
    const stream = job?.stream;

    return (
      this.clean(job?.streamName) ||
      this.clean((stream as any)?.streamName) ||
      this.clean((stream as any)?.name) ||
      this.clean((stream as any)?.stream) ||
      ''
    );
  }

  getJobCourseNames(job: DriveJobPayload): string[] {
    const directCourses = Array.isArray(job?.courseNames) ? job.courseNames : [];
    const normalizedDirect = directCourses.map((course) => this.clean(course)).filter(Boolean);

    if (normalizedDirect.length) {
      return Array.from(new Set(normalizedDirect));
    }

    const branch = job?.branch as any;
    const fallback =
      typeof branch === 'string'
        ? branch
        : this.clean(branch?.courseName ?? branch?.name ?? branch?.branchName);

    return fallback ? [fallback] : [];
  }

  get panelistDays(): PanelistRequirementByDayView[] {
    return this.detail?.panelistDrive || [];
  }

  get onlineColleges() {
    if (this.detail && this.driveService.isOnlineDrive(this.detail)) {
      return this.detail.college || [];
    }
    return [];
  }

  get offlineCollege() {
    if (this.detail && this.driveService.isOfflineDrive(this.detail)) {
      return this.detail.college;
    }
    return null;
  }

  get onlineSlots(): OnlineSlotView[] {
    if (this.detail && this.driveService.isOnlineDrive(this.detail)) {
      return this.detail.onlineslots || [];
    }
    return [];
  }

  get driveDaySlots(): DriveDaySlotView[] {
    if (this.detail && this.driveService.isOnlineDrive(this.detail)) {
      return this.detail.slots || [];
    }
    return [];
  }

  get offlineAvailability(): OfflineAvailabilityView[] {
    if (this.detail && this.driveService.isOfflineDrive(this.detail)) {
      return this.detail.panelistAvailabilityy || [];
    }
    return [];
  }

  getEmployeeName(item: OfflineAvailabilityView): string {
    return item.EmployeeName || item.employeeName || '';
  }

  back(): void {
    this.router.navigate(['/drives']);
  }

  editDrive(): void {
    if (!this.driveId) return;
    this.router.navigate(['/drive/schedule'], {
      queryParams: {
        mode: 'edit',
        id: this.driveId
      }
    });
  }

  private clean(value: any): string {
    return String(value ?? '').trim();
  }
}
