import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { FocusSession, FocusStats } from '../models';

@Injectable({ providedIn: 'root' })
export class FocusService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/focus`;

  start(taskId: string) {
    return this.http.post<FocusSession>(`${this.base}/start/${taskId}`, {});
  }

  pause(sessionId: string) {
    return this.http.post<FocusSession>(`${this.base}/${sessionId}/pause`, {});
  }

  resume(sessionId: string) {
    return this.http.post<FocusSession>(`${this.base}/${sessionId}/resume`, {});
  }

  stop(sessionId: string) {
    return this.http.post<FocusSession>(`${this.base}/${sessionId}/stop`, {});
  }

  stats(taskId: string) {
    return this.http.get<FocusStats>(`${this.base}/stats/${taskId}`);
  }
}
