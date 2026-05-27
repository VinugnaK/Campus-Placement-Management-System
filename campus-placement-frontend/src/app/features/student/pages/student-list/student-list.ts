import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';

import { StudentService } from '../../services/student.service';
import { StudentDto } from '../../models/student.model';

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './student-list.html',
  styleUrls: ['./student-list.css']
})
export class StudentList implements OnInit {
  students: StudentDto[] = [];
  filteredStudents: StudentDto[] = [];

  loading = false;
  errorMessage = '';

  showFilters = false;

  filter = {
    search: '',
    college: '',
    stream: '',
    batch: '',
    minCgpa: '',
    maxCgpa: ''
  };

  constructor(
    private studentService: StudentService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadStudents();
  }

  loadStudents() {
    this.loading = true;
    this.errorMessage = '';

    this.studentService.getStudents().subscribe({
      next: (data: StudentDto[]) => {
        this.students = Array.isArray(data) ? data : [];
        this.filteredStudents = [...this.students];
        this.loading = false;
        this.applyFilter();
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err?.message || 'Failed to load students';
      }
    });
  }

  // ---------- UI Helpers (DTO safe) ----------
  getFullName(s: StudentDto): string {
    const full = (s.fullName || '').trim();
    if (full) return full;

    const first = (s.firstName || '').trim();
    const last = (s.lastName || '').trim();
    return `${first} ${last}`.trim() || 'N/A';
  }

  getCollegeName(s: StudentDto): string {
    return (s.college?.name || '').trim();
  }

  getStreamName(s: StudentDto): string {
    return (s.stream?.streamName || '').trim();
  }

  getCourseName(s: StudentDto): string {
    return (s.course?.courseName || '').trim();
  }

  getInitialsFromStudent(s: StudentDto): string {
    const name = this.getFullName(s);
    const parts = (name || '').trim().split(/\s+/).filter(Boolean);
    if (parts.length === 0) return 'NA';
    if (parts.length === 1) return parts[0].slice(0, 2).toUpperCase();
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }

  // ---------- Filters ----------
  toggleFilters() {
    this.showFilters = !this.showFilters;
  }

  applyFilter() {
    const search = (this.filter.search || '').toLowerCase().trim();
    const college = (this.filter.college || '').toLowerCase().trim();
    const stream = (this.filter.stream || '').toLowerCase().trim();
    const batch = (this.filter.batch || '').toLowerCase().trim();

    const minCgpa = this.filter.minCgpa !== '' ? Number(this.filter.minCgpa) : null;
    const maxCgpa = this.filter.maxCgpa !== '' ? Number(this.filter.maxCgpa) : null;

    this.filteredStudents = this.students.filter((s) => {
      const name = this.getFullName(s).toLowerCase();
      const email = (s.email || '').toLowerCase();

      const sCollege = this.getCollegeName(s).toLowerCase();
      const sStream = this.getStreamName(s).toLowerCase();
      const sBatch = (s.batch || '').toLowerCase();

      const cgpa = Number(s.cgpa ?? 0);

      const matchSearch = !search || name.includes(search) || email.includes(search);
      const matchCollege = !college || sCollege.includes(college);
      const matchStream = !stream || sStream.includes(stream);
      const matchBatch = !batch || sBatch.includes(batch);

      const matchMinCgpa = minCgpa === null || cgpa >= minCgpa;
      const matchMaxCgpa = maxCgpa === null || cgpa <= maxCgpa;

      return matchSearch && matchCollege && matchStream && matchBatch && matchMinCgpa && matchMaxCgpa;
    });
  }

  clearFilters() {
    this.filter = {
      search: '',
      college: '',
      stream: '',
      batch: '',
      minCgpa: '',
      maxCgpa: ''
    };
    this.filteredStudents = [...this.students];
  }

  // ---------- Navigation ----------
  addStudent() {
    this.router.navigate(['/students/add']);
  }

  viewStudent(id: number | string) {
    this.router.navigate(['/students/view', id]);
  }

  editStudent(id: number | string) {
    this.router.navigate(['/students/edit', id]);
  }

  deleteStudent(id: number | string) {
    const numericId = Number(id);
    if (!Number.isFinite(numericId)) {
      alert('Invalid student id');
      return;
    }

    if (!confirm('Delete this student?')) return;

    this.studentService.deleteStudent(numericId).subscribe({
      next: () => this.loadStudents(),
      error: (err) => alert(err?.message || 'Delete failed')
    });
  }

  // placeholders
  exportStudents() {
    alert('Export feature can be added later (CSV/Excel).');
  }

  importStudents() {
    alert('Import feature can be added later (CSV/Excel).');
  }
}