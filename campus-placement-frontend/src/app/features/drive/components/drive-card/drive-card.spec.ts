import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DriveCard } from './drive-card';

describe('DriveCard', () => {
  let component: DriveCard;
  let fixture: ComponentFixture<DriveCard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DriveCard]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DriveCard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
