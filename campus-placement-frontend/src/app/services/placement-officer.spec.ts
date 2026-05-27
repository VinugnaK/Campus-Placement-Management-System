import { TestBed } from '@angular/core/testing';

import { PlacementOfficer } from './placement-officer';

describe('PlacementOfficer', () => {
  let service: PlacementOfficer;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(PlacementOfficer);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
