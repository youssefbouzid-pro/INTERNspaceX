import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Task, TaskStatus } from '../models';

@Injectable({ providedIn: 'root' })
export class TeamTaskService {
  private readonly http = inject(HttpClient);

  list(teamId: string) {
    return this.http.get<Task[]>(`${environment.apiUrl}/team-tasks`, { params: { teamId } });
  }

  assign(body: {
    title: string;
    description?: string;
    teamId: string;
    assignedToId?: string;
    dueDate?: string;
  }) {
    return this.http.post<Task>(`${environment.apiUrl}/team-tasks`, body);
  }

  updateStatus(id: string, status: TaskStatus) {
    return this.http.patch<Task>(`${environment.apiUrl}/team-tasks/${id}/status`, null, {
      params: { status },
    });
  }

  approve(id: string) {
    return this.http.post<Task>(`${environment.apiUrl}/team-tasks/${id}/approve`, {});
  }
}
