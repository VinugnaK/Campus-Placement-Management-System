import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { DriveDetail } from '../models/drive-detailp.model';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class DriveDetailPService {

  private baseUrl = 'http://localhost:9090';

  constructor(private http: HttpClient) {}

  
getDrive(id: number): Observable<DriveDetail> {
  return this.http.get<DriveDetail>(
    `${this.baseUrl}/panelist/drives/${id}`,
    { withCredentials: true }
  );
}
  // POST — first time
  applyOnline(id: number, payload: any): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/panelavailapplyonline/online/drives/${id}/availability`,
      payload,
      { withCredentials: true }
    );
  }

  applyOffline(id: number, payload: any): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/panelavailapplyoffline/offline/drives/${id}/availability`,
      payload,
      { withCredentials: true }
    );
  }

  // ← ADD THESE TWO PUT methods
  updateOnline(id: number, payload: any): Observable<any> {
    return this.http.put(
      `${this.baseUrl}/panelavailupdateonline/online/drives/${id}/availability`,
      payload,
      { withCredentials: true }
    );
  }

  updateOffline(id: number, payload: any): Observable<any> {
    return this.http.put(
      `${this.baseUrl}/panelavailupdateoffline/offline/drives/${id}/availability`,
      payload,
      { withCredentials: true }
    );
  }
  deleteOnline(id: number): Observable<any> {
  return this.http.delete(
    `${this.baseUrl}/paneldeleteon/online/drives/${id}/availability`,
    { withCredentials: true }
  );
}

deleteOffline(id: number): Observable<any> {
  return this.http.delete(
    `${this.baseUrl}/paneldeleteoff/offline/drives/${id}/availability`,
    { withCredentials: true }
  );
}
}