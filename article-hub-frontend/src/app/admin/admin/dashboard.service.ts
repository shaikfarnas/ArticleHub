import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private apiUrl = 'http://localhost:8080/api/dashboard'; // Adjust as needed

  constructor(private http: HttpClient) {}

  getCounts(): Observable<{ users: number; categories: number; articles: number }> {
    return this.http.get<{ users: number; categories: number; articles: number }>(`${this.apiUrl}/counts`);
  }
}
