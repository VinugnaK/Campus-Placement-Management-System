import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { StreamService } from '../../services/stream.service';
import { CourseService } from '../../services/course.service';
import { Stream } from '../../models/stream.model';
import { Course } from '../../models/course.model';

type Tab = 'stream' | 'course';

@Component({
  selector: 'app-stream-course-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './stream-course-management.html',
  styleUrls: ['./stream-course-management.css']
})
export class StreamCourseManagementComponent implements OnInit {
  tab: Tab = 'stream';
  loading = false;
  errorMessage = '';
  streamsLoaded = false;
  coursesLoaded = false;

  streams: Stream[] = [];
  courses: Course[] = [];

  newStreamName = '';
  newCourseName = '';
  showStreamInput = false;
  showCourseInput = false;

  constructor(
    private streamService: StreamService,
    private courseService: CourseService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.tab = 'stream';
    this.loadInitialTabData();
  }

  loadInitialTabData(): void {
    this.loading = true;
    this.errorMessage = '';

    this.streamService.getAllStreams()
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (data) => {
          this.streams = data ?? [];
          this.streamsLoaded = true;
        },
        error: (e) => {
          this.streams = [];
          this.errorMessage = e?.message || 'Failed to load streams';
        }
      });
  }

  setTab(t: Tab): void {
    if (this.tab === t) {
      return;
    }

    this.tab = t;
    this.errorMessage = '';
    this.showStreamInput = false;
    this.showCourseInput = false;

    if (t === 'stream') {
      if (!this.streamsLoaded) {
        this.refreshStreams();
      }
    } else {
      if (!this.coursesLoaded) {
        this.refreshCourses();
      }
    }
  }

  refreshStreams(): void {
    this.loading = true;
    this.errorMessage = '';

    this.streamService.getAllStreams()
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (data) => {
          this.streams = data ?? [];
          this.streamsLoaded = true;
        },
        error: (e) => {
          this.streams = [];
          this.errorMessage = e?.message || 'Failed to load streams';
        }
      });
  }

  refreshCourses(): void {
    this.loading = true;
    this.errorMessage = '';

    this.courseService.getAllCourses()
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: (data) => {
          this.courses = data ?? [];
          this.coursesLoaded = true;
        },
        error: (e) => {
          this.courses = [];
          this.errorMessage = e?.message || 'Failed to load courses';
        }
      });
  }

  /* ===== STREAM ===== */
  confirmAddStream(): void {
    const name = (this.newStreamName || '').trim();

    if (!name) {
      this.errorMessage = 'Enter stream name';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.streamService.createStream({ streamName: name })
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: () => {
          this.newStreamName = '';
          this.showStreamInput = false;
          this.refreshStreams();
        },
        error: (e) => {
          this.errorMessage = e?.message || 'Failed to add stream';
        }
      });
  }

  cancelStream(): void {
    this.newStreamName = '';
    this.showStreamInput = false;
    this.errorMessage = '';
  }

  deleteStream(id?: number): void {
    if (!id) return;
    if (!confirm('Delete this stream?')) return;

    this.loading = true;
    this.errorMessage = '';

    this.streamService.deleteStream(id)
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: () => this.refreshStreams(),
        error: (e) => {
          this.errorMessage = e?.message || 'Failed to delete stream';
        }
      });
  }

  /* ===== COURSE ===== */
  confirmAddCourse(): void {
    const name = (this.newCourseName || '').trim();

    if (!name) {
      this.errorMessage = 'Enter course name';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.courseService.createCourse({ courseName: name })
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: () => {
          this.newCourseName = '';
          this.showCourseInput = false;
          this.refreshCourses();
        },
        error: (e) => {
          this.errorMessage = e?.message || 'Failed to add course';
        }
      });
  }

  cancelCourse(): void {
    this.newCourseName = '';
    this.showCourseInput = false;
    this.errorMessage = '';
  }

  deleteCourse(id?: number): void {
    if (!id) return;
    if (!confirm('Delete this course?')) return;

    this.loading = true;
    this.errorMessage = '';

    this.courseService.deleteCourse(id)
      .pipe(finalize(() => {
        this.loading = false;
        this.cdr.detectChanges();
      }))
      .subscribe({
        next: () => this.refreshCourses(),
        error: (e) => {
          this.errorMessage = e?.message || 'Failed to delete course';
        }
      });
  }

  trackById(index: number, item: { id?: number }): number {
    return item.id ?? index;
  }
}
