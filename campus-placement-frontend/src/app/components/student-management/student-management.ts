import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule, HttpErrorResponse } from '@angular/common/http';
import { Subscription, interval, forkJoin, of, Observable } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';

interface TierObj {
  id?: number;
  tierNumber?: number;
}

type TierShape = TierObj | number | null | undefined;
interface College {
  id: number;
  name: string;
  location: string;
  tier: TierShape;
  statusId?: number;
}

interface Course {
  id: number;
  courseName: string;
}

interface Stream {
  id: number;
  streamName: string;
}

interface Job {
  id: number;
  jobRole: string;
  employeeId: number;
  tier: number;
}

interface DriveStatusShape {
  id?: number;
  statusName?: string;
}

interface Drive {
  id: number;
  startDate?: string | null;
  endDate?: string | null;
  driveTypeId?: number | null;
  driveStatusId?: number | null;
  driveStatus?: DriveStatusShape | null;
}

interface CollegeDrive {
  id: number;
  driveId: number;
  collegeId: number;
}

interface DriveJob {
  id: number;
  driveId: number;
  jobId: number;
  package?: string | null;
  tenthCutOffPercentage?: number | null;
  twelfthCutOffPercentage?: number | null;
  backlogsEligibility?: number | null;
  cgpaCutoff?: number | null;
  branch: string;
  branchId: number | null;
  streamId: number | null;
  streamName: string;
}

interface EligibleJobOption {
  id: number;
  jobRole: string;
  employeeId: number;
  tier: number;
  driveId: number;
  driveJobId: number;
  branch: string;
  branchId: number | null;
  streamId: number | null;
  streamName: string;
  tenthCutOffPercentage: number | null;
  twelfthCutOffPercentage: number | null;
  backlogsEligibility: number | null;
  cgpaCutoff: number | null;
  ambiguousRole: boolean;
}

interface Student {
  id?: number;
  driveJobId?: number | null;
  jobName?: string | null;

  firstName: string;
  lastName: string | null;
  fullName: string | null;

  gender: string;
  cgpa: number;

  resumeLink: string;
  email: string;
  phoneNumber: string;

  rollNo: number | null;
  batch: string;
  dob: string;

  tenthPercent: number | null;
  tenthYearOfPassing: number | null;
  twelfthPercent: number | null;
  twelfthYearOfPassing: number | null;

  currentBacklogs: number | null;
  alternateEmail: string | null;
  alternatePhone: string | null;

  college: College | null;
  course: Course | null;
  stream: Stream | null;
}

@Component({
  selector: 'app-student-management',
  standalone: true,
  imports: [CommonModule, FormsModule, HttpClientModule],
  templateUrl: './student-management.html',
  styleUrls: ['./student-management.css'],
})
export class StudentManagementComponent implements OnInit, OnDestroy {
  private baseUrl = '/api';
  private studentsUrl = '/api/students';
  private registerUrl = '/api/studentr/register';

  // keep fallback endpoint choices here only
  private drivesUrls = ['/api/drives', '/api/drive'];
  private collegeDrivesUrls = ['/api/collegedrives'];
  private driveJobsUrls = ['/api/drivejob', '/api/drive-job', '/api/drivejobs'];

  students: Student[] = [];
  colleges: College[] = [];
  courses: Course[] = [];
  streams: Stream[] = [];
  jobs: Job[] = [];

  drives: Drive[] = [];
  collegeDrives: CollegeDrive[] = [];
  driveJobs: DriveJob[] = [];

  searchText = '';
  batchFilter = '';
  genderFilter = '';
  batches: string[] = [];

  drawerOpen = false;
  drawerMode: 'view' | 'add' | 'edit' = 'view';
  selectedStudent: Student = this.emptyStudent();

  loading = false;
  saving = false;
  errorMessage = '';

  selectedCollegeId: number | null = null;
  selectedCourseId: number | null = null;
  selectedStreamId: number | null = null;
  selectedJobId: number | null = null;
importStudents() {
  alert('Student details saved successfully');
}
  private refreshSub?: Subscription;

  constructor(
    private http: HttpClient,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadInitialData();
  }

  ngOnDestroy(): void {
    this.refreshSub?.unsubscribe();
  }

  loadInitialData(): void {
    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      students: this.http.get(this.studentsUrl, { responseType: 'text' }).pipe(catchError(() => of('[]'))),
      colleges: this.http.get<any>(`${this.baseUrl}/colleges`).pipe(catchError(() => of([]))),
      courses: this.http.get<any>(`${this.baseUrl}/courses`).pipe(catchError(() => of([]))),
      streams: this.http.get<any>(`${this.baseUrl}/streams`).pipe(catchError(() => of([]))),
      jobs: this.http.get<any>(`${this.baseUrl}/job`).pipe(catchError(() => of([]))),
      drives: this.getFirstSuccessful(this.drivesUrls).pipe(catchError(() => of([]))),
      collegeDrives: this.getFirstSuccessful(this.collegeDrivesUrls).pipe(catchError(() => of([]))),
      driveJobs: this.getFirstSuccessful(this.driveJobsUrls).pipe(catchError(() => of([]))),
    })
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: ({ students, colleges, courses, streams, jobs, drives, collegeDrives, driveJobs }) => {
          this.students = this.normalizeStudents(students);
          this.colleges = this.normalizeColleges(colleges).filter(c => Number(c.statusId ?? 1) === 1);
          this.courses = this.normalizeCourses(courses);
          this.streams = this.normalizeStreams(streams);
          this.jobs = this.normalizeJobs(jobs);

          this.drives = this.normalizeDrives(drives);
          this.collegeDrives = this.normalizeCollegeDrives(collegeDrives);
          this.driveJobs = this.normalizeDriveJobs(driveJobs);

          this.batches = Array.from(
            new Set(this.students.map(s => this.clean(s.batch)).filter(Boolean))
          ).sort();

          this.cdr.detectChanges();
        },
        error: (err) => {
          this.errorMessage = this.getErrorMessage(err, 'Failed to load data');
          this.cdr.detectChanges();
        }
      });
  }

  private getFirstSuccessful(urls: string[]): Observable<any> {
    if (!urls.length) {
      return of([]);
    }

    const [first, ...rest] = urls;
    return this.http.get<any>(first).pipe(
      catchError(() => {
        if (!rest.length) return of([]);
        return this.getFirstSuccessful(rest);
      })
    );
  }

  loadStudents(): void {
    this.loading = true;
    this.errorMessage = '';

    this.http.get(this.studentsUrl, { responseType: 'text' })
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (txt: string) => {
          this.students = this.normalizeStudents(txt);
          this.batches = Array.from(
            new Set(this.students.map(s => this.clean(s.batch)).filter(Boolean))
          ).sort();
        },
        error: (err) => {
          this.errorMessage = this.getErrorMessage(err, 'Failed to load students');
        }
      });
  }

  loadColleges(): void {
    this.http.get<any>(`${this.baseUrl}/colleges`).subscribe({
      next: (data) => {
        this.colleges = this.normalizeColleges(data).filter(c => Number(c.statusId ?? 1) === 1);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to load colleges', err)
    });
  }

  loadCourses(): void {
    this.http.get<any>(`${this.baseUrl}/courses`).subscribe({
      next: (data) => {
        this.courses = this.normalizeCourses(data);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to load courses', err)
    });
  }

  loadStreams(): void {
    this.http.get<any>(`${this.baseUrl}/streams`).subscribe({
      next: (data) => {
        this.streams = this.normalizeStreams(data);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to load streams', err)
    });
  }

  loadJobs(): void {
    this.http.get<any>(`${this.baseUrl}/job`).subscribe({
      next: (data) => {
        this.jobs = this.normalizeJobs(data);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to load jobs', err)
    });
  }

  loadDrives(): void {
    this.getFirstSuccessful(this.drivesUrls).subscribe({
      next: (data) => {
        this.drives = this.normalizeDrives(data);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to load drives', err)
    });
  }

  loadCollegeDrives(): void {
    this.getFirstSuccessful(this.collegeDrivesUrls).subscribe({
      next: (data) => {
        this.collegeDrives = this.normalizeCollegeDrives(data);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to load college-drive mapping', err)
    });
  }

  loadDriveJobs(): void {
    this.getFirstSuccessful(this.driveJobsUrls).subscribe({
      next: (data) => {
        this.driveJobs = this.normalizeDriveJobs(data);
        this.cdr.detectChanges();
      },
      error: (err) => console.error('Failed to load drive jobs', err)
    });
  }

  private refreshLookupsForDrawer(): void {
    this.loadColleges();
    this.loadCourses();
    this.loadStreams();
    this.loadJobs();
    this.loadDrives();
    this.loadCollegeDrives();
    this.loadDriveJobs();
  }

  private startAutoRefreshWhileDrawerOpen(): void {
    this.refreshSub?.unsubscribe();
    this.refreshSub = interval(6000).subscribe(() => {
      if (!this.drawerOpen || this.drawerMode !== 'view') return;
      this.loadColleges();
      this.loadJobs();
      this.loadDrives();
      this.loadCollegeDrives();
      this.loadDriveJobs();
    });
  }

  private normalizeArray(data: any): any[] {
    if (typeof data === 'string') {
      try {
        const parsed = JSON.parse(data);
        if (Array.isArray(parsed)) return parsed;
        if (Array.isArray(parsed?.content)) return parsed.content;
        if (Array.isArray(parsed?.data)) return parsed.data;
        return [];
      } catch {
        return [];
      }
    }

    if (Array.isArray(data)) return data;
    if (Array.isArray(data?.content)) return data.content;
    if (Array.isArray(data?.data)) return data.data;
    return [];
  }

  private normalizeStudents(data: any): Student[] {
    return this.normalizeArray(data).map((s: any) => ({
      id: s.id,
      driveJobId: s.driveJobId ?? null,
      jobName: s.jobName ?? null,

      firstName: s.firstName ?? '',
      lastName: s.lastName ?? '',
      fullName: s.fullName ?? '',

      gender: s.gender ?? '',
      cgpa: Number(s.cgpa ?? 0),

      resumeLink: s.resumeLink ?? '',
      email: s.email ?? '',
      phoneNumber: s.phoneNumber ?? '',

      rollNo: s.rollNo != null ? Number(s.rollNo) : null,
      batch: s.batch ?? '',
      dob: this.toInputDate(s.dob ?? ''),

      tenthPercent: s.tenthPercent != null ? Number(s.tenthPercent) : null,
      tenthYearOfPassing: s.tenthYearOfPassing != null ? Number(s.tenthYearOfPassing) : null,
      twelfthPercent: s.twelfthPercent != null ? Number(s.twelfthPercent) : null,
      twelfthYearOfPassing: s.twelfthYearOfPassing != null ? Number(s.twelfthYearOfPassing) : null,

      currentBacklogs: s.currentBacklogs != null ? Number(s.currentBacklogs) : 0,
      alternateEmail: s.alternateEmail ?? null,
      alternatePhone: s.alternatePhone ?? null,

      college: s.college
        ? {
            id: Number(s.college.id),
            name: String(s.college.name ?? ''),
            location: String(s.college.location ?? ''),
            tier: s.college.tier ?? null,
            statusId: Number(s.college.statusId ?? s.college.statusid ?? 1)
          }
        : null,

      course: s.course
        ? {
            id: Number(s.course.id),
            courseName: String(s.course.courseName ?? '')
          }
        : null,

      stream: s.stream
        ? {
            id: Number(s.stream.id),
            streamName: String(s.stream.streamName ?? '')
          }
        : null,
    }));
  }

  private normalizeColleges(data: any): College[] {
    return this.normalizeArray(data).map((c: any) => ({
      id: Number(c.id),
      name: String(c.name ?? '').trim(),
      location: String(c.location ?? '').trim(),
      tier: c.tier,
      statusId: Number(c.statusId ?? c.statusid ?? 1)
    }));
  }

  private normalizeCourses(data: any): Course[] {
    return this.normalizeArray(data).map((c: any) => ({
      id: Number(c.id),
      courseName: String(c.courseName ?? '').trim()
    }));
  }

  private normalizeStreams(data: any): Stream[] {
    return this.normalizeArray(data).map((s: any) => ({
      id: Number(s.id),
      streamName: String(s.streamName ?? '').trim()
    }));
  }

  private normalizeJobs(data: any): Job[] {
    return this.normalizeArray(data).map((j: any) => ({
      id: Number(j.id),
      jobRole: String(j.jobRole ?? '').trim(),
      employeeId: Number(j.employeeId ?? j.employee?.id ?? 0),
      tier: Number(this.extractTierId(j.tier))
    }));
  }

  private normalizeDrives(data: any): Drive[] {
    return this.normalizeArray(data).map((d: any) => ({
      id: Number(d.id),
      startDate: d.startDate ?? null,
      endDate: d.endDate ?? null,
      driveTypeId: d.driveTypeId != null ? Number(d.driveTypeId) : null,
      driveStatusId: d.driveStatusId != null
        ? Number(d.driveStatusId)
        : (d.driveStatus?.id != null ? Number(d.driveStatus.id) : null),
      driveStatus: d.driveStatus
        ? {
            id: d.driveStatus.id != null ? Number(d.driveStatus.id) : undefined,
            statusName: String(d.driveStatus.statusName ?? '').trim()
          }
        : null
    }));
  }

  private normalizeCollegeDrives(data: any): CollegeDrive[] {
    return this.normalizeArray(data).map((cd: any) => ({
      id: Number(cd.id),
      driveId: Number(cd.driveId ?? cd.drive?.id ?? 0),
      collegeId: Number(cd.collegeId ?? cd.college?.id ?? 0)
    })).filter(cd => cd.driveId > 0 && cd.collegeId > 0);
  }

  private normalizeDriveJobs(data: any): DriveJob[] {
    return this.normalizeArray(data).map((dj: any) => ({
      id: Number(dj.id),
      driveId: Number(dj.driveId ?? dj.drive?.id ?? 0),
      jobId: Number(dj.jobId ?? dj.job?.id ?? 0),
      package: dj.package ?? null,
      tenthCutOffPercentage: dj.tenthCutOffPercentage != null ? Number(dj.tenthCutOffPercentage) : null,
      twelfthCutOffPercentage: dj.twelfthCutOffPercentage != null ? Number(dj.twelfthCutOffPercentage) : null,
      backlogsEligibility: dj.backlogsEligibility != null ? Number(dj.backlogsEligibility) : null,
      cgpaCutoff: dj.cgpaCutoff != null ? Number(dj.cgpaCutoff) : null,
      branch: String(
        dj.branch?.courseName ??
        dj.branch?.name ??
        dj.branch?.branchName ??
        dj.courseName ??
        dj.course?.courseName ??
        dj.branchName ??
        ''
      ).trim(),
      branchId: dj.branchId != null
        ? Number(dj.branchId)
        : (dj.courseId != null
          ? Number(dj.courseId)
          : (dj.course?.id != null
            ? Number(dj.course.id)
            : (dj.branch?.id != null ? Number(dj.branch.id) : null))),
      streamId: dj.streamId != null
        ? Number(dj.streamId)
        : (dj.stream?.id != null ? Number(dj.stream.id) : null),
      streamName: String(dj.streamName ?? dj.stream?.streamName ?? '').trim()
    })).filter(dj => dj.driveId > 0 && dj.jobId > 0);
  }

  private clean(value: any): string {
    return String(value ?? '').trim();
  }

  private toInputDate(value: string): string {
    if (!value) return '';
    if (/^\d{4}-\d{2}-\d{2}$/.test(value)) return value;

    const d = new Date(value);
    if (!isNaN(d.getTime())) {
      const year = d.getFullYear();
      const month = `${d.getMonth() + 1}`.padStart(2, '0');
      const day = `${d.getDate()}`.padStart(2, '0');
      return `${year}-${month}-${day}`;
    }

    return value;
  }

  private getErrorMessage(err: any, fallback: string): string {
    if (err instanceof HttpErrorResponse) {
      if (typeof err.error === 'string') {
        try {
          const parsed = JSON.parse(err.error);
          return parsed.message || parsed.error || fallback;
        } catch {
          if ((err.error || '').includes('Query did not return a unique result')) {
            return 'Backend found duplicate job names. Please choose another job.';
          }
          return err.error || fallback;
        }
      }
      return err.error?.message || err.message || fallback;
    }

    return err?.message || err?.error?.message || err?.error || fallback;
  }

  extractTierId(value: any): number {
    if (value == null) return 0;
    if (typeof value === 'number') return Number(value);
    if (typeof value === 'object') return Number(value.id ?? value.tierNumber ?? 0);
    return Number(value) || 0;
  }

  tierLabel(value: any): string {
    const tier = this.extractTierId(value);
    return tier ? String(tier) : '—';
  }

  displayGender(code: string): string {
    const map: Record<string, string> = {
      M: 'Male',
      F: 'Female',
      O: 'Other'
    };
    return map[code] || code;
  }

  initials(name: string): string {
    if (!name) return 'N';
    return name
      .split(' ')
      .filter(Boolean)
      .map(w => w[0].toUpperCase())
      .slice(0, 2)
      .join('');
  }

  getJobLabel(student: Student): string {
    if (student.jobName && this.clean(student.jobName)) {
      return student.jobName;
    }

    if (student.driveJobId) {
      const matchedDriveJob = this.driveJobs.find(dj => Number(dj.id) === Number(student.driveJobId));
      if (matchedDriveJob) {
        const matchedJob = this.jobs.find(j => Number(j.id) === Number(matchedDriveJob.jobId));
        if (matchedJob) return `${matchedJob.jobRole} (Tier ${matchedJob.tier})`;
      }

      const found = this.jobs.find(j => Number(j.id) === Number(student.driveJobId));
      return found ? `${found.jobRole} (Tier ${found.tier})` : `Job #${student.driveJobId}`;
    }

    return '—';
  }

  private getSelectedCollege(): College | null {
    return this.colleges.find(c => c.id === Number(this.selectedCollegeId)) || null;
  }

  private getSelectedCourse(): Course | null {
    return this.courses.find(c => c.id === Number(this.selectedCourseId)) || null;
  }

  private getSelectedStream(): Stream | null {
    return this.streams.find(s => s.id === Number(this.selectedStreamId)) || null;
  }

  private getSelectedJob(): Job | null {
    return this.jobs.find(j => j.id === Number(this.selectedJobId)) || null;
  }

  private isScheduledDrive(drive: Drive | undefined): boolean {
    if (!drive) return false;

    const byName = this.clean(drive.driveStatus?.statusName).toUpperCase();
    if (byName) {
      return byName === 'SCHEDULED';
    }

    // fallback from your DB where scheduled looked like driveStatusId = 1
    return Number(drive.driveStatusId ?? 0) === 1;
  }

  private getDuplicateJobRoleSet(): Set<string> {
    const countMap = new Map<string, number>();

    for (const job of this.jobs) {
      const role = this.clean(job.jobRole).toLowerCase();
      if (!role) continue;
      countMap.set(role, (countMap.get(role) ?? 0) + 1);
    }

    return new Set(
      Array.from(countMap.entries())
        .filter(([, count]) => count > 1)
        .map(([role]) => role)
    );
  }

  get filteredJobsForCollege(): EligibleJobOption[] {
    const college = this.getSelectedCollege();
    const course = this.getSelectedCourse();
    const stream = this.getSelectedStream();

    if (!college || !course || !stream) {
      return [];
    }

    const selectedCollegeId = Number(college.id);
    const selectedCourseId = Number(course.id);
    const selectedStreamId = Number(stream.id);
    const branch = this.clean(course.courseName).toLowerCase();
    const streamName = this.clean(stream.streamName).toLowerCase();
    const duplicateRoles = this.getDuplicateJobRoleSet();

    const scheduledDriveIds = this.collegeDrives
      .filter(cd => Number(cd.collegeId) === selectedCollegeId)
      .map(cd => Number(cd.driveId))
      .filter(driveId => this.isScheduledDrive(this.drives.find(d => Number(d.id) === driveId)));

    if (!scheduledDriveIds.length) {
      return [];
    }

    const eligibleDriveJobs = this.driveJobs.filter((dj) => {
      const courseMatches =
        Number(dj.branchId ?? 0) === selectedCourseId ||
        this.clean(dj.branch).toLowerCase() === branch;

      const streamMatches =
        Number(dj.streamId ?? 0) === selectedStreamId ||
        this.clean(dj.streamName).toLowerCase() === streamName;

      return (
        scheduledDriveIds.includes(Number(dj.driveId)) &&
        courseMatches &&
        streamMatches
      );
    });

    const result: EligibleJobOption[] = [];

    for (const dj of eligibleDriveJobs) {
      const job = this.jobs.find(j => Number(j.id) === Number(dj.jobId));
      if (!job) continue;

      const roleKey = this.clean(job.jobRole).toLowerCase();

      result.push({
        id: job.id,
        jobRole: job.jobRole,
        employeeId: job.employeeId,
        tier: job.tier,
        driveId: dj.driveId,
        driveJobId: dj.id,
        branch: dj.branch,
        branchId: dj.branchId,
        streamId: dj.streamId,
        streamName: dj.streamName,
        tenthCutOffPercentage: dj.tenthCutOffPercentage ?? null,
        twelfthCutOffPercentage: dj.twelfthCutOffPercentage ?? null,
        backlogsEligibility: dj.backlogsEligibility ?? null,
        cgpaCutoff: dj.cgpaCutoff ?? null,
        ambiguousRole: duplicateRoles.has(roleKey)
      });
    }

    const uniqueByJobId = new Map<number, EligibleJobOption>();
    for (const item of result) {
      uniqueByJobId.set(item.driveJobId, item);
    }

    return Array.from(uniqueByJobId.values()).sort((a, b) =>
      a.jobRole.localeCompare(b.jobRole)
    );
  }

  get eligibleNonAmbiguousJobs(): EligibleJobOption[] {
    return this.filteredJobsForCollege.filter(j =>
      !j.ambiguousRole && this.meetsDriveJobEligibility(j)
    );
  }

  get ambiguousEligibleJobs(): EligibleJobOption[] {
    return this.filteredJobsForCollege.filter(j => j.ambiguousRole);
  }

  get ineligibleMatchingJobs(): EligibleJobOption[] {
    return this.filteredJobsForCollege.filter(j =>
      !j.ambiguousRole && !this.meetsDriveJobEligibility(j)
    );
  }

  private meetsDriveJobEligibility(job: EligibleJobOption): boolean {
    const cgpa = Number(this.selectedStudent.cgpa ?? 0);
    const tenth = Number(this.selectedStudent.tenthPercent ?? 0);
    const twelfth = Number(this.selectedStudent.twelfthPercent ?? 0);
    const backlogs = Number(this.selectedStudent.currentBacklogs ?? 0);

    const cgpaCutoff = Number(job.cgpaCutoff ?? 0);
    const tenthCutoff = Number(job.tenthCutOffPercentage ?? 0);
    const twelfthCutoff = Number(job.twelfthCutOffPercentage ?? 0);
    const allowedBacklogs = Number(job.backlogsEligibility ?? Number.MAX_SAFE_INTEGER);

    return (
      cgpa >= cgpaCutoff &&
      tenth >= tenthCutoff &&
      twelfth >= twelfthCutoff &&
      backlogs <= allowedBacklogs
    );
  }

  get eligibilityMessage(): string {
    const college = this.getSelectedCollege();
    const course = this.getSelectedCourse();
    const stream = this.getSelectedStream();

    if (!college || !course || !stream) {
      return 'Select college, course and stream to see jobs.';
    }

    if (!this.filteredJobsForCollege.length) {
      return 'No scheduled drive job found. College must have a SCHEDULED drive with matching job, course and stream.';
    }

    if (!this.eligibleNonAmbiguousJobs.length && this.ineligibleMatchingJobs.length) {
      return 'Eligibility is not matched for the available job.';
    }

    if (!this.eligibleNonAmbiguousJobs.length && this.ambiguousEligibleJobs.length) {
      const roleList = this.ambiguousEligibleJobs.map(j => j.jobRole).join(', ');
      return `Eligible job role exists, but backend cannot accept it because the job name is duplicated: ${roleList}.`;
    }

    if (this.ambiguousEligibleJobs.length) {
      const roleList = this.ambiguousEligibleJobs.map(j => j.jobRole).join(', ');
      return `Some matching jobs were hidden because backend would fail on duplicate job names: ${roleList}.`;
    }

    return '';
  }

  onCollegeChange(): void {
    this.validateSelectedJobAgainstEligibility();
  }

  onCourseChange(): void {
    this.validateSelectedJobAgainstEligibility();
  }

  onStreamChange(): void {
    this.validateSelectedJobAgainstEligibility();
  }

  onEligibilityChange(): void {
    this.validateSelectedJobAgainstEligibility();
  }

  private validateSelectedJobAgainstEligibility(): void {
    if (!this.selectedCollegeId || !this.selectedCourseId || !this.selectedStreamId) {
      this.selectedJobId = null;
      return;
    }

    const allowedJobIds = this.eligibleNonAmbiguousJobs.map(j => Number(j.id));
    if (!allowedJobIds.includes(Number(this.selectedJobId))) {
      this.selectedJobId = null;
    }
  }

  get filteredStudents(): Student[] {
    const term = this.clean(this.searchText).toLowerCase();

    return this.students.filter((s) => {
      const displayName = s.fullName || `${s.firstName || ''} ${s.lastName || ''}`.trim();

      const matchesSearch =
        !term ||
        this.clean(displayName).toLowerCase().includes(term) ||
        this.clean(s.firstName).toLowerCase().includes(term) ||
        this.clean(s.lastName).toLowerCase().includes(term) ||
        this.clean(s.email).toLowerCase().includes(term) ||
        this.clean(s.rollNo).toLowerCase().includes(term);

      const matchesBatch = !this.batchFilter || s.batch === this.batchFilter;
      const matchesGender = !this.genderFilter || s.gender === this.genderFilter;

      return matchesSearch && matchesBatch && matchesGender;
    });
  }

  openAdd(): void {
    this.errorMessage = '';
    this.selectedStudent = this.emptyStudent();
    this.selectedCollegeId = null;
    this.selectedCourseId = null;
    this.selectedStreamId = null;
    this.selectedJobId = null;

    this.drawerMode = 'add';
    this.drawerOpen = true;

    this.refreshLookupsForDrawer();
  }

  openEdit(student: Student): void {
    this.loading = true;
    this.errorMessage = '';
    this.refreshLookupsForDrawer();

    this.http.get(`${this.studentsUrl}/${student.id}`, { responseType: 'text' })
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (txt: string) => {
          const parsed = JSON.parse(txt);
          const full = this.normalizeStudents([parsed])[0];

          this.selectedStudent = {
            ...this.emptyStudent(),
            ...full
          };

          this.selectedCollegeId = full.college?.id ?? null;
          this.selectedCourseId = full.course?.id ?? null;
          this.selectedStreamId = full.stream?.id ?? null;

          const matchedJob = this.jobs.find(
            j => j.jobRole?.toLowerCase() === this.clean(full.jobName).toLowerCase()
          );
          this.selectedJobId = matchedJob?.id ?? null;

          this.drawerMode = 'edit';
          this.drawerOpen = true;
        },
        error: (err) => {
          this.errorMessage = this.getErrorMessage(err, 'Failed to load student details');
        }
      });
  }

  viewStudent(id: number): void {
    this.loading = true;
    this.errorMessage = '';

    this.http.get(`${this.studentsUrl}/${id}`, { responseType: 'text' })
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (txt: string) => {
          const parsed = JSON.parse(txt);
          const full = this.normalizeStudents([parsed])[0];
          this.selectedStudent = full;

          this.selectedCollegeId = full.college?.id ?? null;
          this.selectedCourseId = full.course?.id ?? null;
          this.selectedStreamId = full.stream?.id ?? null;

          const matchedJob = this.jobs.find(
            j => j.jobRole?.toLowerCase() === this.clean(full.jobName).toLowerCase()
          );
          this.selectedJobId = matchedJob?.id ?? null;

          this.drawerMode = 'view';
          this.drawerOpen = true;
        },
        error: (err) => {
          this.errorMessage = this.getErrorMessage(err, 'Failed to load student details');
        }
      });
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.refreshSub?.unsubscribe();
  }

  save(): void {
    this.errorMessage = '';

    const college = this.getSelectedCollege();
    const course = this.getSelectedCourse();
    const stream = this.getSelectedStream();

    if (!this.clean(this.selectedStudent.firstName)) {
      this.errorMessage = 'First name is required';
      return;
    }

    if (!this.clean(this.selectedStudent.gender)) {
      this.errorMessage = 'Gender is required';
      return;
    }

    if (!this.clean(this.selectedStudent.email)) {
      this.errorMessage = 'Email is required';
      return;
    }

    if (!this.clean(this.selectedStudent.phoneNumber)) {
      this.errorMessage = 'Phone number is required';
      return;
    }

    if (this.selectedStudent.rollNo == null || this.selectedStudent.rollNo === 0) {
      this.errorMessage = 'Roll number is required';
      return;
    }

    if (!this.clean(this.selectedStudent.batch)) {
      this.errorMessage = 'Batch is required';
      return;
    }

    if (!this.clean(this.selectedStudent.dob)) {
      this.errorMessage = 'Date of birth is required';
      return;
    }

    if (!college || !course || !stream) {
      this.errorMessage = 'College, course and stream are required';
      return;
    }

    if (this.selectedStudent.cgpa == null) {
      this.errorMessage = 'CGPA is required';
      return;
    }

    if (this.selectedStudent.tenthPercent == null || this.selectedStudent.tenthYearOfPassing == null) {
      this.errorMessage = '10th details are required';
      return;
    }

    if (this.selectedStudent.twelfthPercent == null || this.selectedStudent.twelfthYearOfPassing == null) {
      this.errorMessage = '12th details are required';
      return;
    }

    if (!this.clean(this.selectedStudent.resumeLink)) {
      this.errorMessage = 'Resume link is required';
      return;
    }

    if (this.drawerMode === 'add') {
      const eligibleJobs = this.eligibleNonAmbiguousJobs;
      const selectedEligibleJob = eligibleJobs.find(j => Number(j.id) === Number(this.selectedJobId));

      if (!selectedEligibleJob) {
        if (this.ambiguousEligibleJobs.length > 0) {
          this.errorMessage =
            'Cannot save because backend searches by job name and this eligible job name is duplicated in the database.';
          return;
        }

        this.errorMessage =
          'Select a valid job for the selected college and course. Only scheduled-drive matching jobs are allowed.';
        return;
      }

      if (
        selectedEligibleJob.cgpaCutoff != null &&
        Number(this.selectedStudent.cgpa) < Number(selectedEligibleJob.cgpaCutoff)
      ) {
        this.errorMessage = `CGPA must be at least ${selectedEligibleJob.cgpaCutoff} for the selected job.`;
        return;
      }

      const addPayload = {
        collegeName: this.clean(college.name),
        firstName: this.clean(this.selectedStudent.firstName),
        lastName: this.clean(this.selectedStudent.lastName) || null,
        gender: this.clean(this.selectedStudent.gender),
        cgpa: Number(this.selectedStudent.cgpa),
        resumeLink: this.clean(this.selectedStudent.resumeLink),
        email: this.clean(this.selectedStudent.email),
        phoneNumber: this.clean(this.selectedStudent.phoneNumber),
        rollNo: Number(this.selectedStudent.rollNo),
        courseName: this.clean(course.courseName),
        batch: this.clean(this.selectedStudent.batch),
        streamName: this.clean(stream.streamName),
        dob: this.clean(this.selectedStudent.dob),
        tenthPercent: Number(this.selectedStudent.tenthPercent),
        tenthYearOfPassing: Number(this.selectedStudent.tenthYearOfPassing),
        twelfthPercent: Number(this.selectedStudent.twelfthPercent),
        twelfthYearOfPassing: Number(this.selectedStudent.twelfthYearOfPassing),
        currentBacklogs: Number(this.selectedStudent.currentBacklogs ?? 0),
        alternateEmail: this.clean(this.selectedStudent.alternateEmail) || null,
        alternatePhone: this.clean(this.selectedStudent.alternatePhone) || null,
        jobName: this.clean(selectedEligibleJob.jobRole)
      };

      console.log('POST /studentr/register payload:', addPayload);

      this.saving = true;

      this.http.post(this.registerUrl, addPayload, { responseType: 'text' })
        .pipe(
          finalize(() => {
            this.saving = false;
            this.cdr.detectChanges();
          })
        )
        .subscribe({
          next: () => {
            this.drawerOpen = false;
            this.refreshSub?.unsubscribe();
            this.searchText = '';
            this.batchFilter = '';
            this.genderFilter = '';
            this.loadInitialData();
          },
          error: (err) => {
            this.errorMessage = this.getErrorMessage(err, 'Failed to add student');
          }
        });

      return;
    }

    if (this.drawerMode === 'edit') {
      const job = this.getSelectedJob();

      if (!job) {
        this.errorMessage = 'Job is required';
        return;
      }

      const duplicateRoles = this.getDuplicateJobRoleSet();
      const roleKey = this.clean(job.jobRole).toLowerCase();
      if (duplicateRoles.has(roleKey)) {
        this.errorMessage =
          'This job name is duplicated in backend. Edit save is blocked to avoid backend 500 error.';
        return;
      }

      const collegeTier = this.extractTierId(college.tier);
      if (Number(job.tier) !== Number(collegeTier)) {
        this.errorMessage = 'Selected job does not match selected college tier';
        return;
      }

      const updatePayload = {
        firstName: this.clean(this.selectedStudent.firstName),
        lastName: this.clean(this.selectedStudent.lastName) || null,
        fullName: `${this.clean(this.selectedStudent.firstName)} ${this.clean(this.selectedStudent.lastName)}`.trim(),
        jobName: this.clean(job.jobRole),
        email: this.clean(this.selectedStudent.email),
        phoneNumber: this.clean(this.selectedStudent.phoneNumber),
        gender: this.clean(this.selectedStudent.gender),
        dob: this.clean(this.selectedStudent.dob),
        rollNo: Number(this.selectedStudent.rollNo),
        batch: this.clean(this.selectedStudent.batch),
        cgpa: Number(this.selectedStudent.cgpa),
        tenthPercent: Number(this.selectedStudent.tenthPercent),
        tenthYearOfPassing: Number(this.selectedStudent.tenthYearOfPassing),
        twelfthPercent: Number(this.selectedStudent.twelfthPercent),
        twelfthYearOfPassing: Number(this.selectedStudent.twelfthYearOfPassing),
        resumeLink: this.clean(this.selectedStudent.resumeLink),
        currentBacklogs: Number(this.selectedStudent.currentBacklogs ?? 0),
        alternateEmail: this.clean(this.selectedStudent.alternateEmail) || null,
        alternatePhone: this.clean(this.selectedStudent.alternatePhone) || null,
        college: {
          id: Number(college.id),
          name: this.clean(college.name),
          location: this.clean(college.location),
          tier: this.extractTierId(college.tier)
        },
        course: {
          id: Number(course.id),
          courseName: this.clean(course.courseName)
        },
        stream: {
          id: Number(stream.id),
          streamName: this.clean(stream.streamName)
        }
      };

      console.log(`PUT /students/${this.selectedStudent.id} payload:`, updatePayload);

      this.saving = true;

      this.http.put(`${this.studentsUrl}/${this.selectedStudent.id}`, updatePayload, { responseType: 'text' })
        .pipe(
          finalize(() => {
            this.saving = false;
            this.cdr.detectChanges();
          })
        )
        .subscribe({
          next: () => {
            this.drawerOpen = false;
            this.refreshSub?.unsubscribe();
            this.loadStudents();
          },
          error: (err) => {
            this.errorMessage = this.getErrorMessage(err, 'Failed to update student');
          }
        });
    }
  }

  remove(student: Student): void {
    if (!confirm(`Remove ${student.fullName || student.firstName}?`)) return;

    this.loading = true;
    this.errorMessage = '';

    this.http.delete(`${this.studentsUrl}/${student.id}`, { responseType: 'text' })
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: () => this.loadStudents(),
        error: (err) => {
          this.errorMessage = this.getErrorMessage(err, 'Failed to delete student');
        }
      });
  }

  private emptyStudent(): Student {
    return {
      id: undefined,
      driveJobId: null,
      jobName: null,

      firstName: '',
      lastName: '',
      fullName: '',

      gender: '',
      cgpa: 0,

      resumeLink: '',
      email: '',
      phoneNumber: '',

      rollNo: null,
      batch: '',
      dob: '',

      tenthPercent: null,
      tenthYearOfPassing: null,
      twelfthPercent: null,
      twelfthYearOfPassing: null,

      currentBacklogs: 0,
      alternateEmail: null,
      alternatePhone: null,

      college: null,
      course: null,
      stream: null,
    };
  }
}
