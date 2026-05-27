import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DriveList } from './drive-list';

describe('DriveList', () => {
  let component: DriveList;
  let fixture: ComponentFixture<DriveList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DriveList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DriveList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
