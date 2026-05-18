import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { ScheduleSuggestion, WeeklyPlan } from '../models';

@Injectable({ providedIn: 'root' })
export class ScheduleService {
  private readonly base = `${environment.apiUrl}/schedule`;

  constructor(private readonly http: HttpClient) {}

  getPlan(weekStart?: string) {
    let params = new HttpParams();
    if (weekStart) params = params.set('weekStart', weekStart);
    return this.http.get<WeeklyPlan>(this.base, { params });
  }

  generate(weekStart?: string) {
    let params = new HttpParams();
    if (weekStart) params = params.set('weekStart', weekStart);
    return this.http.post<WeeklyPlan>(`${this.base}/generate`, null, { params });
  }

  suggestions(weekStart?: string) {
    let params = new HttpParams();
    if (weekStart) params = params.set('weekStart', weekStart);
    return this.http.get<ScheduleSuggestion>(`${this.base}/suggestions`, { params });
  }

  exportPdf(weekStart?: string) {
    let params = new HttpParams();
    if (weekStart) params = params.set('weekStart', weekStart);
    return this.http.get(`${this.base}/export/pdf`, {
      params,
      responseType: 'blob',
    });
  }
}
