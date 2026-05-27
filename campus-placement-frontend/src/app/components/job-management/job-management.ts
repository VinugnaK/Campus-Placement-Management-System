import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { AuthService } from '../../services/auth.service';

export interface Job {
  id?: number;
  jobRole: string;
  employeeId: number;
  tier: number;
}

export interface Employee {
  id: number;
  name: string;
  email?: string;
}

@Component({
  selector: 'app-job-management',
  standalone: true,
  imports: [CommonModule, FormsModule, HttpClientModule],
  templateUrl: './job-management.html',
  styleUrls: ['./job-management.css']
})
export class JobManagementComponent implements OnInit {
  private jobUrl = '/api/job';

  jobs: Job[] = [];
  showPanel = false;
  isEditMode = false;

  searchTerm = '';
  showFilterPanel = false;
  selectedTierFilter: number | null = null;

  errorMessage = '';
  successMessage = '';

  job: Job = this.resetJob();
  tiers = [1, 2, 3];

  loggedInRecruiter: Employee | null = null;

  constructor(
    private http: HttpClient,
    private cdr: ChangeDetectorRef,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadLoggedInUser();
    this.loadJobs();
  }

  loadLoggedInUser(): void {
    const existingUser = this.authService.getCurrentUser();

    if (existingUser) {
      this.loggedInRecruiter = {
        id: Number(existingUser.id),
        name: String(existingUser.name || '').trim(),
        email: String(existingUser.email || '').trim()
      };
      this.cdr.detectChanges();
      return;
    }

    this.authService.getSessionUser().subscribe({
      next: (user: any) => {
        this.authService.setCurrentUser(user);
        this.loggedInRecruiter = {
          id: Number(user?.id || 0),
          name: String(user?.name || '').trim(),
          email: String(user?.email || '').trim()
        };
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Session user load error:', err);
        this.loggedInRecruiter = null;
        this.errorMessage = 'Failed to load logged-in recruiter';
        this.cdr.detectChanges();
      }
    });
  }

  loadJobs(): void {
    this.http.get<any>(this.jobUrl).subscribe({
      next: (data) => {
        const rows = Array.isArray(data)
          ? data
          : Array.isArray(data?.content)
          ? data.content
          : Array.isArray(data?.data)
          ? data.data
          : [];

        this.jobs = rows.map((j: any) => ({
          id: Number(j.id),
          jobRole: String(j.jobRole ?? '').trim(),
          employeeId: Number(j.employeeId ?? 0),
          tier: Number(j.tier ?? 0)
        }));

        this.errorMessage = '';
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Jobs load error:', err);
        this.errorMessage = 'Failed to load jobs';
        this.cdr.detectChanges();
      }
    });
  }

  get filteredJobs(): Job[] {
    const term = (this.searchTerm || '').trim().toLowerCase();

    return this.jobs
      .filter(j => !term || (j.jobRole || '').toLowerCase().includes(term))
      .filter(j => this.selectedTierFilter === null || Number(j.tier) === this.selectedTierFilter);
  }

  resetJob(): Job {
    return {
      jobRole: '',
      employeeId: 0,
      tier: 0
    };
  }

  getEmployeeName(id: number): string {
    if (this.loggedInRecruiter && this.loggedInRecruiter.id === Number(id)) {
      return this.loggedInRecruiter.name;
    }
    return `Employee #${id}`;
  }

  openAddPanel(): void {
    this.isEditMode = false;
    this.job = this.resetJob();

    if (this.loggedInRecruiter) {
      this.job.employeeId = this.loggedInRecruiter.id;
    }

    this.errorMessage = '';
    this.successMessage = '';
    this.showPanel = true;
    this.cdr.detectChanges();
  }

  openEditPanel(job: Job): void {
    this.isEditMode = true;
    this.job = {
      id: job.id,
      jobRole: job.jobRole,
      employeeId: Number(job.employeeId),
      tier: Number(job.tier)
    };
    this.errorMessage = '';
    this.successMessage = '';
    this.showPanel = true;
    this.cdr.detectChanges();
  }

  cancel(): void {
    this.showPanel = false;
    this.isEditMode = false;
    this.job = this.resetJob();
    this.errorMessage = '';
    this.successMessage = '';
    this.cdr.detectChanges();
  }

  selectTier(t: number): void {
    this.job.tier = t;
    this.cdr.detectChanges();
  }

  saveJob(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.loggedInRecruiter || !this.loggedInRecruiter.id) {
      this.errorMessage = 'Logged-in recruiter not found';
      return;
    }

    const payload: Job = {
      jobRole: (this.job.jobRole || '').trim(),
      employeeId: this.loggedInRecruiter.id,
      tier: Number(this.job.tier)
    };

    if (!payload.jobRole) {
      this.errorMessage = 'Enter Job Title';
      return;
    }

    if (!payload.tier || payload.tier <= 0) {
      this.errorMessage = 'Select Tier';
      return;
    }

    if (this.isEditMode && this.job.id) {
      this.http.put(`${this.jobUrl}/${this.job.id}`, payload).subscribe({
        next: () => {
          this.successMessage = 'Job updated successfully';
          this.loadJobs();
          this.cdr.detectChanges();
          setTimeout(() => this.cancel(), 300);
        },
        error: (err) => {
          console.error('Update error:', err);
          this.errorMessage = err?.error?.message || 'Failed to update job';
          this.cdr.detectChanges();
        }
      });
    } else {
      this.http.post(this.jobUrl, payload).subscribe({
        next: () => {
          this.successMessage = 'Job added successfully';
          this.loadJobs();
          this.cdr.detectChanges();
          setTimeout(() => this.cancel(), 300);
        },
        error: (err) => {
          console.error('Create error:', err);
          this.errorMessage = err?.error?.message || 'Failed to add job';
          this.cdr.detectChanges();
        }
      });
    }
  }

  deleteJob(id: number): void {
    if (!confirm('Delete this job?')) return;

    this.http.delete(`${this.jobUrl}/${id}`).subscribe({
      next: () => {
        this.successMessage = 'Job deleted successfully';
        this.loadJobs();
        this.cancel();
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Delete error:', err);
        this.errorMessage = err?.error?.message || 'Failed to delete job';
        this.cdr.detectChanges();
      }
    });
  }

  toggleFilters(): void {
    this.showFilterPanel = !this.showFilterPanel;
    this.cdr.detectChanges();
  }

  setTierFilter(tier: number | null): void {
    this.selectedTierFilter = tier;
    this.cdr.detectChanges();
  }

  clearTierFilter(): void {
    this.selectedTierFilter = null;
    this.cdr.detectChanges();
  }

  exportJobs(): void {
    alert('Export clicked');
  }
}