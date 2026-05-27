import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormsModule,
  ReactiveFormsModule,
  FormBuilder,
  Validators,
  FormGroup
} from '@angular/forms';
import { of, switchMap, catchError, finalize } from 'rxjs';

import { College, PlacementOfficer } from '../../models/college.model';
import { CollegeService } from '../../services/college.service';
import { PlacementOfficerService } from '../../services/placement-officer.service';
import { BASIC_EMAIL_REGEX, BASIC_PHONE_REGEX, isValidBasicEmail, isValidBasicPhone } from '../../utils/contact-validation';

type Mode = 'view' | 'add' | 'edit' | null;

@Component({
  selector: 'app-college-management',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './college-management.html',
  styleUrls: ['./college-management.css']
})
export class CollegeManagementComponent implements OnInit {
  loading = false;
  errorMessage = '';
  currentPage = 1;
  readonly pageSize = 9;

  allColleges: College[] = [];
  colleges: College[] = [];
  selected: College | null = null;
  mode: Mode = null;

  qName = '';
  qLocation = '';
  qTier: number | null = null;

  form: FormGroup;

  constructor(
    private fb: FormBuilder,
    private collegeService: CollegeService,
    private officerService: PlacementOfficerService,
    private cdr: ChangeDetectorRef
  ) {
    this.form = this.buildForm();
  }

  ngOnInit(): void {
    this.loadColleges();
  }

  private buildForm(): FormGroup {
    return this.fb.group({
      id: [null as number | null],
      name: ['', [Validators.required, Validators.maxLength(100)]],
      location: ['', [Validators.required, Validators.maxLength(50)]],
      tier: [1, [Validators.required, Validators.min(1)]],
      officer: this.fb.group({
        id: [null as number | null],
        name: ['', [Validators.required]],
        email: ['', [Validators.required, Validators.pattern(BASIC_EMAIL_REGEX)]],
        phoneNumber: ['', [Validators.required, Validators.pattern(BASIC_PHONE_REGEX)]]
      })
    });
  }

  private setError(e: unknown, fallback: string): void {
    const anyE = e as any;
    this.errorMessage =
      anyE?.message ||
      anyE?.error?.message ||
      (typeof anyE?.error === 'string' ? anyE.error : null) ||
      fallback;
  }

  private parseTier(value: any): number | null {
    if (value === '' || value === null || value === undefined) return null;
    const n = Number(value);
    return Number.isNaN(n) ? null : n;
  }

  private applyFilters(): void {
    const name = this.qName.trim().toLowerCase();
    const location = this.qLocation.trim().toLowerCase();
    const tier = this.parseTier(this.qTier);

    this.colleges = this.allColleges.filter((c) => {
      const matchesName = !name || (c.name ?? '').toLowerCase().includes(name);
      const matchesLocation = !location || (c.location ?? '').toLowerCase().includes(location);
      const matchesTier = tier == null || Number(c.tier) === tier;

      return matchesName && matchesLocation && matchesTier;
    });

    this.currentPage = 1;
  }

  loadColleges(): void {
    this.loading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    this.collegeService
      .getAll(this.qName || undefined)
      .pipe(
        catchError((e: unknown) => {
          this.setError(e, 'Failed to load colleges');
          return of([] as College[]);
        }),
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe((list: College[]) => {
        this.allColleges = list || [];
        this.applyFilters();

        if (this.selected?.id) {
          const found = this.allColleges.find((c) => c.id === this.selected!.id);
          if (!found) {
            this.selected = null;
            if (this.mode === 'view') this.mode = null;
          }
        }

        this.cdr.detectChanges();
      });
  }

  onTierInput(value: any): void {
    if (value === '' || value === null || value === undefined) {
      this.qTier = null;
    } else {
      const n = Number(value);
      this.qTier = Number.isNaN(n) ? null : n;
    }
  }

  clearFilters(): void {
    this.qName = '';
    this.qLocation = '';
    this.qTier = null;
    this.loadColleges();
  }

  resetPanel(): void {
    this.mode = null;
    this.selected = null;
    this.form.reset({
      id: null,
      name: '',
      location: '',
      tier: 1,
      officer: {
        id: null,
        name: '',
        email: '',
        phoneNumber: ''
      }
    });
    this.cdr.detectChanges();
  }

  openView(id: number): void {
    this.mode = 'view';
    this.selected = null;
    this.loading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    this.collegeService
      .getById(id)
      .pipe(
        catchError((e: unknown) => {
          this.setError(e, 'Failed to load college');
          return of(null);
        }),
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe((college: College | null) => {
        if (college) {
          this.selected = college;
        }
      });
  }

  openAdd(): void {
    this.mode = 'add';
    this.selected = null;
    this.form.reset({
      id: null,
      name: '',
      location: '',
      tier: 1,
      officer: {
        id: null,
        name: '',
        email: '',
        phoneNumber: ''
      }
    });
    this.cdr.detectChanges();
  }

  normalizeOfficerEmail(): void {
    const control = this.officerForm.get('email');
    control?.setValue(String(control.value ?? '').trim());
  }

  normalizeOfficerPhone(): void {
    const control = this.officerForm.get('phoneNumber');
    const digits = String(control?.value ?? '').replace(/\D/g, '').slice(0, 10);
    control?.setValue(digits);
  }

  openEdit(c: College): void {
    if (!c?.id) return;

    this.mode = 'edit';
    this.selected = null;
    this.loading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    this.collegeService
      .getById(c.id)
      .pipe(
        catchError((e: unknown) => {
          this.setError(e, 'Failed to load college for edit');
          return of(null);
        }),
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe((full: College | null) => {
        if (!full) return;

        this.selected = full;

        this.form.reset({
          id: full.id ?? null,
          name: full.name ?? '',
          location: full.location ?? '',
          tier: full.tier ?? 1,
          officer: {
            id: full.placementOfficer?.id ?? null,
            name: full.placementOfficer?.name ?? '',
            email: full.placementOfficer?.email ?? '',
            phoneNumber: full.placementOfficer?.phoneNumber ?? ''
          }
        });

        this.cdr.detectChanges();
      });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    const v = this.form.getRawValue();

    const collegeBody = {
      name: String(v.name ?? '').trim(),
      location: String(v.location ?? '').trim(),
      tier: Number(v.tier)
    };

    const officerBody: PlacementOfficer = {
      id: v.officer?.id ?? undefined,
      name: String(v.officer?.name ?? '').trim(),
      email: String(v.officer?.email ?? '').trim(),
      phoneNumber: String(v.officer?.phoneNumber ?? '').trim()
    };

    if (!isValidBasicEmail(officerBody.email)) {
      this.loading = false;
      this.errorMessage = 'Enter a valid email address.';
      this.cdr.detectChanges();
      return;
    }

    if (!isValidBasicPhone(officerBody.phoneNumber)) {
      this.loading = false;
      this.errorMessage = 'Enter a valid 10-digit phone number.';
      this.cdr.detectChanges();
      return;
    }

    if (this.mode === 'add') {
      this.collegeService
        .create(collegeBody)
        .pipe(
          switchMap((created: College) => {
            if (!created?.id) {
              throw new Error('College created but id missing');
            }

            return this.officerService.create({
              ...officerBody,
              collegeId: created.id
            }).pipe(
              switchMap(() => this.collegeService.getById(created.id!))
            );
          }),
          catchError((e: unknown) => {
            this.setError(e, 'Failed to create college');
            return of(null);
          }),
          finalize(() => {
            this.loading = false;
            this.cdr.detectChanges();
          })
        )
        .subscribe((full: College | null) => {
          if (!full) return;
          this.selected = full;
          this.mode = 'view';
          this.loadColleges();
        });

      return;
    }

    if (this.mode === 'edit') {
      const id = v.id as number | null;

      if (!id) {
        this.loading = false;
        this.errorMessage = 'Invalid college id for edit';
        this.cdr.detectChanges();
        return;
      }

      this.collegeService
        .update(id, collegeBody)
        .pipe(
          switchMap(() => {
            const officerPayload: PlacementOfficer = {
              ...officerBody,
              collegeId: id
            };

            if (officerPayload.id) {
              return this.officerService.update(officerPayload.id, officerPayload);
            }

            return this.officerService.create(officerPayload);
          }),
          switchMap(() => this.collegeService.getById(id)),
          catchError((e: unknown) => {
            this.setError(e, 'Failed to update college');
            return of(null);
          }),
          finalize(() => {
            this.loading = false;
            this.cdr.detectChanges();
          })
        )
        .subscribe((full: College | null) => {
          if (!full) return;
          this.selected = full;
          this.mode = 'view';
          this.loadColleges();
        });
    }
  }

  remove(c: College): void {
    if (!c?.id) return;

    const ok = confirm(`Remove "${c.name}"?`);
    if (!ok) return;

    this.loading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    this.collegeService
      .remove(c.id)
      .pipe(
        catchError((e: unknown) => {
          this.setError(e, 'Failed to delete college');
          return of(null);
        }),
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe(() => {
        if (this.selected?.id === c.id) {
          this.resetPanel();
        }
        this.loadColleges();
      });
  }

  initials(name: string): string {
    return (name || '')
      .split(' ')
      .filter(Boolean)
      .slice(0, 2)
      .map((x) => x[0].toUpperCase())
      .join('');
  }

  tierClass(tier: number): string {
    if (tier === 1) return 'badge t1';
    if (tier === 2) return 'badge t2';
    return 'badge t3';
  }

  get paginatedColleges(): College[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.colleges.slice(start, start + this.pageSize);
  }

  get totalPages(): number {
    return Math.max(1, Math.ceil(this.colleges.length / this.pageSize));
  }

  get pageStart(): number {
    if (!this.colleges.length) return 0;
    return (this.currentPage - 1) * this.pageSize + 1;
  }

  get pageEnd(): number {
    return Math.min(this.currentPage * this.pageSize, this.colleges.length);
  }

  get pageNumbers(): number[] {
    const total = this.totalPages;
    const start = Math.max(1, Math.min(this.currentPage - 2, total - 4));
    const end = Math.min(total, start + 4);
    return Array.from({ length: end - start + 1 }, (_, i) => start + i);
  }

  goToPage(page: number): void {
    if (page < 1 || page > this.totalPages) return;
    this.currentPage = page;
  }

  prevPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
    }
  }

  get officerForm(): FormGroup {
    return this.form.get('officer') as FormGroup;
  }
}
