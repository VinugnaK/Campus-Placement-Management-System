import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';
import { ActivatedRoute, Router } from '@angular/router';

import { PanelistInterviewManagementService } from '../../services/panelist-interview-management.service';
import { AuthService } from '../../services/auth.service';
import {
  DriveCard,
  DriveStudentRaw,
  MyInterview,
  StudentProfileResponse,
  MyInterviewFeedbackResponse,
  InterviewStudentCard,
  GiveFeedbackRequest,
  InterviewStatusOption
} from '../../models/panelist-interview-management.model';

@Component({
  selector: 'app-panelist-interview-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './panelist-interview-management.html',
  styleUrls: ['./panelist-interview-management.css']
})
export class PanelistInterviewManagementComponent implements OnInit {
  currentDriveRouteId: number | null = null;
  drives: DriveCard[] = [];
  filteredDrives: DriveCard[] = [];

  selectedDrive: DriveCard | null = null;
  selectedDriveId: number | null = null;
  selectedDriveType: 'ONLINE' | 'OFFLINE' | string = '';

  studentCards: InterviewStudentCard[] = [];
  filteredStudentCards: InterviewStudentCard[] = [];

  myInterviews: MyInterview[] = [];
  myInterviewMap = new Map<string, MyInterview>();
  profileCache = new Map<number, StudentProfileResponse | null>();
  currentPanelistName = '';

  loadingDrives = false;
  loadingStudents = false;
  loadingProfile = false;
  loadingFeedback = false;
  startingInterview = false;
  submittingFeedback = false;
  initialLoadDone = false;

  driveSearch = '';
  studentSearch = '';

  errorMessage = '';
  successMessage = '';

  showProfileDrawer = false;
  showFeedbackDrawer = false;

  selectedStudent: InterviewStudentCard | null = null;
  selectedProfile: StudentProfileResponse | null = null;
  selectedFeedback: MyInterviewFeedbackResponse | null = null;

  interviewStatusOptions: InterviewStatusOption[] = [];

  feedbackForm: GiveFeedbackRequest = {
    interviewStatusId: 2,
    techSkillsRecommendation: '',
    feedback: ''
  };

  constructor(
    private interviewService: PanelistInterviewManagementService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const rawId = params.get('driveId');
      this.currentDriveRouteId = rawId ? Number(rawId) : null;

      if (this.currentDriveRouteId && this.drives.length > 0) {
        this.openDrivePage(this.currentDriveRouteId);
      } else if (!this.currentDriveRouteId) {
        this.selectedDrive = null;
        this.selectedDriveId = null;
        this.selectedDriveType = '';
        this.studentCards = [];
        this.filteredStudentCards = [];
        this.closeDrawers();
      }

      this.cdr.detectChanges();
    });

    this.loadInitialData();
  }

  loadInitialData(): void {
    this.clearMessages();
    this.loadingDrives = true;
    this.captureCurrentPanelist();

    this.interviewService.getInterviewStatusOptions().subscribe({
      next: (options) => {
        this.interviewStatusOptions = options?.length
          ? options
          : [
              { id: 1, label: 'Completed' },
              { id: 2, label: 'Rejected' },
              { id: 3, label: 'Pending' }
            ];

        if (!this.interviewStatusOptions.some((option) => option.id === this.feedbackForm.interviewStatusId)) {
          this.feedbackForm.interviewStatusId = this.interviewStatusOptions[0]?.id ?? 1;
        }

        this.cdr.detectChanges();
      },
      error: () => {
        this.interviewStatusOptions = [
          { id: 1, label: 'Completed' },
          { id: 2, label: 'Rejected' },
          { id: 3, label: 'Pending' }
        ];
        this.cdr.detectChanges();
      }
    });

    this.interviewService.getMyInterviews().subscribe({
      next: (res) => {
        this.myInterviews = res?.interviews ?? [];
        this.buildMyInterviewMap();
        this.cdr.detectChanges();
      },
      error: () => {
        this.myInterviews = [];
        this.myInterviewMap.clear();
        this.cdr.detectChanges();
      }
    });

    this.interviewService.getAllDrives()
      .pipe(
        finalize(() => {
          this.loadingDrives = false;
          this.initialLoadDone = true;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (res) => {
          this.drives = Array.isArray(res) ? res : [];
          this.filteredDrives = [...this.drives];
          if (this.currentDriveRouteId) {
            this.openDrivePage(this.currentDriveRouteId, true);
          }
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error(err);
          this.drives = [];
          this.filteredDrives = [];
          this.errorMessage = 'Unable to load drives.';
          this.cdr.detectChanges();
        }
      });
  }

  private buildMyInterviewMap(): void {
    this.myInterviewMap.clear();
    for (const item of this.myInterviews) {
      const key = this.getInterviewKey(item.studentId, item.studentName, item.email, item.roundName);
      this.myInterviewMap.set(key, item);
    }
  }

  onDriveSearch(): void {
    const q = this.driveSearch.trim().toLowerCase();

    if (!q) {
      this.filteredDrives = [...this.drives];
      this.cdr.detectChanges();
      return;
    }

    this.filteredDrives = this.drives.filter((d) => {
      const college = d.collegeNames?.collegeName ?? '';
      const type = d.driveType ?? '';
      const status = d.driveStatus?.statusName ?? '';
      const date = `${d.startDate ?? ''} ${d.endDate ?? ''}`;

      return `${college} ${type} ${status} ${date}`.toLowerCase().includes(q);
    });

    this.cdr.detectChanges();
  }

  selectDrive(drive: DriveCard, silent = false): void {
    const driveId = this.getDriveId(drive);
    if (!driveId) {
      if (!silent) {
        this.errorMessage =
          'This drive row does not contain driveId/id from backend. Without driveId, students cannot be loaded.';
      }
      return;
    }

    this.router.navigate(['/panelist-interview-management', driveId]);
  }

  openDrivePage(driveId: number, silent = false): void {
    if (!silent) {
      this.clearMessages();
    }

    const drive = this.drives.find((item) => this.getDriveId(item) === driveId) ?? null;
    this.selectedDrive = drive;

    if (!drive) {
      this.selectedDriveId = null;
      this.selectedDriveType = '';
      this.studentCards = [];
      this.filteredStudentCards = [];
      this.cdr.detectChanges();

      if (!silent) {
        this.errorMessage = 'Selected drive could not be found.';
      }
      return;
    }

    this.selectedDriveId = driveId;
    this.selectedDriveType = (drive.driveType ?? '').toString().toUpperCase();
    this.cdr.detectChanges();

    this.loadStudentsForDrive(driveId);
  }

  private getDriveId(drive: DriveCard): number | null {
    return (drive.driveId ?? drive.id ?? null) as number | null;
  }

  loadStudentsForDrive(driveId: number): void {
    this.loadingStudents = true;
    this.studentCards = [];
    this.filteredStudentCards = [];
    this.profileCache.clear();
    this.cdr.detectChanges();

    this.interviewService.getStudentsByDrive(driveId)
      .pipe(
        finalize(() => {
          this.loadingStudents = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (res) => {
          const driveType = (res?.driveType || this.selectedDriveType || '').toUpperCase();
          const students = res?.students ?? [];
          const merged = this.mergeAndDedupeStudents(students, driveType);
          this.enrichStudentCardsWithProfiles(merged);
        },
        error: (err) => {
          console.error(err);
          this.errorMessage = 'Unable to load students for the selected drive.';
          this.cdr.detectChanges();
        }
      });
  }

  private mergeAndDedupeStudents(rows: DriveStudentRaw[], driveType: string): InterviewStudentCard[] {
    const deduped = new Map<string, InterviewStudentCard>();

    for (const raw of rows) {
      const card = this.mergeStudentCard(raw, driveType);
      const key = this.getInterviewKey(card.studentId, card.studentName, card.email, card.roundName);
      const existing = deduped.get(key);

      if (!existing || this.getCardPriority(card) >= this.getCardPriority(existing)) {
        deduped.set(key, card);
      }
    }

    return Array.from(deduped.values());
  }

  private mergeStudentCard(raw: DriveStudentRaw, driveType: string): InterviewStudentCard {
    const key = this.getInterviewKey(raw.studentId, raw.studentName, raw.email, raw.currentRound);
    const mine = this.myInterviewMap.get(key);

    const studentId = raw.studentId ?? mine?.studentId ?? null;
    const rawStatus = (raw.interviewStatus ?? mine?.interviewStatus ?? '').trim();
    const normalizedRawStatus = rawStatus.toLowerCase();
    const normalizedDriveType = (driveType || '').toUpperCase();
    const isMine = !!mine;
    const isAssignedOnline = normalizedDriveType === 'ONLINE';
    const hasFeedback = !!(mine?.feedback || mine?.techSkillsRecommendation);
    const isRejected = normalizedRawStatus.includes('reject');
    const isCompleted = normalizedRawStatus.includes('completed') || normalizedRawStatus.includes('selected');

    let badgeText: InterviewStudentCard['badgeText'] = 'Not Interviewed';
    let actionType: InterviewStudentCard['actionType'] = 'start';

    if (hasFeedback) {
      badgeText = 'Interviewed by me';
      actionType = 'none';
    } else if (normalizedDriveType === 'ONLINE') {
      badgeText = normalizedRawStatus.includes('pending') || normalizedRawStatus.includes('progress')
        ? 'Pending'
        : 'Completed';
      actionType = 'giveFeedback';
    } else if (isMine) {
      badgeText = 'Pending';
      actionType = 'giveFeedback';
    } else {
      badgeText = 'Not Interviewed';
      actionType = 'start';
    }

    return {
      studentId,
      studentName: raw.studentName ?? mine?.studentName ?? 'Student',
      email: raw.email ?? mine?.email ?? '',
      collegeName: raw.collegeName ?? mine?.collegeName ?? '',
      collegeTier: mine?.collegeTier != null ? String(mine.collegeTier) : 'NA',
      roundName: raw.currentRound ?? mine?.roundName ?? 'NA',
      interviewStatusRaw: rawStatus || 'NA',
      date: raw.date ?? mine?.date ?? raw.slotStartTime ?? mine?.slot?.driveDay?.driveDate ?? '',
      slotStartTime: raw.slotStartTime ?? mine?.slot?.driveDay?.startTime ?? '',
      slotEndTime: raw.slotEndTime ?? mine?.slot?.driveDay?.endTime ?? '',
      resumeLink: raw.resumeLink ?? '',
      isMine,
      isAssignedOnline,
      driveType: normalizedDriveType,
      hasFeedback,
      isRejected,
      isCompleted,
      interviewedByOthers: false,
      timelineLoaded: false,
      interviewerName: '',
      timelineItems: [],
      badgeText,
      actionType
    };
  }

  private enrichStudentCardsWithProfiles(cards: InterviewStudentCard[]): void {
    const requests = cards.map((card) => {
      if (!card.studentId) {
        return of(null);
      }

      if (this.profileCache.has(card.studentId)) {
        return of(this.profileCache.get(card.studentId) ?? null);
      }

      return this.interviewService.getStudentProfile(card.studentId).pipe(
        catchError((err) => {
          console.error('Unable to load timeline for student', card.studentId, err);
          return of(null);
        })
      );
    });

    if (!requests.length) {
      this.studentCards = cards;
      this.filteredStudentCards = [...cards];
      this.cdr.detectChanges();
      return;
    }

    forkJoin(requests).subscribe((profiles) => {
      const enriched = cards.map((card, index) => {
        const profile = profiles[index];

        if (card.studentId) {
          this.profileCache.set(card.studentId, profile);
        }

        return this.applyTimelineState(card, profile);
      });

      this.studentCards = this.sortStudentCards(enriched);
      this.filteredStudentCards = [...this.studentCards];
      this.cdr.detectChanges();
    });
  }

  private applyTimelineState(card: InterviewStudentCard, profile: StudentProfileResponse | null): InterviewStudentCard {
    const timeline = Array.isArray(profile?.interviewTimeline) ? profile!.interviewTimeline! : [];
    const matchingRound = timeline.find((item) => this.isSameRound(item?.roundName, card.roundName));
    const timelineStatus = String(matchingRound?.status ?? '').trim();
    const normalizedTimelineStatus = timelineStatus.toLowerCase();
    const interviewerName = String(matchingRound?.interviewerName ?? '').trim();
    const handledByMe = this.namesMatch(interviewerName, this.currentPanelistName);
    const handledBySomeone = !!interviewerName;
    const roundRejected = normalizedTimelineStatus.includes('reject');
    const roundCompleted = normalizedTimelineStatus.includes('complete') || normalizedTimelineStatus.includes('select');
    const roundFeedbackSubmitted = !!String(matchingRound?.feedback ?? '').trim() || roundRejected || roundCompleted;
    const overallRejected = card.isRejected || timeline.some((item) =>
      String(item?.status ?? '').toLowerCase().includes('reject')
    );
    const overallCompleted = card.isCompleted || this.isFinalCompletedStatus(card.interviewStatusRaw) || (
      !!timeline.length &&
      !overallRejected &&
      roundCompleted &&
      this.isLastTimelineRound(timeline, card.roundName)
    );

    let badgeText: InterviewStudentCard['badgeText'] = card.badgeText;
    let actionType: InterviewStudentCard['actionType'] = card.actionType;
    let interviewedByOthers = false;
    const hasSubmittedFeedback = roundFeedbackSubmitted;

    if (overallRejected) {
      badgeText = 'Rejected';
      actionType = 'none';
    } else if (overallCompleted) {
      badgeText = 'Completed';
      actionType = 'none';
    } else if (card.driveType === 'ONLINE') {
      if (hasSubmittedFeedback) {
        badgeText = 'Interviewed by me';
        actionType = 'none';
      } else {
        badgeText = 'Pending';
        actionType = 'giveFeedback';
      }
    } else if (hasSubmittedFeedback) {
      badgeText = 'Interviewed by me';
      actionType = 'none';
    } else if (handledByMe) {
      badgeText = 'Interviewed by me';
      actionType = 'giveFeedback';
    } else if (handledBySomeone) {
      badgeText = 'Interviewed by others';
      actionType = 'none';
      interviewedByOthers = true;
    } else {
      badgeText = 'Not Interviewed';
      actionType = card.driveType === 'OFFLINE' ? 'start' : card.actionType;
    }

    return {
      ...card,
      collegeTier: profile?.collegeTier ? String(profile.collegeTier) : card.collegeTier,
      hasFeedback: hasSubmittedFeedback,
      isRejected: overallRejected,
      isCompleted: overallCompleted,
      interviewedByOthers,
      timelineLoaded: true,
      interviewerName,
      timelineItems: timeline,
      badgeText,
      actionType
    };
  }

  private sortStudentCards(cards: InterviewStudentCard[]): InterviewStudentCard[] {
    return [...cards].sort((left, right) => {
      const priorityDiff = this.getCardPriority(right) - this.getCardPriority(left);
      if (priorityDiff !== 0) {
        return priorityDiff;
      }

      return `${left.studentName} ${left.roundName}`.localeCompare(`${right.studentName} ${right.roundName}`);
    });
  }

  private getCardPriority(card: InterviewStudentCard): number {
    if (card.actionType === 'giveFeedback') return 6;
    if (card.actionType === 'start') return 5;
    if (card.badgeText === 'Interviewed by me') return 4;
    if (card.interviewedByOthers || card.badgeText === 'Interviewed by others') return 3;
    if (card.isCompleted || card.badgeText === 'Completed') return 2;
    if (card.isRejected || card.badgeText === 'Rejected') return 1;
    return 0;
  }

  onStudentSearch(): void {
    const q = this.studentSearch.trim().toLowerCase();

    if (!q) {
      this.filteredStudentCards = [...this.studentCards];
      this.cdr.detectChanges();
      return;
    }

    this.filteredStudentCards = this.studentCards.filter((s) =>
      `${s.studentName} ${s.email} ${s.collegeName} ${s.roundName} ${s.badgeText}`
        .toLowerCase()
        .includes(q)
    );

    this.cdr.detectChanges();
  }

  viewProfile(student: InterviewStudentCard): void {
    this.clearMessages();
    this.selectedStudent = student;

    if (!student.studentId) {
      this.errorMessage =
        'studentId is missing from backend response, so profile cannot be opened for this row.';
      return;
    }

    this.loadingProfile = true;
    this.showProfileDrawer = true;
    this.showFeedbackDrawer = false;
    this.selectedProfile = null;
    this.cdr.detectChanges();

    this.interviewService.getStudentProfile(student.studentId)
      .pipe(finalize(() => {
        this.loadingProfile = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (res) => {
          if (student.studentId) {
            this.profileCache.set(student.studentId, res);
          }
          this.selectedProfile = res;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error(err);
          this.errorMessage = 'Unable to load student profile.';
          this.cdr.detectChanges();
        }
      });
  }

  startInterview(student: InterviewStudentCard): void {
    this.clearMessages();
    this.selectedStudent = student;

    if (!student.studentId) {
      this.errorMessage =
        'studentId is missing from backend response, so interview cannot be started.';
      return;
    }

    this.startingInterview = true;
    this.cdr.detectChanges();

    this.interviewService.startInterview(student.studentId)
      .pipe(finalize(() => {
        this.startingInterview = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: () => {
          if (student.studentId) {
            this.profileCache.delete(student.studentId);
          }
          this.successMessage = 'Interview started successfully. You can now give feedback.';
          this.openFeedbackDrawerForStudent(student);

          if (this.selectedDriveId) {
            this.reloadMineThenStudents(this.selectedDriveId);
          }
        },
        error: (err) => {
          console.error(err);
          this.errorMessage = err?.error?.message || 'Unable to start interview.';
          this.cdr.detectChanges();
        }
      });
  }

  openGiveFeedback(student: InterviewStudentCard): void {
    this.clearMessages();
    this.openFeedbackDrawerForStudent(student);
  }

  private openFeedbackDrawerForStudent(student: InterviewStudentCard): void {
    this.selectedStudent = student;
    this.showFeedbackDrawer = true;
    this.showProfileDrawer = false;
    this.selectedFeedback = null;

    this.feedbackForm = {
      interviewStatusId: this.interviewStatusOptions[0]?.id ?? 1,
      techSkillsRecommendation: '',
      feedback: ''
    };

    this.cdr.detectChanges();
  }

  openViewFeedback(student: InterviewStudentCard): void {
    this.clearMessages();
    this.selectedStudent = student;

    if (!student.studentId) {
      this.errorMessage =
        'studentId is missing from backend response, so feedback cannot be opened.';
      return;
    }

    this.showFeedbackDrawer = true;
    this.showProfileDrawer = false;
    this.loadingFeedback = true;
    this.selectedFeedback = null;
    this.cdr.detectChanges();

    this.interviewService.getMyFeedback(student.studentId)
      .pipe(finalize(() => {
        this.loadingFeedback = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (res) => {
          this.selectedFeedback = res;
          this.cdr.detectChanges();
        },
        error: (err) => {
          console.error(err);
          this.errorMessage = 'Unable to load feedback.';
          this.cdr.detectChanges();
        }
      });
  }

  submitFeedback(): void {
    this.clearMessages();

    if (!this.selectedStudent?.studentId) {
      this.errorMessage = 'Student is not selected properly.';
      return;
    }

    if (!this.feedbackForm.feedback?.trim()) {
      this.errorMessage = 'Feedback is required.';
      return;
    }

    if (!this.feedbackForm.techSkillsRecommendation?.trim()) {
      this.errorMessage = 'Tech skill recommendation is required.';
      return;
    }

    this.submittingFeedback = true;
    this.cdr.detectChanges();

    this.interviewService
      .submitFeedback(this.selectedStudent.studentId, this.feedbackForm)
      .pipe(finalize(() => {
        this.submittingFeedback = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (res) => {
          if (this.selectedStudent?.studentId) {
            this.profileCache.delete(this.selectedStudent.studentId);
          }
          this.successMessage =
            res?.nextRoundCreated
              ? 'Feedback submitted. Next round was created.'
              : 'Feedback submitted successfully.';

          this.showFeedbackDrawer = false;
          this.cdr.detectChanges();

          if (this.selectedDriveId) {
            this.reloadMineThenStudents(this.selectedDriveId);
          }
        },
        error: (err) => {
          console.error(err);
          const rawMessage = String(
            err?.error?.message ??
            err?.error ??
            err?.message ??
            ''
          ).trim();

          if (rawMessage.toLowerCase().includes('no value present')) {
            this.successMessage = 'Feedback was submitted, but backend could not finish next-round processing. Refreshing latest status now.';
            this.showFeedbackDrawer = false;

            if (this.selectedDriveId) {
              this.reloadMineThenStudents(this.selectedDriveId);
            } else {
              this.cdr.detectChanges();
            }

            return;
          }

          this.errorMessage = rawMessage || 'Unable to submit feedback.';
          this.cdr.detectChanges();
        }
      });
  }

  private reloadMineThenStudents(driveId: number): void {
    this.profileCache.clear();
    this.interviewService.getMyInterviews().subscribe({
      next: (res) => {
        this.myInterviews = res?.interviews ?? [];
        this.buildMyInterviewMap();
        this.cdr.detectChanges();
        this.loadStudentsForDrive(driveId);
      },
      error: () => {
        this.loadStudentsForDrive(driveId);
      }
    });
  }

  closeDrawers(): void {
    this.showProfileDrawer = false;
    this.showFeedbackDrawer = false;
    this.selectedProfile = null;
    this.selectedFeedback = null;
    this.selectedStudent = null;
    this.cdr.detectChanges();
  }

  fullName(profile: StudentProfileResponse | null): string {
    if (!profile) return '';
    return `${profile.firstName ?? ''} ${profile.lastName ?? ''}`.trim();
  }

  initials(profile: StudentProfileResponse | null): string {
    const first = profile?.firstName?.charAt(0) ?? '';
    const last = profile?.lastName?.charAt(0) ?? '';
    return `${first}${last}`.toUpperCase() || 'ST';
  }

  getStudentKey(name?: string | null, email?: string | null): string {
    return `${(name ?? '').trim().toLowerCase()}|${(email ?? '').trim().toLowerCase()}`;
  }

  getInterviewKey(
    studentId?: number | null,
    name?: string | null,
    email?: string | null,
    roundName?: string | null
  ): string {
    const identity = studentId != null && studentId > 0
      ? `id:${studentId}`
      : this.getStudentKey(name, email);

    return `${identity}|${(roundName ?? '').trim().toLowerCase()}`;
  }

  formatDate(value?: string | null): string {
    if (!value) return 'NA';
    return value;
  }

  formatTimeRange(start?: string | null, end?: string | null): string {
    if (!start && !end) return 'NA';
    if (start && end) return `${start} - ${end}`;
    return start || end || 'NA';
  }

  trackDrive(_: number, item: DriveCard): string {
    return `${item.driveId ?? item.id ?? 'x'}-${item.startDate ?? ''}-${item.collegeNames?.collegeName ?? ''}`;
  }

  trackStudent(_: number, item: InterviewStudentCard): string {
    return `${item.studentId ?? 'x'}-${item.roundName}-${item.studentName}-${item.email}`;
  }

  backToDrives(): void {
    this.router.navigate(['/panelist-interview-management']);
  }

  getStudentTagClass(student: InterviewStudentCard): string {
    if (student.isRejected) return 'rejected';
    if (student.isCompleted) return 'completed';
    if (student.interviewedByOthers) return 'pending';
    if (student.hasFeedback) return 'selected';
    if (student.badgeText === 'Pending') return 'pending';
    return 'default';
  }

  getStudentTagText(student: InterviewStudentCard): string {
    if (student.isRejected) return 'Rejected';
    if (student.isCompleted) return 'Completed';
    return student.badgeText;
  }

  canStartInterview(student: InterviewStudentCard): boolean {
    return student.actionType === 'start' && student.driveType === 'OFFLINE' && !student.hasFeedback && !student.interviewedByOthers;
  }

  canGiveFeedback(student: InterviewStudentCard): boolean {
    return student.actionType === 'giveFeedback';
  }

  canViewFeedback(student: InterviewStudentCard): boolean {
    return student.actionType === 'viewFeedback';
  }

  isInProgress(student: InterviewStudentCard): boolean {
    return student.actionType === 'giveFeedback';
  }

  getStudentStateSummary(student: InterviewStudentCard): string {
    if (student.isRejected) {
      return 'Rejected in one of the rounds for this drive.';
    }

    if (student.isCompleted) {
      return 'All rounds for the current student flow are completed.';
    }

    if (student.driveType === 'ONLINE') {
      return student.hasFeedback
        ? 'Feedback already submitted. Only profile view is available now.'
        : 'Online drives show only students assigned to you by random allocation.';
    }

    if (student.badgeText === 'Interviewed by me') {
      return student.hasFeedback
        ? 'You already submitted feedback for this round.'
        : 'This round is already being handled by you.';
    }

    if (student.badgeText === 'Interviewed by others') {
      return student.interviewerName
        ? `This round is already handled by ${student.interviewerName}.`
        : 'This round is already handled by another panelist.';
    }

    return 'This student is available for you to start the interview.';
  }

  getTimelineChipClass(status?: string | null): string {
    const value = String(status ?? '').toLowerCase();

    if (value.includes('reject')) return 'rejected';
    if (value.includes('complete') || value.includes('select')) return 'completed';
    if (value.includes('start') || value.includes('progress') || value.includes('pending')) return 'pending';
    return 'default';
  }

  private captureCurrentPanelist(): void {
    const user = this.authService.getCurrentUser();
    this.currentPanelistName = this.resolvePanelistName(user);

    if (this.currentPanelistName) {
      return;
    }

    this.authService.getSessionUser().subscribe({
      next: (sessionUser: any) => {
        this.authService.setCurrentUser(sessionUser);
        this.currentPanelistName = this.resolvePanelistName(sessionUser);
        this.cdr.detectChanges();
      },
      error: () => {
        this.currentPanelistName = '';
      }
    });
  }

  private resolvePanelistName(user: any): string {
    return String(
      user?.name ??
      user?.fullName ??
      user?.employeeName ??
      user?.username ??
      user?.email ??
      ''
    ).trim();
  }

  private namesMatch(left?: string | null, right?: string | null): boolean {
    const normalize = (value?: string | null) =>
      String(value ?? '')
        .trim()
        .toLowerCase()
        .replace(/\s+/g, ' ');

    const a = normalize(left);
    const b = normalize(right);

    return !!a && !!b && a === b;
  }

  private isSameRound(left?: string | null, right?: string | null): boolean {
    const normalize = (value?: string | null) =>
      String(value ?? '')
        .trim()
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, ' ');

    return normalize(left) === normalize(right);
  }

  private isFinalCompletedStatus(status?: string | null): boolean {
    const value = String(status ?? '').toLowerCase();
    return value.includes('completed') || value.includes('selected');
  }

  private isLastTimelineRound(timeline: StudentProfileResponse['interviewTimeline'], roundName: string): boolean {
    const list = Array.isArray(timeline) ? timeline : [];
    if (!list.length) {
      return false;
    }

    const last = list[list.length - 1];
    return this.isSameRound(last?.roundName, roundName);
  }

  private clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }
}
