import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { Subscription, finalize } from 'rxjs';

import { StudentService } from '../../services/student.service';
import { StudentDto } from '../../models/student.model';

@Component({
  selector: 'app-student-view',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './student-view.html',
  styleUrls: ['./student-view.css']
})
export class StudentView implements OnInit, OnDestroy {
  student: StudentDto | null = null;
  loading = false;
  errorMessage = '';

  private routeSub?: Subscription;
  private apiSub?: Subscription;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private studentService: StudentService
  ) {}

  ngOnInit(): void {
    // Works for first load + refresh + navigating to another id
    this.routeSub = this.route.paramMap.subscribe((params) => {
      const idParam = params.get('id');

      // reset state
      this.loading = true;
      this.errorMessage = '';
      this.student = null;

      // cancel any previous request
      this.apiSub?.unsubscribe();

      if (!idParam) {
        this.errorMessage = 'Invalid student id';
        this.loading = false; // ✅ IMPORTANT
        return;
      }

      const id = Number(idParam);
      if (!Number.isFinite(id)) {
        this.errorMessage = 'Invalid student id';
        this.loading = false; // ✅ IMPORTANT
        return;
      }

      this.apiSub = this.studentService
        .getStudentById(id)
        .pipe(finalize(() => (this.loading = false))) // ✅ ALWAYS stops loading
        .subscribe({
          next: (data) => {
            this.student = data;
          },
          error: (err) => {
            console.error('getStudentById failed:', err);
            this.errorMessage = err?.message || 'Failed to load student';
          }
        });
    });
  }

  ngOnDestroy(): void {
    this.routeSub?.unsubscribe();
    this.apiSub?.unsubscribe();
  }

  backToList() {
    this.router.navigate(['/students']);
  }

  editProfile() {
    const id = this.student?.id;
    if (id === null || id === undefined) return;
    this.router.navigate(['/students/edit', id]);
  }

  getFullName(s: StudentDto | null): string {
    if (!s) return 'N/A';
    const full = (s.fullName || '').trim();
    if (full) return full;

    const first = (s.firstName || '').trim();
    const last = (s.lastName || '').trim();
    return `${first} ${last}`.trim() || 'N/A';
  }

  initials(name: string) {
    const parts = (name || '').trim().split(/\s+/).filter(Boolean);
    if (!parts.length) return 'NA';
    if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }
}