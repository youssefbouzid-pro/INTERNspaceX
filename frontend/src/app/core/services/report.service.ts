import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Report } from '../models';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);

  list(teamId: string) {
    return this.http.get<Report[]>(`${environment.apiUrl}/reports`, { params: { teamId } });
  }

  create(body: { title: string; content?: string; teamId: string; taskId?: string }) {
    return this.http.post<Report>(`${environment.apiUrl}/reports`, body);
  }
}
