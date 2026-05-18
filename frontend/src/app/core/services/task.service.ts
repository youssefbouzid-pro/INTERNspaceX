import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Task, TaskRequest } from '../models';

@Injectable({ providedIn: 'root' })
export class TaskService {
  private readonly base = `${environment.apiUrl}/tasks`;

  constructor(private readonly http: HttpClient) {}

  list() {
    return this.http.get<Task[]>(this.base);
  }

  get(id: string) {
    return this.http.get<Task>(`${this.base}/${id}`);
  }

  create(task: TaskRequest) {
    return this.http.post<Task>(this.base, task);
  }

  update(id: string, task: TaskRequest) {
    return this.http.put<Task>(`${this.base}/${id}`, task);
  }

  delete(id: string) {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  toggle(id: string) {
    return this.http.patch<Task>(`${this.base}/${id}/toggle`, {});
  }
}
