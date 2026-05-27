import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CollegeManagement } from './college-management';

describe('CollegeManagement', () => {
  let component: CollegeManagement;
  let fixture: ComponentFixture<CollegeManagement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CollegeManagement]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CollegeManagement);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
