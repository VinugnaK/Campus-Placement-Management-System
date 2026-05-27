import { FormsModule } from '@angular/forms';
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { DrivePService } from '../../services/drivep.service';
import { DriveP } from '../../models/drivep.model';
import { ChangeDetectorRef } from '@angular/core';

@Component({
  selector: 'app-drivep',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './drivep.component.html',
  styleUrls: ['./drivep.component.css']
})
export class DrivePComponent implements OnInit {

  drives: DriveP[] = [];
  allDrives: DriveP[] = [];

  searchText: string = '';
  selectedType: string = '';
  selectedStatus: string = '';

  isMyDrives = false;

  resolvingIndex: number | null = null;
  showFilters: boolean = false;

  currentPage = 1;
  pageSize = 8;

  get totalPages(): number {
    return Math.ceil(this.drives.length / this.pageSize);
  }

  get pagedDrives(): DriveP[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.drives.slice(start, start + this.pageSize);
  }

  get pageNumbers(): number[] {
    return Array.from({ length: this.totalPages }, (_, i) => i + 1);
  }

  goToPage(page: number): void {
    if (page < 1 || page > this.totalPages) return;
    this.currentPage = page;
  }

  constructor(
  private driveService: DrivePService,
  private router: Router,
  private cdr: ChangeDetectorRef   
) {}

  ngOnInit(): void {
    this.loadAllDrives();
  }

  viewDrive(drive: DriveP, index: number): void {
  this.router.navigate(['/drivep', drive.id],  
  );
}

  applyFilters(): void {
    this.drives = this.allDrives.filter((drive) => {
      const searchMatch =
        !this.searchText ||
        this.getColleges(drive).toLowerCase().includes(this.searchText.toLowerCase()) ||
        drive.driveType.toLowerCase().includes(this.searchText.toLowerCase()) ||
        drive.driveStatus?.statusName.toLowerCase().includes(this.searchText.toLowerCase());

      const typeMatch = !this.selectedType || drive.driveType === this.selectedType;
      const statusMatch = !this.selectedStatus || drive.driveStatus?.statusName === this.selectedStatus;

      return searchMatch && typeMatch && statusMatch;
    });

    this.currentPage = 1;
  }

 loadAllDrives(): void {
  this.isMyDrives = false;

  this.driveService.getAllDrives().subscribe({
    next: (res) => {
      this.allDrives = res;

      this.drives = [...res];    
      this.applyFilters();

      this.cdr.detectChanges();  
    },
    error: (err) => console.error('getAllDrives failed:', err)
  });
}
loadMyDrives(): void {
  this.isMyDrives = true;

  this.driveService.getMyDrives().subscribe({
    next: (res) => {
      this.allDrives = res;

      this.drives = [...res];
      this.applyFilters();

      this.cdr.detectChanges();  // 👈 IMPORTANT
    },
    error: (err) => console.error('getMyDrives failed:', err)
  });
}

  getStatus(drive: DriveP): string {
    return drive.driveStatus?.statusName ?? '';
  }

  isDisabled(drive: DriveP): boolean {
    const s = drive.driveStatus?.statusName;
    return s === 'CANCELLED' || s === 'COMPLETED';
  }

  getColleges(drive: any): string {
    if (drive.colleges && drive.colleges.length > 0) {
      return drive.colleges.map((c: any) => c.collegeName).join(', ');
    }
    if (drive.collegeNames && drive.collegeNames.collegeName) {
      return drive.collegeNames.collegeName;
    }
    return '—';
  }

  toggleFilters(): void {
    this.showFilters = !this.showFilters;
  }

  closeFilters(): void {
    this.showFilters = false;
  }

  resetFilters(): void {
    this.selectedType = '';
    this.selectedStatus = '';
    this.searchText = '';
    this.applyFilters();
  }

  exportToCSV(): void {
    if (!this.drives || this.drives.length === 0) {
      alert('No data to export');
      return;
    }

    const headers = ['Drive Type', 'Status', 'Start Date', 'End Date', 'Colleges', 'Applied Count'];
    const csvRows = [headers.join(',')];

    this.drives.forEach(drive => {
      const row = [
        drive.driveType,
        drive.driveStatus?.statusName,
        drive.startDate,
        drive.endDate,
        this.getColleges(drive),
        drive.appliedCount
      ];
      csvRows.push(row.map(value => `"${String(value).replace(/"/g, '""')}"`).join(','));
    });

    const csvString = csvRows.join('\n');
    const blob = new Blob([csvString], { type: 'text/csv;charset=utf-8;' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.setAttribute('href', url);
    a.setAttribute('download', 'drives.csv');
    a.click();
    window.URL.revokeObjectURL(url);
  }
}
