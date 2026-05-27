export interface PlacementOfficer {
  id?: number;
  name: string;
  email: string;
  phoneNumber: string;
  collegeId?: number;
}

export interface College {
  id?: number;
  name: string;
  location: string;
  tier: number; // just a number
  placementOfficer?: PlacementOfficer | null;
}