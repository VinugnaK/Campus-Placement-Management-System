import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { forkJoin } from 'rxjs';

import {
  Employee,
  EmployeeCard,
  EmployeeCounts,
  EmployeeDashboardResponse,
  EmployeeDetailResponse,
  EmployeeStatus
} from '../../models/employee.model';
import { EmployeeService } from '../../services/employee.service';
import { isValidBasicEmail, isValidBasicPhone } from '../../utils/contact-validation';

type RoleFilter = 'ALL' | 'RECRUITER' | 'PANNELLIST' | 'VIEWER';
type PanelMode = 'none' | 'view' | 'add' | 'edit';
type DetailTab = 'overview' | 'activity';

@Component({
  selector: 'app-employee-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './employee-management.component.html',
  styleUrls: ['./employee-management.component.css']
})
export class EmployeeManagementComponent implements OnInit {
  listLoading = false;
  detailLoading = false;
  saveLoading = false;

  errorMessage = '';
  successMessage = '';

  allEmployees: EmployeeCard[] = [];
  filteredEmployees: EmployeeCard[] = [];
  pagedEmployees: EmployeeCard[] = [];

  counts: EmployeeCounts = {
    all: 0,
    recruiter: 0,
    pannelist: 0,
    viewer: 0
  };

  employeeStatuses: EmployeeStatus[] = [];

  searchText = '';
  roleFilter: RoleFilter = 'ALL';

  panelMode: PanelMode = 'none';
  detailTab: DetailTab = 'overview';

  selectedEmployeeId: number | null = null;
  selectedEmployeeDetail: EmployeeDetailResponse | null = null;

  formModel: any = this.getEmptyEmployee();
  editingEmployeeId: number | null = null;

  showPassword = false;

  constructor(
    private employeeService: EmployeeService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {
    this.listLoading = true;
    this.clearMessages();

    forkJoin({
      dashboard: this.employeeService.getEmployeeDashboard(),
      statuses: this.employeeService.getEmployeeStatuses()
    }).subscribe({
      next: ({ dashboard, statuses }) => {
        this.employeeStatuses = statuses || [];
        this.setDashboardData(dashboard);
        this.listLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Failed to load employee data.';
        this.listLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  setDashboardData(response: EmployeeDashboardResponse): void {
    this.allEmployees = response?.employees || [];
    this.counts = response?.counts || {
      all: 0,
      recruiter: 0,
      pannelist: 0,
      viewer: 0
    };
    this.applyFilters();
  }

  applyFilters(): void {
    let list = [...this.allEmployees];
    const text = this.searchText.trim().toLowerCase();

    if (text) {
      list = list.filter(emp =>
        (emp.name || '').toLowerCase().includes(text) ||
        (emp.bu || '').toLowerCase().includes(text) ||
        (emp.level || '').toLowerCase().includes(text) ||
        this.getRoleName(emp.employeeStatusId).toLowerCase().includes(text)
      );
    }

    if (this.roleFilter !== 'ALL') {
      list = list.filter(emp => this.mapRole(emp.employeeStatusId) === this.roleFilter);
    }

    this.filteredEmployees = list;
    this.pagedEmployees = list;
  }

  onSearchChange(): void {
    this.applyFilters();
  }

  setRoleFilter(filter: RoleFilter): void {
    this.roleFilter = filter;
    this.applyFilters();
  }

  openAddPanel(): void {
    this.clearMessages();
    this.panelMode = 'add';
    this.editingEmployeeId = null;
    this.selectedEmployeeId = null;
    this.selectedEmployeeDetail = null;
    this.detailLoading = false;
    this.showPassword = false;
    this.formModel = this.getEmptyEmployee();
    this.cdr.detectChanges();
  }

  openViewPanel(employee: EmployeeCard): void {
    this.clearMessages();
    this.panelMode = 'view';
    this.detailTab = 'overview';
    this.selectedEmployeeId = employee.id;
    this.selectedEmployeeDetail = null;
    this.detailLoading = true;

    this.cdr.detectChanges();
    this.loadEmployeeDetail(employee.id, 'overview');
  }

  loadEmployeeDetail(id: number, tab: DetailTab): void {
    this.detailLoading = true;
    this.selectedEmployeeId = id;
    this.cdr.detectChanges();

    this.employeeService.getEmployeeById(id, tab).subscribe({
      next: (res) => {
        this.selectedEmployeeDetail = { ...res };

        if (tab === 'activity' && (!res.activityTab || res.activityTab.length === 0)) {
          this.selectedEmployeeDetail.activityTab = [
            { title: 'Completed interview', subtitle: `${res.name} - SDE Role`, time: '2 hours ago' },
            { title: 'Applied to drive', subtitle: 'TechCorp Campus Drive', time: '1 day ago' },
            { title: 'Updated availability', subtitle: 'Next week slots', time: '2 days ago' }
          ];
        }

        this.detailLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Failed to load employee details.';
        this.detailLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  switchTab(tab: DetailTab): void {
    this.detailTab = tab;
    if (this.selectedEmployeeId != null) {
      this.loadEmployeeDetail(this.selectedEmployeeId, tab);
    }
  }

  openEditPanel(employee: EmployeeCard, event?: Event): void {
    if (event) event.stopPropagation();

    this.clearMessages();
    this.panelMode = 'edit';
    this.editingEmployeeId = employee.id;
    this.selectedEmployeeId = employee.id;
    this.detailLoading = true;
    this.showPassword = false;

    this.cdr.detectChanges();

    this.employeeService.getEmployeeById(employee.id, 'overview').subscribe({
      next: (res) => {
        this.formModel = {
          id: res.id,
          name: res.name || '',
          email: res.overviewTab?.email || '',
          phoneNumber: res.overviewTab?.phoneNumber || '',
          password: '',
          gender: this.normalizeGender(res.overviewTab?.gender || ''),
          bu: res.bu || '',
          level: res.level || '',
          employeeStatusId: this.getStatusIdByDesignation(res.designation),
          pannelistType: ''
        };

        this.detailLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Failed to load employee for edit.';
        this.detailLoading = false;
        this.cdr.detectChanges();
      }
    });
  }

  normalizePhoneInput(): void {
    const value = String(this.formModel.phoneNumber ?? '');
    this.formModel.phoneNumber = value.replace(/\D/g, '').slice(0, 10);
  }

  normalizeEmailInput(): void {
    this.formModel.email = String(this.formModel.email ?? '').trim();
  }

saveEmployee(form: NgForm): void {
  this.clearMessages();

  if (!form || form.invalid) {
    this.errorMessage = 'Please fill all required fields.';
    this.cdr.detectChanges();
    return;
  }

  if (!isValidBasicEmail(this.formModel.email)) {
    this.errorMessage = 'Enter a valid email address.';
    this.cdr.detectChanges();
    return;
  }

  if (!isValidBasicPhone(this.formModel.phoneNumber)) {
    this.errorMessage = 'Enter a valid 10-digit phone number.';
    this.cdr.detectChanges();
    return;
  }

  this.saveLoading = true;
  this.cdr.detectChanges();

  if (this.panelMode === 'add') {
    const addPayload: any = {
      name: this.formModel.name?.trim() || '',
      email: this.formModel.email?.trim() || '',
      phoneNumber: this.formModel.phoneNumber?.trim() || '',
      gender: this.normalizeGender(this.formModel.gender),
      bu: this.formModel.bu?.trim() || '',
      level: this.formModel.level?.trim() || '',
      employeeStatusId: Number(this.formModel.employeeStatusId),
      pannelistType: this.shouldShowPannelistType()
        ? (this.formModel.pannelistType?.trim() || null)
        : null
    };

    console.log('ADD PAYLOAD = ', addPayload);

    this.employeeService.addEmployee(addPayload).subscribe({
      next: () => {
        this.successMessage = 'Employee added successfully. Login credentials were sent to the employee email.';
        this.saveLoading = false;
        this.closePanel();
        this.loadData();
      },
      error: (err) => {
        console.error('Add employee error:', err);
        this.errorMessage = this.getErrorMessage(err, 'Failed to add employee.');
        this.saveLoading = false;
        this.cdr.detectChanges();
      }
    });
    return;
  }

  if (this.panelMode === 'edit' && this.editingEmployeeId) {
    const updatePayload: any = {
      name: this.formModel.name?.trim() || '',
      email: this.formModel.email?.trim() || '',
      phoneNumber: this.formModel.phoneNumber?.trim() || '',
      gender: this.normalizeGender(this.formModel.gender),
      bu: this.formModel.bu?.trim() || '',
      level: this.formModel.level?.trim() || '',
      employeeStatusId: Number(this.formModel.employeeStatusId),
      pannelistType: this.shouldShowPannelistType()
        ? (this.formModel.pannelistType?.trim() || null)
        : null,
      password: this.formModel.password?.trim() || ''
    };

    console.log('UPDATE PAYLOAD = ', updatePayload);

    this.employeeService.updateEmployee(this.editingEmployeeId, updatePayload).subscribe({
      next: () => {
        this.successMessage = 'Employee updated successfully.';
        this.saveLoading = false;
        this.closePanel();
        this.loadData();
      },
      error: (err) => {
        console.error('Update employee error:', err);
        this.errorMessage = this.getErrorMessage(err, 'Failed to update employee.');
        this.saveLoading = false;
        this.cdr.detectChanges();
      }
    });
  }
}

  removeEmployee(employee: EmployeeCard, event?: Event): void {
    if (event) event.stopPropagation();

    const ok = confirm(`Are you sure you want to remove ${employee.name}?`);
    if (!ok) return;

    this.employeeService.deleteEmployee(employee.id).subscribe({
      next: () => {
        this.successMessage = 'Employee removed successfully.';
        this.loadData();

        if (this.selectedEmployeeId === employee.id) {
          this.closePanel();
        }
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = this.getErrorMessage(err, 'Failed to remove employee.');
        this.cdr.detectChanges();
      }
    });
  }

  removeSelectedEmployee(): void {
    if (!this.selectedEmployeeDetail?.id) return;

    const ok = confirm(`Are you sure you want to remove ${this.selectedEmployeeDetail.name}?`);
    if (!ok) return;

    this.employeeService.deleteEmployee(this.selectedEmployeeDetail.id).subscribe({
      next: () => {
        this.successMessage = 'Employee removed successfully.';
        this.closePanel();
        this.loadData();
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = this.getErrorMessage(err, 'Failed to remove employee.');
        this.cdr.detectChanges();
      }
    });
  }

  closePanel(): void {
    this.panelMode = 'none';
    this.selectedEmployeeId = null;
    this.selectedEmployeeDetail = null;
    this.editingEmployeeId = null;
    this.detailLoading = false;
    this.saveLoading = false;
    this.showPassword = false;
    this.formModel = this.getEmptyEmployee();
    this.cdr.detectChanges();
  }

  getEmptyEmployee(): any {
    return {
      name: '',
      email: '',
      phoneNumber: '',
      password: '',
      gender: '',
      bu: '',
      level: '',
      employeeStatusId: undefined,
      pannelistType: ''
    };
  }

  shouldShowPannelistType(): boolean {
    const role = this.getRoleName(this.formModel.employeeStatusId).toLowerCase();
    return role === 'pannelist' || role === 'panelist';
  }

  getRoleName(statusId?: number): string {
    if (!statusId) return 'Unknown';
    const found = this.employeeStatuses.find(s => s.id === statusId);
    return this.formatRoleLabel(found?.designation);
  }

  formatRoleLabel(role?: string): string {
    const normalizedRole = String(role || '').trim().toLowerCase();

    if (normalizedRole === 'recruiter') return 'Recruiter';
    if (normalizedRole === 'pannelist' || normalizedRole === 'panelist') return 'Panelist';
    if (normalizedRole === 'viewer') return 'Viewer';

    return role || 'Unknown';
  }

  getStatusIdByDesignation(designation?: string): number | undefined {
    if (!designation) return undefined;
    const found = this.employeeStatuses.find(
      s => s.designation.toLowerCase() === designation.toLowerCase()
    );
    return found?.id;
  }

  mapRole(statusId?: number): RoleFilter {
    const role = this.getRoleName(statusId).toLowerCase();
    if (role === 'recruiter') return 'RECRUITER';
    if (role === 'pannelist' || role === 'panelist') return 'PANNELLIST';
    if (role === 'viewer') return 'VIEWER';
    return 'ALL';
  }

  getAvatarClass(statusId?: number): string {
    const role = this.mapRole(statusId);
    if (role === 'RECRUITER') return 'recruiter';
    if (role === 'PANNELLIST') return 'pannelist';
    if (role === 'VIEWER') return 'viewer';
    return 'default';
  }

  getInitials(name?: string): string {
    if (!name) return '--';
    return name
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map(part => part.charAt(0).toUpperCase())
      .join('');
  }

  normalizeGender(value: string): string {
    const g = (value || '').toUpperCase();
    if (g === 'M' || g === 'F' || g === 'O') return g;
    if (g === 'OTHER') return 'O';
    return value || '';
  }

  clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }

  getErrorMessage(err: any, fallback: string): string {
    return err?.error?.message || err?.error || fallback;
  }

  trackById(index: number, item: EmployeeCard): number {
    return item.id;
  }
}
