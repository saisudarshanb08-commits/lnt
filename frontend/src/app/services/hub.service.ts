import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Hub } from '../models/hub.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class HubService {
  private apiUrl = 'http://localhost:8080/api/hubs';

  constructor(private http: HttpClient) {}

  getAll(search?: string): Observable<ApiResponse<Hub[]>> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    return this.http.get<ApiResponse<Hub[]>>(this.apiUrl, { params });
  }

  getById(id: number): Observable<ApiResponse<Hub>> {
    return this.http.get<ApiResponse<Hub>>(`${this.apiUrl}/${id}`);
  }

  create(hub: Hub): Observable<ApiResponse<Hub>> {
    return this.http.post<ApiResponse<Hub>>(this.apiUrl, hub);
  }

  update(id: number, hub: Hub): Observable<ApiResponse<Hub>> {
    return this.http.put<ApiResponse<Hub>>(`${this.apiUrl}/${id}`, hub);
  }

  delete(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.apiUrl}/${id}`);
  }
}
