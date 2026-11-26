import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Driver } from '../models/driver.model';
import { ApiResponse } from '../models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class DriverService {
  private apiUrl = 'http://localhost:8080/api/drivers';

  constructor(private http: HttpClient) {}

  getAll(search?: string): Observable<ApiResponse<Driver[]>> {
    let params = new HttpParams();
    if (search) {
      params = params.set('search', search);
    }
    return this.http.get<ApiResponse<Driver[]>>(this.apiUrl, { params });
  }

  getAvailable(): Observable<ApiResponse<Driver[]>> {
    return this.http.get<ApiResponse<Driver[]>>(`${this.apiUrl}/available`);
  }

  getById(id: number): Observable<ApiResponse<Driver>> {
    return this.http.get<ApiResponse<Driver>>(`${this.apiUrl}/${id}`);
  }

  create(driver: Driver): Observable<ApiResponse<Driver>> {
    return this.http.post<ApiResponse<Driver>>(this.apiUrl, driver);
  }

  update(id: number, driver: Driver): Observable<ApiResponse<Driver>> {
    return this.http.put<ApiResponse<Driver>>(`${this.apiUrl}/${id}`, driver);
  }

  delete(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.apiUrl}/${id}`);
  }
}
