import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Round } from '../models/round.model';
import { TierRound } from '../models/tier-round.model';


@Injectable({
  providedIn: 'root'
})
export class TierRoundService {

  private baseUrl = 'http://localhost:9090';

  constructor(private http: HttpClient) {}

  // rounds

  getRounds(): Observable<Round[]> {
    return this.http.get<Round[]>(`${this.baseUrl}/r/rounds`, {
      withCredentials: true
    });
  }

  createRound(round: any) {  
    return this.http.post(
      `${this.baseUrl}/r/post/rounds`,
      round,
      { withCredentials: true }
    );
  }

  updateRound(id: number, round: any) {   
    return this.http.put(
      `${this.baseUrl}/r/rounds/${id}`,
      round,
      { withCredentials: true }
    );
  }

  // tier mapping

  getTierRounds(): Observable<TierRound[]> {
    return this.http.get<TierRound[]>(
      'http://localhost:9090/TierRoundManagement',   
      { withCredentials: true }
    );
  }
deleteRoundFromTier(tierId: number, roundId: number) {
  return this.http.delete(
    `http://localhost:9090/TierRoundManagement/${tierId}/round/${roundId}`,
    { withCredentials: true }
  );
}
deleteTier(tierId: number) {
  return this.http.delete(
    `${this.baseUrl}/TierRoundManagement/${tierId}`,
     { withCredentials: true }
  );
}
createTier(body: { tierNumber: number }) {
  return this.http.post(
    `${this.baseUrl}/TierRoundManagement`,
    body,
    { withCredentials: true }   
  );
}
addRoundToTier(tierId: number, detailedRoundId: number) {
  return this.http.post(
    `${this.baseUrl}/TierRoundManagement/${tierId}/round`,
    { detailedRoundId },
    { withCredentials: true }
  );
}
updateRoundOrder(tierId: number, roundIdsInOrder: number[]) {
  return this.http.put(
    `${this.baseUrl}/TierRoundManagement/${tierId}/round`,
    { roundIdsInOrder },
    { withCredentials: true }
  );
}

  
}