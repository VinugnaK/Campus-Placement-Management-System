import { Component, OnInit, ChangeDetectorRef, ElementRef, HostListener, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { forkJoin, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';

import { DriveService } from '../../services/drive.service';
import {
  DriveDetail,
  DriveJobPayload,
  PanelistRequirementByDayPayload,
  DriveDaySlotPayload,
  CreateOnlineDrivePayload,
  CreateOfflineDrivePayload
} from '../../models/drive.model';

type DriveMode = 'Online' | 'Offline';

interface JobOption {
  id: number;
  jobRole: string;
  employeeId: number;
  tier: number;
}

interface TierObj {
  id?: number;
  tierNumber?: number;
}

interface CollegeOption {
  id: number;
  name: string;
  location: string;
  tier: number | TierObj;
  statusId?: number;
}

interface UiDriveJob extends DriveJobPayload {
  jobId?: number | null;
}

@Component({
  selector: 'app-drive-schedule',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, HttpClientModule],
  templateUrl: './drive-schedule.html',
  styleUrl: './drive-schedule.css'
})
export class DriveSchedule implements OnInit {
  @ViewChild('collegeDropdownWrap') collegeDropdownWrap?: ElementRef<HTMLElement>;

  isEditMode = false;
  driveId: number | null = null;

  loading = false;
  submitting = false;
  error = '';
  success = '';

  startDate = '';
  endDate = '';
  driveType: DriveMode = 'Online';
  driveStatus = 'SCHEDULED';

  driveStatuses: string[] = ['SCHEDULED', 'CANCELLED', 'IN PROGRESS', 'COMPLETED'];

  offlineCollegeId: number | null = null;
  onlineCollegeIds: number[] = [];

  selectedCollegeDisplay = '';

  colleges: CollegeOption[] = [];
  jobsMaster: JobOption[] = [];
  streamOptions: string[] = [];
  courseOptions: string[] = [];

  jobs: UiDriveJob[] = [this.createEmptyJob()];
  panelistRequirement: PanelistRequirementByDayPayload[] = [this.createEmptyPanelistDay()];
  slots: DriveDaySlotPayload[] = [this.createEmptySlotDay()];
  courseSearchTerms: string[] = [''];
  openCourseDropdownIndex: number | null = null;

  collegeSearchTerm = '';
  showCollegeDropdown = false;

  constructor(
    private driveService: DriveService,
    private route: ActivatedRoute,
    private router: Router,
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const mode = this.route.snapshot.queryParamMap.get('mode');
    const id = this.route.snapshot.queryParamMap.get('id');

    this.isEditMode = mode === 'edit' && !!id;
    this.driveId = id ? Number(id) : null;

    this.loadInitialData();
  }

  @HostListener('document:click', ['$event'])
  @HostListener('document:touchstart', ['$event'])
  closeDropdownsOnOutsideInteraction(event: Event): void {
    const target = event.target as HTMLElement | null;
    if (!target) return;

    const dropdownElement = this.collegeDropdownWrap?.nativeElement;
    if (
      this.showCollegeDropdown &&
      dropdownElement &&
      !dropdownElement.contains(target)
    ) {
      this.showCollegeDropdown = false;
    }

    if (
      this.openCourseDropdownIndex !== null &&
      !target.closest('.course-dropdown-wrap')
    ) {
      this.openCourseDropdownIndex = null;
    }

    this.cdr.detectChanges();
  }

  private createEmptyJob(): UiDriveJob {
    return {
      jobId: null,
      jobTitle: '',
      streamName: '',
      courseNames: [],
      package: '',
      min10thPercent: 0,
      min12thPercent: 0,
      minCgpa: 0,
      maxBacklogs: 0
    };
  }

  private createEmptyPanelistDay(): PanelistRequirementByDayPayload {
    return {
      date: '',
      panelistRequirement: {
        hrRequired: 0,
        technicalRequired: 0,
        g13Required: 0
      }
    };
  }

  private createEmptySlotDay(): DriveDaySlotPayload {
    return {
      driveDay: { driveDate: '' },
      slots: [{ startTime: '', endTime: '' }]
    };
  }

  private loadInitialData(): void {
    this.loading = true;
    this.error = '';
    this.success = '';

    const colleges$ = this.http.get<any>('/api/colleges').pipe(
      catchError((err) => {
        console.error('COLLEGES LOAD ERROR', err);
        return of([]);
      })
    );

    const jobs$ = this.http.get<any>('/api/job').pipe(
      catchError((err) => {
        console.error('JOBS LOAD ERROR', err);
        return of([]);
      })
    );

    const streams$ = this.http.get<any>('/api/streams').pipe(
      catchError((err) => {
        console.error('STREAMS LOAD ERROR', err);
        return of([]);
      })
    );

    const courses$ = this.http.get<any>('/api/courses').pipe(
      catchError((err) => {
        console.error('COURSES LOAD ERROR', err);
        return of([]);
      })
    );

    const drive$ =
      this.isEditMode && this.driveId
        ? this.driveService.getDriveById(this.driveId).pipe(
            catchError((err) => {
              console.error('DRIVE LOAD ERROR', err);
              this.error = 'Failed to load drive data';
              return of(null);
            })
          )
        : of(null);

    forkJoin({
      colleges: colleges$,
      jobs: jobs$,
      streams: streams$,
      courses: courses$,
      drive: drive$
    })
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe(({ colleges, jobs, streams, courses, drive }) => {
        this.colleges = this.normalizeColleges(colleges).filter(
          (c) => Number(c.statusId ?? 1) === 1
        );
        this.jobsMaster = this.normalizeJobs(jobs);
        this.streamOptions = this.normalizeStreams(streams);
        this.courseOptions = this.normalizeCourses(courses);

        if (drive) {
          console.log('DRIVE DETAIL = ', drive);
          this.patchFormFromDetail(drive as DriveDetail);
        } else {
          this.jobs = [this.createEmptyJob()];
          this.panelistRequirement = [this.createEmptyPanelistDay()];
          this.slots = [this.createEmptySlotDay()];
        }

        this.cdr.detectChanges();
      });
  }

  private normalizeColleges(data: any): CollegeOption[] {
    const raw = Array.isArray(data)
      ? data
      : Array.isArray(data?.content)
      ? data.content
      : Array.isArray(data?.data)
      ? data.data
      : [];

    return raw.map((c: any) => ({
      id: Number(c.id),
      name: String(c.name ?? '').trim(),
      location: String(c.location ?? '').trim(),
      tier: c.tier,
      statusId: Number(c.statusId ?? c.statusid ?? 1)
    }));
  }

  private normalizeJobs(data: any): JobOption[] {
    const raw = Array.isArray(data)
      ? data
      : Array.isArray(data?.content)
      ? data.content
      : Array.isArray(data?.data)
      ? data.data
      : [];

    return raw.map((j: any) => ({
      id: Number(j.id),
      jobRole: String(j.jobRole ?? '').trim(),
      employeeId: Number(j.employeeId ?? 0),
      tier: Number(this.extractTierId(j.tier))
    }));
  }

  private normalizeCourses(data: any): string[] {
    const raw = Array.isArray(data)
      ? data
      : Array.isArray(data?.content)
      ? data.content
      : Array.isArray(data?.data)
      ? data.data
      : [];

    return raw
      .map((c: any) => String(c.courseName ?? '').trim())
      .filter(Boolean);
  }

  private normalizeStreams(data: any): string[] {
    const raw = Array.isArray(data)
      ? data
      : Array.isArray(data?.content)
      ? data.content
      : Array.isArray(data?.data)
      ? data.data
      : [];

    return raw
      .map((s: any) => String(s.streamName ?? '').trim())
      .filter(Boolean);
  }

  patchFormFromDetail(detail: any): void {
    console.log('ONLINE/OFFLINE DRIVE DETAIL = ', detail);

    this.startDate = this.toInputDate(detail.startDate || '');
    this.endDate = this.toInputDate(detail.endDate || '');
    this.driveType = ((detail.driveType?.mode || 'Online').trim() as DriveMode);
    this.driveStatus = (detail.driveStatus?.statusName || 'SCHEDULED').trim();

    this.patchCollegeSelection(detail);

    this.jobs = (detail.jobs || []).length
      ? (detail.jobs || []).map((j: any) => {
          const title = this.clean(j.jobTitle);
          const matched = this.findBestMatchingJob(title);
          const courseNames = this.normalizeJobCourseNames(j);

          return {
            jobId: matched?.id ?? null,
            jobTitle: title,
            streamName: this.clean(j.streamName ?? j.stream?.streamName ?? ''),
            courseNames,
            package: this.clean(j.package),
            min10thPercent: Number(j.min10thPercent ?? 0),
            min12thPercent: Number(j.min12thPercent ?? 0),
            minCgpa: Number(j.minCgpa ?? 0),
            maxBacklogs: Number(j.maxBacklogs ?? 0)
          };
        })
      : [this.createEmptyJob()];

    this.panelistRequirement = (detail.panelistDrive || []).length
      ? (detail.panelistDrive || []).map((p: any) => ({
          date: this.toInputDate(p.date),
          panelistRequirement: {
            hrRequired: Number(p.panelistRequirement?.hrRequired ?? 0),
            technicalRequired: Number(p.panelistRequirement?.technicalRequired ?? 0),
            g13Required: Number(p.panelistRequirement?.g13Required ?? 0)
          }
        }))
      : [this.createEmptyPanelistDay()];

    if (this.driveType === 'Online') {
      this.slots = (detail.slots || []).length
        ? (detail.slots || []).map((s: any) => ({
            driveDay: {
              driveDate: this.toInputDate(s.driveDay?.driveDate || '')
            },
            slots: (s.slots || []).length
              ? (s.slots || []).map((slot: any) => ({
                  startTime: this.toTimeValue(slot.startTime),
                  endTime: this.toTimeValue(slot.endTime)
                }))
              : [{ startTime: '', endTime: '' }]
          }))
        : [this.createEmptySlotDay()];
    } else {
      this.slots = [this.createEmptySlotDay()];
    }

    this.refreshAllJobRows();
    this.onCollegeSelectionChange();
    this.cdr.detectChanges();
  }

  private patchCollegeSelection(detail: any): void {
    this.selectedCollegeDisplay = '';
    this.offlineCollegeId = null;
    this.onlineCollegeIds = [];

    const offlineCollegeName =
      this.clean(detail?.college?.collegeName) ||
      this.clean(detail?.college?.name) ||
      this.clean(detail?.collegeName?.collegeName) ||
      this.clean(detail?.collegeName?.name);

    if (this.driveType === 'Offline' && offlineCollegeName) {
      const match = this.colleges.find(
        (c) => c.name.toLowerCase() === offlineCollegeName.toLowerCase()
      );

      if (match) {
        this.offlineCollegeId = match.id;
        this.selectedCollegeDisplay =
          `${match.name} (${match.location}) - Tier ${this.extractTierId(match.tier)}`;
      } else {
        this.selectedCollegeDisplay = offlineCollegeName;
      }

      console.log('selectedCollegeDisplay = ', this.selectedCollegeDisplay);
      return;
    }

    const lines: string[] = [];
    const matchedIds: number[] = [];

    const pushCollege = (name: string, location?: string, tier?: any) => {
      const cleanName = this.clean(name);
      if (!cleanName) return;

      const matched = this.colleges.find(
        (c) => this.clean(c.name).toLowerCase() === cleanName.toLowerCase()
      );

      const finalLocation = this.clean(location) || this.clean(matched?.location);
      const finalTier = this.extractTierId(tier || matched?.tier);

      const line =
        `${cleanName}` +
        `${finalLocation ? ` (${finalLocation})` : ''}` +
        `${finalTier ? ` - Tier ${finalTier}` : ''}`;

      if (!lines.includes(line)) {
        lines.push(line);
      }

      if (matched && !matchedIds.includes(matched.id)) {
        matchedIds.push(matched.id);
      }
    };

    if (Array.isArray(detail?.collegeName)) {
      detail.collegeName.forEach((item: any) => {
        pushCollege(item?.collegeName || item?.name, item?.location, item?.tier);
      });
    }

    if (Array.isArray(detail?.colleges)) {
      detail.colleges.forEach((item: any) => {
        pushCollege(item?.collegeName || item?.name, item?.location, item?.tier);
      });
    }

    if (Array.isArray(detail?.college)) {
      detail.college.forEach((item: any) => {
        pushCollege(item?.collegeName || item?.name, item?.location, item?.tier);
      });
    }

    const commaSeparated =
      this.clean(detail?.collegeNames?.collegeName) ||
      this.clean(detail?.collegeName?.collegeName);

    if (commaSeparated) {
      commaSeparated
        .split(',')
        .map((x: string) => this.clean(x))
        .filter(Boolean)
        .forEach((name: string) => pushCollege(name));
    }

    if (!lines.length && detail && typeof detail === 'object') {
      Object.keys(detail).forEach((key) => {
        const value = detail[key];

        if (Array.isArray(value)) {
          value.forEach((item: any) => {
            if (item && typeof item === 'object') {
              const possibleName = this.clean(item?.collegeName || item?.name);
              if (possibleName) {
                pushCollege(possibleName, item?.location, item?.tier);
              }
            }
          });
        }
      });
    }

    this.onlineCollegeIds = matchedIds;
    this.selectedCollegeDisplay = lines.join('\n');

    console.log('selectedCollegeDisplay = ', this.selectedCollegeDisplay);
    console.log('onlineCollegeIds = ', this.onlineCollegeIds);
  }

  private findBestMatchingJob(title: string): JobOption | undefined {
    if (!title) return undefined;

    const allowed = this.availableJobs;
    return (
      allowed.find((j) => j.jobRole.toLowerCase() === title.toLowerCase()) ||
      this.jobsMaster.find((j) => j.jobRole.toLowerCase() === title.toLowerCase())
    );
  }

  private normalizeJobCourseNames(job: any): string[] {
    const direct = Array.isArray(job?.courseNames)
      ? job.courseNames
      : Array.isArray(job?.courseNames?.courseNames)
      ? job.courseNames.courseNames
      : [];

    const normalizedDirect = direct
      .map((course: any) => this.clean(course))
      .filter(Boolean);

    if (normalizedDirect.length) {
      return Array.from(new Set(normalizedDirect));
    }

    const branch = job?.branch;
    const fromBranch =
      typeof branch === 'string'
        ? [branch]
        : branch && typeof branch === 'object'
          ? [branch.courseName ?? branch.name ?? branch.branchName]
          : [];

    return Array.from(
      new Set(
        fromBranch
          .map((course: any) => this.clean(course))
          .filter(Boolean)
      )
    );
  }

  get selectedTierIds(): number[] {
    if (this.driveType === 'Offline') {
      const college = this.colleges.find((c) => c.id === this.offlineCollegeId);
      const tier = college ? this.extractTierId(college.tier) : 0;
      return tier ? [tier] : [];
    }

    const tierSet = new Set<number>();

    this.colleges
      .filter((c) => this.onlineCollegeIds.includes(c.id))
      .forEach((c) => {
        const tier = this.extractTierId(c.tier);
        if (tier) tierSet.add(tier);
      });

    return Array.from(tierSet);
  }

  get availableJobs(): JobOption[] {
    const tiers = this.selectedTierIds;
    if (!tiers.length) return [];
    return this.jobsMaster.filter((j) => tiers.includes(Number(j.tier)));
  }

  get selectedCollegeSummary(): string {
    return this.selectedCollegeDisplay;
  }

  get filteredOnlineColleges(): CollegeOption[] {
    const term = this.clean(this.collegeSearchTerm).toLowerCase();

    if (!term) {
      return this.colleges;
    }

    return this.colleges.filter((c) => {
      return (
        this.clean(c.name).toLowerCase().includes(term) ||
        this.clean(c.location).toLowerCase().includes(term) ||
        String(this.extractTierId(c.tier)).includes(term)
      );
    });
  }

  get selectedOnlineCollegeNames(): string {
    if (!this.onlineCollegeIds.length) {
      return '';
    }

    return this.colleges
      .filter((c) => this.onlineCollegeIds.includes(c.id))
      .map((c) => `${c.name} (${c.location}) - Tier ${this.extractTierId(c.tier)}`)
      .join(', ');
  }

  toggleCollegeDropdown(): void {
    if (this.isEditMode) return;
    this.showCollegeDropdown = !this.showCollegeDropdown;
  }

  selectOnlineCollege(collegeId: number): void {
    if (this.isEditMode) return;

    const college = this.colleges.find((c) => c.id === collegeId);
    if (!college) return;

    const collegeTier = this.extractTierId(college.tier);

    if (this.onlineCollegeIds.includes(collegeId)) {
      this.onlineCollegeIds = this.onlineCollegeIds.filter((id) => id !== collegeId);
      this.error = '';
      this.onCollegeSelectionChange();
      return;
    }

    if (this.onlineCollegeIds.length > 0) {
      const firstSelected = this.colleges.find((c) => c.id === this.onlineCollegeIds[0]);
      const selectedTier = firstSelected ? this.extractTierId(firstSelected.tier) : 0;

      if (selectedTier && collegeTier !== selectedTier) {
        this.error = 'Only colleges with the same tier can be selected';
        this.cdr.detectChanges();
        return;
      }
    }

    this.error = '';
    this.onlineCollegeIds = [...this.onlineCollegeIds, collegeId];
    this.onCollegeSelectionChange();
  }

  removeSelectedCollege(collegeId: number): void {
    this.onlineCollegeIds = this.onlineCollegeIds.filter((id) => id !== collegeId);
    this.error = '';
    this.onCollegeSelectionChange();
  }

  onCollegeSelectionChange(): void {
    const allowedJobIds = new Set(this.availableJobs.map((j) => j.id));

    this.jobs = this.jobs.map((row) => {
      if (row.jobId && !allowedJobIds.has(Number(row.jobId))) {
        return {
          ...row,
          jobId: null,
          jobTitle: ''
        };
      }
      return { ...row };
    });

    this.jobs = [...this.jobs];
    this.cdr.detectChanges();
  }

  onJobChange(index: number): void {
    const row = this.jobs[index];
    const selected = this.jobsMaster.find((j) => j.id === Number(row.jobId));

    if (selected) {
      row.jobTitle = selected.jobRole;
    } else {
      row.jobTitle = '';
    }

    this.jobs = [...this.jobs];
    this.cdr.detectChanges();
  }

  private refreshAllJobRows(): void {
    this.jobs = this.jobs.map((row) => {
      const byId = this.jobsMaster.find((j) => j.id === Number(row.jobId));
      const byTitle = this.jobsMaster.find(
        (j) => j.jobRole.toLowerCase() === this.clean(row.jobTitle).toLowerCase()
      );

      const matched = byId || byTitle;
      const streamName = this.clean(row.streamName);
      const courseNames = Array.from(
        new Set(
          (Array.isArray(row.courseNames) ? row.courseNames : [])
            .map((course) => this.clean(course))
            .filter(Boolean)
        )
      );

      return {
        ...row,
        jobId: matched?.id ?? row.jobId ?? null,
        jobTitle: matched?.jobRole ?? this.clean(row.jobTitle),
        streamName,
        courseNames
      };
    });

    this.jobs = [...this.jobs];
    this.syncCourseSearchTerms();
  }

  private getCourseJobKey(job: UiDriveJob, courseName: string): string {
    const streamName = this.clean(job.streamName).toLowerCase();
    const jobTitle = this.clean(job.jobTitle).toLowerCase();
    const course = this.clean(courseName).toLowerCase();
    return `${streamName}__${jobTitle}__${course}`;
  }

  isDuplicateCourseJob(index: number): boolean {
    const current = this.jobs[index];
    if (!current) return false;

    const streamName = this.clean(current.streamName);
    const jobTitle = this.clean(current.jobTitle);
    const courses = Array.isArray(current.courseNames) ? current.courseNames : [];

    if (!streamName || !jobTitle || !courses.length) return false;

    const currentKeys = courses
      .map((course) => this.getCourseJobKey(current, course))
      .filter(Boolean);

    return this.jobs.some((job, i) => {
      if (i === index) return false;
      if (!this.clean(job.streamName) || !this.clean(job.jobTitle)) return false;

      const sameStream = this.clean(job.streamName).toLowerCase() === streamName.toLowerCase();
      const sameJob = this.clean(job.jobTitle).toLowerCase() === jobTitle.toLowerCase();
      const otherCourses = Array.isArray(job.courseNames) ? job.courseNames : [];

      if (!sameStream || !sameJob || !otherCourses.length) return false;

      return otherCourses.some((course) =>
        currentKeys.includes(this.getCourseJobKey(current, course))
      );
    });
  }

  private hasDuplicateCourseJobPairs(): boolean {
    return this.jobs.some((_, index) => this.isDuplicateCourseJob(index));
  }

  extractTierId(value: any): number {
    if (value == null) return 0;
    if (typeof value === 'number') return Number(value);
    if (typeof value === 'object') return Number(value.id ?? value.tierNumber ?? 0);
    return Number(value) || 0;
  }

  isCourseSelected(job: UiDriveJob, courseName: string): boolean {
    return Array.isArray(job.courseNames) && job.courseNames.includes(courseName);
  }

  toggleCourseDropdown(index: number): void {
    if (!this.jobs[index]?.streamName) return;
    this.openCourseDropdownIndex = this.openCourseDropdownIndex === index ? null : index;
  }

  isCourseDropdownOpen(index: number): boolean {
    return this.openCourseDropdownIndex === index;
  }

  getFilteredCourseOptions(index: number): string[] {
    const term = this.clean(this.courseSearchTerms[index]).toLowerCase();
    if (!term) {
      return this.courseOptions;
    }

    return this.courseOptions.filter((course) =>
      this.clean(course).toLowerCase().includes(term)
    );
  }

  getSelectedCourseSummary(job: UiDriveJob): string {
    const selectedCourses = Array.isArray(job.courseNames) ? job.courseNames : [];
    const count = selectedCourses.length;
    if (!count) return 'Search and select courses';
    if (count === 1) return selectedCourses[0];
    return `${count} courses selected`;
  }

  toggleJobCourse(job: UiDriveJob, courseName: string): void {
    const selected = this.clean(courseName);
    if (!selected) return;

    const current = Array.isArray(job.courseNames) ? [...job.courseNames] : [];
    if (current.includes(selected)) {
      job.courseNames = current.filter((course) => course !== selected);
    } else {
      job.courseNames = [...current, selected];
    }

    this.jobs = [...this.jobs];
    this.cdr.detectChanges();
  }

  onStreamChange(index: number): void {
    const row = this.jobs[index];
    if (!row) return;

    row.streamName = this.clean(row.streamName);
    row.courseNames = [];
    this.courseSearchTerms[index] = '';
    this.openCourseDropdownIndex = null;
    this.error = '';

    this.jobs = [...this.jobs];
    this.cdr.detectChanges();
  }

  private clean(value: any): string {
    return String(value ?? '').trim();
  }

  private toInputDate(value: string): string {
    if (!value) return '';

    if (/^\d{4}-\d{2}-\d{2}$/.test(value)) return value;

    if (/^\d{2}-\d{2}-\d{4}$/.test(value)) {
      const [dd, mm, yyyy] = value.split('-');
      return `${yyyy}-${mm}-${dd}`;
    }

    return value;
  }

  private toBackendDate(value: string): string {
    const cleaned = this.clean(value);
    if (!cleaned) return '';

    if (/^\d{4}-\d{2}-\d{2}$/.test(cleaned)) return cleaned;

    if (/^\d{2}-\d{2}-\d{4}$/.test(cleaned)) {
      const [dd, mm, yyyy] = cleaned.split('-');
      return `${yyyy}-${mm}-${dd}`;
    }

    return cleaned;
  }

  private toTimeValue(value: string): string {
    const cleaned = this.clean(value);
    if (!cleaned) return '';
    return cleaned.length >= 5 ? cleaned.substring(0, 5) : cleaned;
  }

  private toBackendTime(value: string): string {
    const cleaned = this.clean(value);
    if (!cleaned) return '';
    return cleaned.length === 5 ? `${cleaned}:00` : cleaned;
  }

  addJob(): void {
    this.jobs.push(this.createEmptyJob());
    this.jobs = [...this.jobs];
    this.courseSearchTerms.push('');
  }

  removeJob(index: number): void {
    if (this.jobs.length > 1) {
      this.jobs.splice(index, 1);
      this.jobs = [...this.jobs];
      this.courseSearchTerms.splice(index, 1);
      if (this.openCourseDropdownIndex === index) {
        this.openCourseDropdownIndex = null;
      } else if (
        this.openCourseDropdownIndex !== null &&
        this.openCourseDropdownIndex > index
      ) {
        this.openCourseDropdownIndex -= 1;
      }
    }
  }

  addPanelistDay(): void {
    this.panelistRequirement.push(this.createEmptyPanelistDay());
    this.panelistRequirement = [...this.panelistRequirement];
  }

  removePanelistDay(index: number): void {
    if (this.panelistRequirement.length > 1) {
      this.panelistRequirement.splice(index, 1);
      this.panelistRequirement = [...this.panelistRequirement];
    }
  }

  addSlotDay(): void {
    this.slots.push(this.createEmptySlotDay());
    this.slots = [...this.slots];
  }

  removeSlotDay(index: number): void {
    if (this.slots.length > 1) {
      this.slots.splice(index, 1);
      this.slots = [...this.slots];
    }
  }

  addSlot(dayIndex: number): void {
    this.slots[dayIndex].slots.push({ startTime: '', endTime: '' });
    this.slots = [...this.slots];
  }

  removeSlot(dayIndex: number, slotIndex: number): void {
    if (this.slots[dayIndex].slots.length > 1) {
      this.slots[dayIndex].slots.splice(slotIndex, 1);
      this.slots = [...this.slots];
    }
  }

  submit(): void {
    this.error = '';
    this.success = '';

    if (!this.startDate || !this.endDate) {
      this.error = 'Start date and end date are required';
      return;
    }

    if (!this.isEditMode) {
      if (this.driveType === 'Offline' && !this.offlineCollegeId) {
        this.error = 'Please select a college';
        return;
      }

      if (this.driveType === 'Online' && !this.onlineCollegeIds.length) {
        this.error = 'Please select at least one college';
        return;
      }
    }

    const invalidJob = this.jobs.some(
      (j) => !j.jobId || !this.clean(j.jobTitle) || !this.clean(j.streamName) || !j.courseNames?.length
    );
    if (invalidJob) {
      this.error = 'Please select a stream and at least one course for every job';
      return;
    }

    if (this.hasDuplicateCourseJobPairs()) {
      this.error = 'Same course cannot be selected more than once for the same stream and job';
      return;
    }

    if (this.driveType === 'Online') {
      this.submitOnline();
    } else {
      this.submitOffline();
    }
  }

  private buildJobsPayload() {
    return this.jobs.map((j) => ({
      jobTitle: this.clean(j.jobTitle),
      streamName: this.clean(j.streamName),
      courseNames: Array.from(new Set((j.courseNames || []).map((course) => this.clean(course)).filter(Boolean))),
      package: this.clean(j.package),
      min10thPercent: Number(j.min10thPercent),
      min12thPercent: Number(j.min12thPercent),
      minCgpa: Number(j.minCgpa),
      maxBacklogs: Number(j.maxBacklogs)
    }));
  }

  private buildPanelistPayload() {
    return this.panelistRequirement.map((p) => ({
      date: this.toBackendDate(p.date),
      panelistRequirement: {
        hrRequired: Number(p.panelistRequirement.hrRequired),
        technicalRequired: Number(p.panelistRequirement.technicalRequired),
        g13Required: Number(p.panelistRequirement.g13Required)
      }
    }));
  }

  private submitOffline(): void {
    this.submitting = true;

    const jobsPayload = this.buildJobsPayload();
    const panelistPayload = this.buildPanelistPayload();

    if (this.isEditMode && this.driveId) {
      const payload: any = {
        startDate: this.toBackendDate(this.startDate),
        endDate: this.toBackendDate(this.endDate),
        jobs: jobsPayload,
        panelistRequirement: panelistPayload
      };

      console.log('UPDATE OFFLINE PAYLOAD', payload);

      this.driveService.updateOfflineDrive(this.driveId, payload).subscribe({
        next: () => {
          this.submitting = false;
          this.router.navigate(['/drives', this.driveId]);
        },
        error: (err) => {
          console.error('UPDATE OFFLINE ERROR', err);
          this.submitting = false;
          this.error =
            err?.error?.message ||
            err?.error?.error ||
            err?.error ||
            'Failed to update offline drive';
          this.cdr.detectChanges();
        }
      });
      return;
    }

    const college = this.colleges.find((c) => c.id === this.offlineCollegeId);

    const payload: CreateOfflineDrivePayload = {
      startDate: this.toBackendDate(this.startDate),
      endDate: this.toBackendDate(this.endDate),
      college: {
        collegeName: this.clean(college?.name)
      },
      jobs: jobsPayload,
      panelistRequirement: panelistPayload
    };

    console.log('CREATE OFFLINE PAYLOAD', payload);

    this.driveService.scheduleOfflineDrive(payload).subscribe({
      next: () => {
        this.submitting = false;
        this.router.navigate(['/drives']);
      },
      error: (err) => {
        console.error('CREATE OFFLINE ERROR', err);
        this.submitting = false;
        this.error =
          err?.error?.message ||
          err?.error?.error ||
          err?.error ||
          'Failed to create offline drive';
        this.cdr.detectChanges();
      }
    });
  }

  private submitOnline(): void {
    this.submitting = true;

    const normalizedSlots: DriveDaySlotPayload[] = this.slots.map((day) => ({
      driveDay: {
        driveDate: this.toBackendDate(day.driveDay.driveDate)
      },
      slots: day.slots.map((slot) => ({
        startTime: this.toBackendTime(slot.startTime),
        endTime: this.toBackendTime(slot.endTime)
      }))
    }));

    const jobsPayload = this.buildJobsPayload();
    const panelistPayload = this.buildPanelistPayload();

    if (this.isEditMode && this.driveId) {
      const payload: any = {
        startDate: this.toBackendDate(this.startDate),
        endDate: this.toBackendDate(this.endDate),
        jobs: jobsPayload,
        slots: normalizedSlots,
        panelistRequirement: panelistPayload
      };

      console.log('UPDATE ONLINE PAYLOAD', payload);

      this.driveService.updateOnlineDrive(this.driveId, payload).subscribe({
        next: () => {
          this.submitting = false;
          this.router.navigate(['/drives', this.driveId]);
        },
        error: (err) => {
          console.error('UPDATE ONLINE ERROR', err);
          this.submitting = false;
          this.error =
            err?.error?.message ||
            err?.error?.error ||
            err?.error ||
            'Failed to update online drive';
          this.cdr.detectChanges();
        }
      });
      return;
    }

    const collegeName = this.colleges
      .filter((c) => this.onlineCollegeIds.includes(c.id))
      .map((c) => ({ collegeName: this.clean(c.name) }));

    const payload: CreateOnlineDrivePayload = {
      startDate: this.toBackendDate(this.startDate),
      endDate: this.toBackendDate(this.endDate),
      collegeName,
      jobs: jobsPayload,
      panelistRequirement: panelistPayload,
      slots: normalizedSlots
    };

    console.log('CREATE ONLINE PAYLOAD', payload);

    this.driveService.scheduleOnlineDrive(payload).subscribe({
      next: () => {
        this.submitting = false;
        this.router.navigate(['/drives']);
      },
      error: (err) => {
        console.error('CREATE ONLINE ERROR', err);
        this.submitting = false;
        this.error =
          err?.error?.message ||
          err?.error?.error ||
          err?.error ||
          'Failed to create online drive';
        this.cdr.detectChanges();
      }
    });
  }

  cancel(): void {
    if (this.isEditMode && this.driveId) {
      this.router.navigate(['/drives', this.driveId]);
      return;
    }

    this.router.navigate(['/drives']);
  }

  private syncCourseSearchTerms(): void {
    if (this.courseSearchTerms.length < this.jobs.length) {
      this.courseSearchTerms = [
        ...this.courseSearchTerms,
        ...Array.from({ length: this.jobs.length - this.courseSearchTerms.length }, () => '')
      ];
      return;
    }

    if (this.courseSearchTerms.length > this.jobs.length) {
      this.courseSearchTerms = this.courseSearchTerms.slice(0, this.jobs.length);
    }
  }
}
