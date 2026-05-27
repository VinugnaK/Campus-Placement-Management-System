import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Subject, EMPTY } from 'rxjs';
import { catchError, finalize, map, switchMap, takeUntil, tap } from 'rxjs/operators';

import { StudentService } from '../../services/student.service';
import { BASIC_EMAIL_REGEX, BASIC_PHONE_REGEX, isValidBasicEmail, isValidBasicPhone } from '../../../../utils/contact-validation';

@Component({
  selector: 'app-student-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './student-form.html',
  styleUrls: ['./student-form.css']
})
export class StudentForm implements OnInit, OnDestroy {
  mode: 'add' | 'edit' = 'add';
  studentId: number | null = null;

  loading = false;
  errorMessage = '';

  form!: ReturnType<FormBuilder['group']>;
  private destroy$ = new Subject<void>();

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private studentService: StudentService
  ) {
    this.form = this.fb.group({
      firstName: ['', Validators.required],
      lastName: [''],
      gender: ['', Validators.required],
      rollNo: [null, Validators.required],

      email: ['', [Validators.required, Validators.pattern(BASIC_EMAIL_REGEX)]],
      phoneNumber: ['', [Validators.required, Validators.pattern(BASIC_PHONE_REGEX)]],

      collegeId: [null, Validators.required],
      courseId: [null, Validators.required],
      streamId: [null, Validators.required],

      batch: ['', Validators.required],
      dob: ['', Validators.required],

      cgpa: [null, Validators.required],
      resumeLink: ['', Validators.required],

      tenthPercent: [null, Validators.required],
      tenthYearOfPassing: [null, Validators.required],
      twelfthPercent: [null, Validators.required],
      twelfthYearOfPassing: [null, Validators.required],

      currentBacklogs: [0],
      alternateEmail: ['', Validators.pattern(BASIC_EMAIL_REGEX)],
      alternatePhone: ['', Validators.pattern(BASIC_PHONE_REGEX)],

      driveJobId: [null]
    });
  }

  ngOnInit(): void {
    this.route.paramMap
      .pipe(
        takeUntil(this.destroy$),
        map(p => p.get('id')),
        tap(() => {
          this.loading = true;
          this.errorMessage = '';
        }),
        switchMap((id) => {
          if (!id) {
            this.mode = 'add';
            this.studentId = null;
            this.loading = false;
            return EMPTY;
          }

          const numericId = Number(id);
          if (!Number.isFinite(numericId)) {
            this.mode = 'add';
            this.studentId = null;
            this.errorMessage = 'Invalid student id';
            this.loading = false;
            return EMPTY;
          }

          this.mode = 'edit';
          this.studentId = numericId;

          return this.studentService.getStudentById(numericId).pipe(
            tap((s: any) => {
              this.form.patchValue({
                firstName: s.firstName ?? '',
                lastName: s.lastName ?? '',
                gender: s.gender ?? '',
                rollNo: s.rollNo ?? null,

                email: s.email ?? '',
                phoneNumber: s.phoneNumber ?? '',

                collegeId: s.college?.id ?? null,
                courseId: s.course?.id ?? null,
                streamId: s.stream?.id ?? null,

                batch: s.batch ?? '',
                dob: s.dob ?? '',

                cgpa: s.cgpa ?? null,
                resumeLink: s.resumeLink ?? '',

                tenthPercent: s.tenthPercent ?? null,
                tenthYearOfPassing: s.tenthYearOfPassing ?? null,
                twelfthPercent: s.twelfthPercent ?? null,
                twelfthYearOfPassing: s.twelfthYearOfPassing ?? null,

                currentBacklogs: s.currentBacklogs ?? 0,
                alternateEmail: s.alternateEmail ?? '',
                alternatePhone: s.alternatePhone ?? '',

                driveJobId: s.driveJobId ?? null
              });
            }),
            catchError((err) => {
              this.errorMessage = err?.message || 'Failed to load student';
              return EMPTY;
            }),
            finalize(() => (this.loading = false))
          );
        }),
        finalize(() => (this.loading = false))
      )
      .subscribe();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  cancel() {
    this.router.navigate(['/students']);
  }

  submit() {
    this.errorMessage = '';

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const v = this.form.getRawValue();

    if (!isValidBasicEmail(v.email)) {
      this.errorMessage = 'Enter a valid email address.';
      return;
    }

    if (!isValidBasicPhone(v.phoneNumber)) {
      this.errorMessage = 'Enter a valid 10-digit phone number.';
      return;
    }

    if (v.alternateEmail && !isValidBasicEmail(v.alternateEmail)) {
      this.errorMessage = 'Enter a valid alternate email address.';
      return;
    }

    if (v.alternatePhone && !isValidBasicPhone(v.alternatePhone)) {
      this.errorMessage = 'Enter a valid 10-digit alternate phone number.';
      return;
    }

    const payload: any = {
      id: this.studentId ?? undefined,
      firstName: v.firstName,
      lastName: v.lastName,
      fullName: `${v.firstName} ${v.lastName || ''}`.trim(),
      gender: v.gender,
      rollNo: Number(v.rollNo),

      email: v.email,
      phoneNumber: v.phoneNumber,

      batch: v.batch,
      dob: v.dob,

      cgpa: Number(v.cgpa),
      resumeLink: v.resumeLink,

      tenthPercent: Number(v.tenthPercent),
      tenthYearOfPassing: Number(v.tenthYearOfPassing),
      twelfthPercent: Number(v.twelfthPercent),
      twelfthYearOfPassing: Number(v.twelfthYearOfPassing),

      currentBacklogs: Number(v.currentBacklogs ?? 0),
      alternateEmail: v.alternateEmail,
      alternatePhone: v.alternatePhone,

      driveJobId: v.driveJobId ? Number(v.driveJobId) : null,

      college: { id: Number(v.collegeId) },
      course: { id: Number(v.courseId) },
      stream: { id: Number(v.streamId) }
    };

    this.loading = true;

    const req$ =
      this.mode === 'add'
        ? this.studentService.createStudent(payload)
        : this.studentService.updateStudent(this.studentId!, payload);

    req$.pipe(finalize(() => (this.loading = false))).subscribe({
      next: () => this.router.navigate(['/students']),
      error: (err) => (this.errorMessage = err?.message || 'Save failed')
    });
  }
}
