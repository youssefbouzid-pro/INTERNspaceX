import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatBadgeModule } from '@angular/material/badge';
import { MatMenuModule } from '@angular/material/menu';
import { MatChipsModule } from '@angular/material/chips';
import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService } from '../../core/services/notification.service';
import { WebsocketService } from '../../core/services/websocket.service';
import { Notification } from '../../core/models';

interface NavItem {
  label: string;
  icon: string;
  route: string;
  adminOnly?: boolean;
}

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatBadgeModule,
    MatMenuModule,
    MatChipsModule,
  ],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.scss',
})
export class MainLayoutComponent implements OnInit, OnDestroy {
  private readonly auth = inject(AuthService);
  private readonly notificationService = inject(NotificationService);
  private readonly ws = inject(WebsocketService);
  private readonly breakpoint = inject(BreakpointObserver);

  user = this.auth.currentUser;
  isAdmin = this.auth.isAdmin;
  unreadCount = signal(0);
  notifications = signal<Notification[]>([]);
  sidenavOpened = signal(true);
  isHandset = signal(false);

  navItems: NavItem[] = [
    { label: 'Dashboard', icon: 'dashboard', route: '/dashboard' },
    { label: 'Team Workspace', icon: 'workspaces', route: '/workspace' },
    { label: 'Leaderboard', icon: 'leaderboard', route: '/leaderboard' },
    { label: 'Tasks', icon: 'task_alt', route: '/tasks' },
    { label: 'Teams', icon: 'groups', route: '/teams' },
    { label: 'Notifications', icon: 'notifications_none', route: '/notifications' },
    { label: 'Admin', icon: 'admin_panel_settings', route: '/admin', adminOnly: true },
  ];

  ngOnInit(): void {
    this.breakpoint.observe(Breakpoints.Handset).subscribe((r) => {
      this.isHandset.set(r.matches);
      if (r.matches) this.sidenavOpened.set(false);
    });
    this.refreshNotifications();
    const userId = this.auth.currentUser()?.userId;
    if (userId) {
      try {
        this.ws.subscribe<Notification>(`/topic/notifications/${userId}`, () =>
          this.refreshNotifications()
        );
      } catch {
        /* WebSocket optional — app works without it */
      }
    }
  }

  ngOnDestroy(): void {
    this.ws.disconnect();
  }

  refreshNotifications(): void {
    this.notificationService.list().subscribe((list) => {
      this.notifications.set(list.slice(0, 8));
    });
    this.notificationService.unreadCount().subscribe({
      next: (res) => this.unreadCount.set(res.count),
      error: () => {},
    });
  }

  markRead(n: Notification): void {
    if (!n.read) {
      this.notificationService.markRead(n.id).subscribe(() => this.refreshNotifications());
    }
  }

  logout(): void {
    this.auth.logout();
  }

  visibleNav(): NavItem[] {
    return this.navItems.filter((n) => !n.adminOnly || this.isAdmin());
  }
}
