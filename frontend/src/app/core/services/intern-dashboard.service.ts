import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { DashboardData } from '../models';

@Injectable({ providedIn: 'root' })
export class InternDashboardService {
  private readonly http = inject(HttpClient);

  get() {
    return this.http.get<DashboardData>(`${environment.apiUrl}/intern-dashboard`);
  }
}
