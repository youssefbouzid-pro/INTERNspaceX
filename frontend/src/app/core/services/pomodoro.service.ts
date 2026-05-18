import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { PomodoroSession } from '../models';

@Injectable({ providedIn: 'root' })
export class PomodoroService {
  private readonly base = `${environment.apiUrl}/pomodoro`;

  constructor(private readonly http: HttpClient) {}

  start(taskId?: string) {
    return this.http.post<PomodoroSession>(`${this.base}/start`, { taskId });
  }

  complete(id: string) {
    return this.http.post<PomodoroSession>(`${this.base}/${id}/complete`, {});
  }

  history() {
    return this.http.get<PomodoroSession[]>(`${this.base}/history`);
  }
}
