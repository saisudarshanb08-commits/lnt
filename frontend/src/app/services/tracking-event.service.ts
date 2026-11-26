import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TrackingEvent, TrackingEventRequest } from '../models/tracking-event.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class TrackingEventService {
  private apiUrl = 'http://localhost:8080/api/tracking-events';

  constructor(private http: HttpClient) {}

  getAll(shipmentId?: number): Observable<ApiResponse<TrackingEvent[]>> {
    let params = new HttpParams();
    if (shipmentId) {
      params = params.set('shipmentId', shipmentId.toString());
    }
    return this.http.get<ApiResponse<TrackingEvent[]>>(this.apiUrl, { params });
  }

  append(request: TrackingEventRequest): Observable<ApiResponse<TrackingEvent>> {
    return this.http.post<ApiResponse<TrackingEvent>>(this.apiUrl, request);
  }

  update(id: number, request: TrackingEventRequest): Observable<ApiResponse<TrackingEvent>> {
    return this.http.put<ApiResponse<TrackingEvent>>(`${this.apiUrl}/${id}`, request);
  }

  delete(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.apiUrl}/${id}`);
  }
}
