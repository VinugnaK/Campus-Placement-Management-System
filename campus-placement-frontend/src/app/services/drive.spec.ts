import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { DriveService, Drive } from '../features/drive/services/drive.service';
import { HttpClient } from '@angular/common/http';

describe('DriveService', () => {
  let service: DriveService;
  let httpMock: HttpTestingController;

  const dummyDrive: Drive = {
    startDate: '2026-01-01',
    endDate: '2026-01-05',
    totalPanelistApply: 5,
    employeeCreatedBy: {
      id: 1,
      name: 'Rahul',
      phoneNumber: '1234567890',
      email: 'rahul@test.com',
      gender: 'Male',
      level: 'L1',
      bu: 'IT',
      pannelistType: null,
      employeeStatus: { id: 1, designation: 'Manager' }
    },
    driveType: { id: 1, mode: 'Online' },
    driveStatus: { id: 1, statusName: 'Planned' }
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [DriveService]
    });

    service = TestBed.inject(DriveService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify(); // Ensure no outstanding requests
  });

  /* ---------- TEST: Service creation ---------- */
  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  /* ---------- TEST: GET all drives ---------- */
  it('should fetch all drives', () => {
    const drivesArray: Drive[] = [dummyDrive];

    service.getDrives().subscribe(drives => {
      expect(drives.length).toBe(1);
      expect(drives).toEqual(drivesArray);
    });

    const req = httpMock.expectOne('http://localhost:9090/drive');
    expect(req.request.method).toBe('GET');
    req.flush(drivesArray);
  });

  /* ---------- TEST: GET drive by ID ---------- */
  it('should fetch a drive by ID', () => {
    service.getDriveById(1).subscribe(drive => {
      expect(drive).toEqual(dummyDrive);
    });

    const req = httpMock.expectOne('http://localhost:9090/drive/1');
    expect(req.request.method).toBe('GET');
    req.flush(dummyDrive);
  });

  /* ---------- TEST: CREATE drive ---------- */
  it('should create a new drive', () => {
    service.createDrive(dummyDrive).subscribe(drive => {
      expect(drive).toEqual(dummyDrive);
    });

    const req = httpMock.expectOne('http://localhost:9090/drive');
    expect(req.request.method).toBe('POST');
    // ID should NOT be sent in POST payload
    expect(req.request.body.id).toBeUndefined();
    req.flush(dummyDrive);
  });

  /* ---------- TEST: UPDATE drive ---------- */
  it('should update a drive', () => {
    service.updateDrive(1, dummyDrive).subscribe(drive => {
      expect(drive).toEqual(dummyDrive);
    });

    const req = httpMock.expectOne('http://localhost:9090/drive/1');
    expect(req.request.method).toBe('PUT');
    req.flush(dummyDrive);
  });

  /* ---------- TEST: DELETE drive ---------- */
  it('should delete a drive', () => {
    service.deleteDrive(1).subscribe(res => {
      expect(res).toBeNull();

    });

    const req = httpMock.expectOne('http://localhost:9090/drive/1');
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
