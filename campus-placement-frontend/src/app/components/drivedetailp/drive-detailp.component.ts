import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { DriveDetailPService } from '../../services/drive-detailp.service';
import { DriveDetail, Slot } from '../../models/drive-detailp.model';
import { ChangeDetectorRef } from '@angular/core';

@Component({
  selector: 'app-drive-detailp',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './drive-detailp.component.html',
  styleUrls: ['./drive-detailp.component.css']
})
export class DriveDetailPComponent implements OnInit {

  driveId!: number;
  drive!: DriveDetail;
  loading = true;
  error = '';
  submitSuccess = '';
  submitting = false;
  deleting = false;

  selectedDates: string[] = [];
  selectedSlots: any[] = [];

 constructor(
  private route: ActivatedRoute,
  private router: Router,
  private service: DriveDetailPService,
  private cdr: ChangeDetectorRef   // ✅ ADD
) {}

  ngOnInit(): void {
  this.driveId = Number(this.route.snapshot.paramMap.get('id'));

  console.log("Drive ID:", this.driveId);   // 🔥 ADD THIS

  this.loadDrive();
}
loadDrive(): void {
  console.log("Loading drive ID:", this.driveId);

  this.service.getDrive(this.driveId).subscribe({
    next: (data) => {
      console.log("SUCCESS", data);

      this.drive = data;
      this.loading = false;

      this.prepopulate();

      this.cdr.detectChanges();   // 🔥 FORCE UI UPDATE
    },
    error: (err) => {
      console.error("FAILED", err);

      this.error = 'Failed to load drive.';
      this.loading = false;

      this.cdr.detectChanges();   // 🔥 ALSO HERE
    }
  });
}
  // ── Pre-populate selections from API ──────────────────────────────────
  prepopulate(): void {
    if (!this.drive.alreadyApplied) return;

    if (this.isOnline() && this.drive.appliedSlots?.length) {
      this.selectedSlots = this.drive.appliedSlots.map(s => ({
        date: s.date,
        startTime: s.startTime,
        endTime: s.endTime
      }));
    }

    if (!this.isOnline() && this.drive.appliedDates?.length) {
      this.selectedDates = [...this.drive.appliedDates];
    }
  }
  // ──────────────────────────────────────────────────────────────────────

  isOnline(): boolean {
  return (this.drive?.driveType?.mode || '').toUpperCase() === 'ONLINE';
}

 isDisabled(): boolean {
  const s = this.drive?.driveStatus?.statusName;
  return s !== 'SCHEDULED';   // 🔥 ONLY allow scheduled
}

  getDate(day: any): string {
    return day.driveDay?.driveDate || day.driveDate || '';
  }

  toggleDate(date: string) {
    this.selectedDates.includes(date)
      ? (this.selectedDates = this.selectedDates.filter(d => d !== date))
      : this.selectedDates.push(date);
  }

  toggleSlot(slot: Slot, date: string) {
    const exists = this.selectedSlots.find(
      s => s.date === date && s.startTime === slot.startTime
    );
    exists
      ? (this.selectedSlots = this.selectedSlots.filter(s => s !== exists))
      : this.selectedSlots.push({ date, startTime: slot.startTime, endTime: slot.endTime });
  }

  isSelected(slot: Slot, date: string): boolean {
    return this.selectedSlots.some(
      s => s.date === date && s.startTime === slot.startTime
    );
  }

  // POST — first time
  apply(): void {
    if (this.isDisabled() || this.submitting) return;
    this.submitting = true;
    this.submitSuccess = '';
    this.error = '';

    if (this.isOnline()) {
      this.service.applyOnline(this.driveId, { selections: this.selectedSlots })
        .subscribe({
          next: () => {
            this.drive.alreadyApplied = true;
            this.submitting = false;
            this.loadDrive();
            this.submitSuccess = 'Availability submitted successfully!';
          },
          error: () => {
            this.submitting = false;
            this.loadDrive();
            this.error = 'Failed to submit. Please try again.';
          }
        });
    } else {
      this.service.applyOffline(this.driveId, { driveDays: this.selectedDates })
        .subscribe({
          next: () => {
            this.drive.alreadyApplied = true;
            this.submitting = false;
            this.loadDrive();
            this.submitSuccess = 'Availability submitted successfully!';
          },
          error: () => {
            this.submitting = false;
            this.error = 'Failed to submit. Please try again.';
          }
        });
    }
  }

  // PUT — update
  update(): void {
  if (this.isDisabled() || this.submitting) return;

  this.submitting = true;
  this.submitSuccess = '';
  this.error = '';

  const request$ = this.isOnline()
    ? this.service.updateOnline(this.driveId, { selections: this.selectedSlots })
    : this.service.updateOffline(this.driveId, { driveDays: this.selectedDates });

  request$.subscribe({
    next: (res) => {
      console.log("UPDATE SUCCESS", res);

      this.submitting = false;
      this.submitSuccess = 'Availability updated successfully!';
      this.loadDrive();
    },
    error: (err) => {
      console.error("UPDATE ERROR", err);

      this.submitting = false;
      this.error = 'Failed to update. Please try again.';
    },
    complete: () => {
      console.log("UPDATE COMPLETE");
      this.submitting = false;   // 🔥 SAFETY
    }
  });
}

  goBack() {
    this.router.navigate(['/drivep']);
  }

  get collegeList(): any[] {
    if (this.drive?.colleges && this.drive.colleges.length > 0) return this.drive.colleges;
    if (this.drive?.college) return [this.drive.college];
    return [];
  }

  getJobStreamName(job: any): string {
    return (
      this.clean(job?.streamName) ||
      this.clean(job?.stream?.streamName) ||
      this.clean(job?.stream?.name) ||
      this.clean(job?.branch) ||
      ''
    );
  }

  getJobCourseNames(job: any): string[] {
    const directCourses = Array.isArray(job?.courseNames) ? job.courseNames : [];
    const cleanedDirect = directCourses.map((course: any) => this.clean(course)).filter(Boolean);

    if (cleanedDirect.length) {
      return Array.from(new Set(cleanedDirect));
    }

    const fallbackBranch = this.clean(job?.branch);
    return fallbackBranch ? [fallbackBranch] : [];
  }

get canSubmit(): boolean {
  if (this.isOnline()) return this.selectedSlots.length > 0;
  return this.selectedDates.length > 0;
}
  get filteredPanelistRequirements() {
  if (!this.drive?.panelistRequirement) return [];

  // If nothing selected yet, show all rows
  const activeDates = this.isOnline()
    ? [...new Set(this.selectedSlots.map(s => s.date))]
    : this.selectedDates;

  if (activeDates.length === 0) return this.drive.panelistRequirement;

  // Only show rows whose date is in the active selection
  return this.drive.panelistRequirement.filter(r =>
    activeDates.includes(r.date)
  );
}
  deleteAvailability(): void {
  if (this.isDisabled() || this.deleting) return;

  const confirmed = confirm(
    'Are you sure you want to delete your availability for this drive?'
  );
  if (!confirmed) return;

  this.deleting = true;
  this.submitSuccess = '';
  this.error = '';

  const delete$ = this.isOnline()
    ? this.service.deleteOnline(this.driveId)
    : this.service.deleteOffline(this.driveId);

  delete$.subscribe({
    next: () => {
      this.deleting = false;
      this.drive.alreadyApplied = false;

      // ── force new array references so Angular re-evaluates [checked] ──
      this.selectedSlots = [];
      this.selectedDates = [];
      // ──────────────────────────────────────────────────────────────────
      this.loadDrive();
      this.submitSuccess = 'Availability deleted successfully!';
    },
    error: () => {
      this.deleting = false;
      this.error = 'Failed to delete. Please try again.';
    }
  });
  }

  private clean(value: any): string {
    return String(value ?? '').trim();
  }



}
