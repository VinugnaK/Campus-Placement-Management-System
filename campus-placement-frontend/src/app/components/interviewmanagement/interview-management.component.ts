import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize, timeout } from 'rxjs/operators';
import { InterviewManagementService } from '../../services/interview-management.service';
import {
  InterviewDrive,
  InterviewManagement,
  StudentProfile,
  WrittenTestMarksRequest
} from '../../models/interview-management.model';

type SidePanelView = 'profile' | 'assign-marks';
type PageView = 'drives' | 'students';

@Component({
  selector: 'app-interview-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './interview-management.component.html',
  styleUrls: ['./interview-management.component.css']
})
export class InterviewManagementComponent implements OnInit {
  currentView: PageView = 'drives';

  drives: InterviewDrive[] = [];
  filteredDrives: InterviewDrive[] = [];
  pagedDrives: InterviewDrive[] = [];

  interviews: InterviewManagement[] = [];
  filteredInterviews: InterviewManagement[] = [];
  pagedInterviews: InterviewManagement[] = [];

  loading = true;
  error = '';
  searchTerm = '';
  selectedDrive: InterviewDrive | null = null;

  currentPage = 1;
  pageSize = 9;
  totalPages = 1;

  isSidePanelOpen = false;
  sidePanelView: SidePanelView = 'profile';

  selectedStudent: StudentProfile | null = null;
  profileLoading = false;
  profileError = '';

  marksStudentId: number | null = null;
  marksStudentName = '';
  marksHasExisting = false;
  marksLoading = false;
  marksSubmitting = false;
  marksSubmitSuccess = false;
  marksError = '';

  aptitude: number | null = null;
  logical: number | null = null;
  numerical: number | null = null;

  private avatarColors = ['#4f8ef7', '#f5a623', '#e8534a', '#6c6cd6', '#34c38f', '#f06292'];

  constructor(
    private service: InterviewManagementService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadDrives();
  }

  loadDrives(): void {
    this.loading = true;
    this.error = '';
    this.currentView = 'drives';
    this.selectedDrive = null;
    this.resetSidePanelState();

    this.service.getAllDrives().pipe(
      timeout(10000),
      finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      })
    ).subscribe({
      next: (res) => {
        this.drives = res || [];
        this.filteredDrives = [...this.drives];
        this.currentPage = 1;
        this.updatePagination();
      },
      error: (err) => {
        console.error('Drive list error:', err);
        this.error = 'Failed to load drives.';
      }
    });
  }

  openDrive(drive: InterviewDrive): void {
    this.loading = true;
    this.error = '';
    this.searchTerm = '';
    this.selectedDrive = drive;
    this.currentView = 'students';
    this.resetSidePanelState();

    this.service.getStudentsByDrive(drive.id).pipe(
      timeout(10000),
      finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      })
    ).subscribe({
      next: (res) => {
        this.interviews = res || [];
        this.filteredInterviews = [...this.interviews];
        this.currentPage = 1;
        this.updatePagination();
      },
      error: (err) => {
        console.error('Student list error:', err);
        this.error = 'Failed to load students for this drive.';
        this.interviews = [];
        this.filteredInterviews = [];
        this.currentPage = 1;
        this.updatePagination();
      }
    });
  }

  backToDrives(): void {
    this.closeSidePanel();
    this.searchTerm = '';
    this.loadDrives();
  }

  openProfile(studentId: number): void {
    if (!studentId) return;

    this.resetMarksState();
    this.sidePanelView = 'profile';
    this.selectedStudent = null;
    this.profileError = '';
    this.profileLoading = true;
    this.isSidePanelOpen = true;

    this.cdr.detectChanges();

    this.service.getStudentProfile(studentId).pipe(
      timeout(10000),
      finalize(() => {
        this.profileLoading = false;
        this.cdr.detectChanges();
      })
    ).subscribe({
      next: (res) => {
        this.selectedStudent = res;
      },
      error: (err) => {
        console.error('Profile error:', err);
        this.profileError = 'Failed to load profile.';
      }
    });
  }

  openAssignMarks(item: InterviewManagement): void {
    if (!this.canAssignMarks(item)) {
      return;
    }

    this.resetProfileState();
    this.sidePanelView = 'assign-marks';
    this.marksStudentId = item.studentId;
    this.marksStudentName = item.studentName;
    this.marksError = '';
    this.marksSubmitSuccess = false;
    this.marksHasExisting = false;
    this.aptitude = null;
    this.logical = null;
    this.numerical = null;
    this.marksLoading = true;
    this.isSidePanelOpen = true;
    this.cdr.detectChanges();

    this.service.getStudentProfile(item.studentId).pipe(
      timeout(10000),
      finalize(() => {
        this.marksLoading = false;
        this.cdr.detectChanges();
      })
    ).subscribe({
      next: (profile) => {
        const writtenRound = profile.interviewTimeline.find((round) => round.scores !== null);
        this.marksHasExisting = !!writtenRound?.scores;
      },
      error: () => {
        this.marksHasExisting = false;
        this.marksError = 'Unable to verify existing marks right now. Please try again.';
      }
    });
  }

  closeSidePanel(): void {
    this.resetSidePanelState();
  }

  private resetSidePanelState(): void {
    this.isSidePanelOpen = false;
    this.resetProfileState();
    this.resetMarksState();
  }

  private resetProfileState(): void {
    this.selectedStudent = null;
    this.profileError = '';
    this.profileLoading = false;
  }

  private resetMarksState(): void {
    this.marksStudentId = null;
    this.marksStudentName = '';
    this.marksError = '';
    this.marksSubmitSuccess = false;
    this.marksLoading = false;
    this.marksHasExisting = false;
    this.aptitude = null;
    this.logical = null;
    this.numerical = null;
  }

  get marksTotal(): number {
    return (this.aptitude ?? 0) + (this.logical ?? 0) + (this.numerical ?? 0);
  }

  get marksPercentage(): number {
    return Math.round((this.marksTotal / 300) * 100);
  }

  get marksValid(): boolean {
    const inRange = (value: number | null) => value !== null && value >= 0 && value <= 100;
    return inRange(this.aptitude) && inRange(this.logical) && inRange(this.numerical);
  }

  submitMarks(): void {
    if (!this.marksValid || !this.marksStudentId) return;

    this.marksSubmitting = true;
    this.marksError = '';

    const body: WrittenTestMarksRequest = {
      aptitude: this.aptitude!,
      logical: this.logical!,
      numerical: this.numerical!
    };

    this.service.submitWrittenTestMarks(this.marksStudentId, body).subscribe({
      next: () => {
        this.marksSubmitting = false;
        this.marksSubmitSuccess = true;
        this.marksHasExisting = true;
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.marksSubmitting = false;

        if (err.status === 400) {
          this.marksError = 'Marks already assigned for this student and cannot be changed.';
          this.marksHasExisting = true;
        } else {
          this.marksError = 'Failed to submit. Please try again.';
        }

        this.cdr.detectChanges();
      }
    });
  }

  getFullName(): string {
    if (!this.selectedStudent) return '';
    return `${this.selectedStudent.firstName} ${this.selectedStudent.lastName}`;
  }

  getFirstScores(): { logicalScore: number; aptitudeScore: number; numericalScore: number } | null {
    if (!this.selectedStudent?.interviewTimeline?.length) return null;
    const withScores = this.selectedStudent.interviewTimeline.find((round) => round.scores !== null);
    return withScores?.scores ?? null;
  }

  onSearch(): void {
    const term = this.searchTerm.toLowerCase();

    if (this.currentView === 'drives') {
      this.filteredDrives = this.drives.filter((drive) =>
        this.getDriveCollegeLabel(drive).toLowerCase().includes(term) ||
        drive.driveType.toLowerCase().includes(term) ||
        this.getDriveStatusText(drive).toLowerCase().includes(term) ||
        String(drive.id).includes(term)
      );
    } else {
      this.filteredInterviews = this.interviews.filter((item) =>
        item.studentName.toLowerCase().includes(term) ||
        item.collegeName.toLowerCase().includes(term) ||
        item.currentRound.toLowerCase().includes(term) ||
        this.getDriveStatusLabel(item).toLowerCase().includes(term)
      );
    }

    this.currentPage = 1;
    this.updatePagination();
  }

  getDriveStatusLabel(item: InterviewManagement): string {
    return item.driveStatus?.statusName?.trim() || this.getSelectedDriveStatusText();
  }

  getDriveStatusText(drive: InterviewDrive): string {
    return drive.driveStatus?.statusName?.trim() || 'Unknown';
  }

  isDriveInProgress(item: InterviewManagement): boolean {
    return this.getDriveStatusLabel(item).toUpperCase() === 'IN PROGRESS';
  }

  canAssignMarks(item: InterviewManagement): boolean {
    return !!item.studentId;
  }

  updatePagination(): void {
    const totalItems = this.currentView === 'drives'
      ? this.filteredDrives.length
      : this.filteredInterviews.length;

    this.totalPages = Math.max(1, Math.ceil(totalItems / this.pageSize));
    this.slicePage();
  }

  slicePage(): void {
    const start = (this.currentPage - 1) * this.pageSize;

    if (this.currentView === 'drives') {
      this.pagedDrives = this.filteredDrives.slice(start, start + this.pageSize);
      this.pagedInterviews = [];
      return;
    }

    this.pagedInterviews = this.filteredInterviews.slice(start, start + this.pageSize);
    this.pagedDrives = [];
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
      this.slicePage();
    }
  }

  prevPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
      this.slicePage();
    }
  }

  getInitials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .map((part) => part[0])
      .join('')
      .substring(0, 2)
      .toUpperCase();
  }

  getAvatarColor(name: string): string {
    const safeName = name || 'A';
    const index = safeName.charCodeAt(0) % this.avatarColors.length;
    return this.avatarColors[index];
  }

  getDriveCollegeLabel(drive: InterviewDrive): string {
    if (drive.colleges?.length) {
      return drive.colleges.map((college) => college.collegeName).join(', ');
    }

    return drive.collegeNames?.collegeName || 'College not available';
  }

  getSelectedDriveStatusText(): string {
    return this.selectedDrive?.driveStatus?.statusName?.trim() || '';
  }

  hasVisibleRound(item: InterviewManagement): boolean {
    return !!item.currentRound && item.currentRound.trim() !== '' && item.currentRound.trim() !== '-';
  }

  hasVisibleTier(item: InterviewManagement): boolean {
    return Number(item.collegeTier) > 0;
  }

  hasVisibleDriveStatus(item: InterviewManagement): boolean {
    return this.getDriveStatusLabel(item).trim() !== '';
  }
}
