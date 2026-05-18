import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Notification } from '../models';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly base = `${environment.apiUrl}/notifications`;

  constructor(private readonly http: HttpClient) {}

  list() {
    return this.http.get<Notification[]>(this.base);
  }

  unreadCount() {
    return this.http.get<{ count: number }>(`${this.base}/unread-count`);
  }

  markRead(id: string) {
    return this.http.patch<Notification>(`${this.base}/${id}/read`, {});
  }

  dailyReminder() {
    return this.http.post<void>(`${this.base}/daily-reminder`, {});
  }
}
