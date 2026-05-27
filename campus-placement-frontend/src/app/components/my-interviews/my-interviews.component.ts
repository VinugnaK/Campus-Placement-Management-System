import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { MyInterviewService } from '../../services/myinterview.service';
import {
  MyInterview,
  MyInterviewFeedbackResponse,
  MyInterviewListResponse
} from '../../models/myinterview.model';

@Component({
  selector: 'app-my-interviews',
  standalone: true,
  imports: [CommonModule, FormsModule],
  providers: [DatePipe],
  templateUrl: './my-interviews.component.html',
  styleUrls: ['./my-interviews.component.css']
})
export class MyInterviewsComponent implements OnInit {
  interviews: MyInterview[] = [];
  filteredInterviews: MyInterview[] = [];
  paginatedInterviews: MyInterview[] = [];

  loading = false;
  feedbackLoading = false;
  errorMessage = '';

  searchText = '';
  currentPage = 1;
  pageSize = 2;
  totalPages = 1;

  selectedInterview: MyInterview | null = null;
  selectedFeedback: MyInterviewFeedbackResponse | null = null;
  showDetailsPanel = false;

  constructor(
    private myInterviewService: MyInterviewService,
    private datePipe: DatePipe,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadMyInterviews();
  }

  loadMyInterviews(): void {
    this.loading = true;
    this.errorMessage = '';

    this.myInterviewService
      .getMyInterviews()
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (response: MyInterviewListResponse) => {
          const list = Array.isArray(response?.interviews) ? response.interviews : [];
          this.interviews = list;
          this.filteredInterviews = [...list];
          this.currentPage = 1;
          this.updatePagination();
          this.cdr.detectChanges();
        },
        error: (error: Error) => {
          this.errorMessage = error?.message || 'Failed to load interviews';
          this.interviews = [];
          this.filteredInterviews = [];
          this.paginatedInterviews = [];
          this.currentPage = 1;
          this.totalPages = 1;
          this.cdr.detectChanges();
        }
      });
  }

  applyFilters(): void {
    const search = this.searchText.trim().toLowerCase();

    this.filteredInterviews = this.interviews.filter((item: MyInterview) =>
      !search ||
      (item.studentName || '').toLowerCase().includes(search) ||
      (item.collegeName || '').toLowerCase().includes(search) ||
      (item.roundName || '').toLowerCase().includes(search) ||
      (item.email || '').toLowerCase().includes(search) ||
      (item.interviewStatus || '').toLowerCase().includes(search)
    );

    this.currentPage = 1;
    this.updatePagination();
    this.cdr.detectChanges();
  }

  updatePagination(): void {
    this.totalPages = Math.max(1, Math.ceil(this.filteredInterviews.length / this.pageSize));

    if (this.currentPage > this.totalPages) {
      this.currentPage = this.totalPages;
    }

    const start = (this.currentPage - 1) * this.pageSize;
    const end = start + this.pageSize;
    this.paginatedInterviews = this.filteredInterviews.slice(start, end);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
      this.updatePagination();
      this.cdr.detectChanges();
    }
  }

  prevPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
      this.updatePagination();
      this.cdr.detectChanges();
    }
  }

  viewFeedback(interview: MyInterview): void {
    if (!interview?.studentId) return;

    this.selectedInterview = interview;
    this.selectedFeedback = null;
    this.showDetailsPanel = true;
    this.feedbackLoading = true;
    this.errorMessage = '';

    this.myInterviewService
      .getFeedback(interview.studentId)
      .pipe(
        finalize(() => {
          this.feedbackLoading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (response: MyInterviewFeedbackResponse) => {
          this.selectedFeedback = response;
          this.cdr.detectChanges();
        },
        error: (error: Error) => {
          this.errorMessage = error?.message || 'Failed to load feedback';
          this.cdr.detectChanges();
        }
      });
  }

  closePanel(): void {
    this.showDetailsPanel = false;
    this.selectedInterview = null;
    this.selectedFeedback = null;
    this.cdr.detectChanges();
  }

  exportCsv(): void {
    const rows = this.filteredInterviews.map((item: MyInterview) => ({
      StudentName: item.studentName || '',
      Email: item.email || '',
      College: item.collegeName || '',
      Tier: item.collegeTier ?? '',
      Round: item.roundName || '',
      Date: this.formatDate(item.date),
      StartTime: item.slot?.driveDay?.startTime || '',
      EndTime: item.slot?.driveDay?.endTime || '',
      Mode: this.getInterviewMode(item),
      Status: item.interviewStatus || '',
      TechRecommendation: item.techSkillsRecommendation || '',
      Feedback: item.feedback || ''
    }));

    if (!rows.length) {
      this.errorMessage = 'No data to export';
      return;
    }

    const headers = Object.keys(rows[0]);
    const csvContent = [
      headers.join(','),
      ...rows.map((row: Record<string, unknown>) =>
        headers.map((header: string) => `"${String(row[header] ?? '').replace(/"/g, '""')}"`).join(',')
      )
    ].join('\n');

    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = window.URL.createObjectURL(blob);

    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', 'my-interviews.csv');
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    window.URL.revokeObjectURL(url);
  }

  getInterviewMode(interview: MyInterview): string {
    return interview?.slot?.driveDay?.startTime ? 'Online' : 'Offline';
  }

  getStatusClass(status?: string): string {
    const value = (status || '').toLowerCase();

    if (value.includes('selected')) return 'selected';
    if (value.includes('rejected')) return 'rejected';
    if (value.includes('pending')) return 'pending';
    if (value.includes('completed')) return 'completed';

    return 'default';
  }

  formatDate(date?: string): string {
    if (!date) return '-';
    return this.datePipe.transform(date, 'dd MMM yyyy') || date;
  }

  formatTimeRange(interview: MyInterview): string {
    const start = interview?.slot?.driveDay?.startTime;
    const end = interview?.slot?.driveDay?.endTime;

    if (!start || !end) return 'Offline';
    return `${start} - ${end}`;
  }

  getPanelStudentName(): string {
    return this.selectedInterview?.studentName || '-';
  }

  getPanelCollegeName(): string {
    return this.selectedInterview?.collegeName || '-';
  }

  getPanelRound(): string {
    return this.selectedFeedback?.roundName || this.selectedInterview?.roundName || '-';
  }

  getPanelEmail(): string {
    return this.selectedInterview?.email || '-';
  }

  getPanelMode(): string {
    return this.selectedInterview ? this.getInterviewMode(this.selectedInterview) : '-';
  }

  getPanelInterviewDate(): string {
    return this.formatDate(this.selectedFeedback?.date || this.selectedInterview?.date);
  }

  getPanelInterviewSlot(): string {
    return this.selectedInterview ? this.formatTimeRange(this.selectedInterview) : '-';
  }

  getPanelStatus(): string {
    return this.selectedFeedback?.interviewStatus || this.selectedInterview?.interviewStatus || '-';
  }

  getPanelTechRecommendation(): string {
    return this.selectedFeedback?.techSkillsRecommendation ||
      this.selectedInterview?.techSkillsRecommendation ||
      '-';
  }

  getPanelFeedback(): string {
    return this.selectedFeedback?.feedback || this.selectedInterview?.feedback || '-';
  }
}