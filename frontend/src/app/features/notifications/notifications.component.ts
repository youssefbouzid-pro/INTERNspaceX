import { Component, OnInit, inject, signal } from '@angular/core';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { DatePipe } from '@angular/common';
import { NotificationService } from '../../core/services/notification.service';
import { Notification } from '../../core/models';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [MatListModule, MatIconModule, MatButtonModule, MatChipsModule, DatePipe],
  templateUrl: './notifications.component.html',
  styleUrl: './notifications.component.scss',
})
export class NotificationsComponent implements OnInit {
  private readonly notificationService = inject(NotificationService);

  notifications = signal<Notification[]>([]);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.notificationService.list().subscribe((n) => this.notifications.set(n));
  }

  markRead(n: Notification): void {
    if (n.read) return;
    this.notificationService.markRead(n.id).subscribe(() => this.load());
  }

  dailyReminder(): void {
    this.notificationService.dailyReminder().subscribe(() => this.load());
  }

  icon(type: string): string {
    switch (type) {
      case 'OVERDUE':
        return 'error';
      case 'DEADLINE_APPROACHING':
        return 'schedule';
      case 'DAILY_REMINDER':
        return 'notifications_active';
      default:
        return 'info';
    }
  }
}
