import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Shipment, ShipmentRequest, TimelineDTO } from '../models/shipment.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class ShipmentService {
  private apiUrl = 'http://localhost:8080/api/shipments';

  constructor(private http: HttpClient) {}

  getAll(search?: string, status?: string): Observable<ApiResponse<Shipment[]>> {
    let params = new HttpParams();
    if (search) params = params.set('search', search);
    if (status) params = params.set('status', status);
    return this.http.get<ApiResponse<Shipment[]>>(this.apiUrl, { params });
  }

  getById(id: number): Observable<ApiResponse<Shipment>> {
    return this.http.get<ApiResponse<Shipment>>(`${this.apiUrl}/${id}`);
  }

  getByTrackingNumber(trackingNumber: string): Observable<ApiResponse<Shipment>> {
    return this.http.get<ApiResponse<Shipment>>(`${this.apiUrl}/tracking/${trackingNumber}`);
  }

  getTimeline(trackingNumber: string): Observable<ApiResponse<TimelineDTO>> {
    return this.http.get<ApiResponse<TimelineDTO>>(`${this.apiUrl}/${trackingNumber}/timeline`);
  }

  getOverdue(): Observable<ApiResponse<Shipment[]>> {
    return this.http.get<ApiResponse<Shipment[]>>(`${this.apiUrl}/overdue`);
  }

  create(shipment: ShipmentRequest): Observable<ApiResponse<Shipment>> {
    return this.http.post<ApiResponse<Shipment>>(this.apiUrl, shipment);
  }

  update(id: number, shipment: ShipmentRequest): Observable<ApiResponse<Shipment>> {
    return this.http.put<ApiResponse<Shipment>>(`${this.apiUrl}/${id}`, shipment);
  }

  assignDriver(shipmentId: number, driverId: number): Observable<ApiResponse<Shipment>> {
    return this.http.post<ApiResponse<Shipment>>(`${this.apiUrl}/${shipmentId}/assign-driver`, { driverId });
  }

  delete(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.apiUrl}/${id}`);
  }
}
