import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatCardModule } from '@angular/material/card';
import { TaskService } from '../../core/services/task.service';
import { FocusService } from '../../core/services/focus.service';
import { DashboardRefreshService } from '../../core/services/dashboard-refresh.service';
import { Task, TaskRequest } from '../../core/models';
import { TaskDialogComponent } from './task-dialog/task-dialog.component';
import { formatMinutes, priorityColor } from '../../shared/utils/format';

@Component({
  selector: 'app-tasks',
  standalone: true,
  imports: [
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatDialogModule,
    MatSnackBarModule,
    MatCheckboxModule,
    MatTooltipModule,
    MatCardModule,
  ],
  templateUrl: './tasks.component.html',
  styleUrl: './tasks.component.scss',
})
export class TasksComponent implements OnInit, OnDestroy {
  private readonly taskService = inject(TaskService);
  private readonly focusService = inject(FocusService);
  private readonly dashboardRefresh = inject(DashboardRefreshService);
  private readonly dialog = inject(MatDialog);
  private readonly snack = inject(MatSnackBar);

  tasks = signal<Task[]>([]);
  displayedColumns = ['done', 'title', 'deadline', 'priority', 'duration', 'focus', 'actions'];

  focusTaskId = signal<string | null>(null);
  focusDisplay = signal('00:00:00');
  focusSessionId = signal<string | null>(null);
  focusStatus = signal<string | null>(null);
  focusTotalSeconds = signal(0);

  private focusInterval?: ReturnType<typeof setInterval>;

  formatMinutes = formatMinutes;
  priorityColor = priorityColor;

  ngOnInit(): void {
    this.load();
  }

  ngOnDestroy(): void {
    this.clearFocusTimer();
  }

  load(): void {
    this.taskService.list().subscribe((t) => this.tasks.set(t));
  }

  openDialog(task?: Task): void {
    const ref = this.dialog.open(TaskDialogComponent, {
      width: '520px',
      data: { task },
    });
    ref.afterClosed().subscribe((payload: TaskRequest | undefined) => {
      if (!payload) return;
      const op = task
        ? this.taskService.update(task.id, payload)
        : this.taskService.create(payload);
      op.subscribe({
        next: () => {
          this.snack.open(task ? 'Task updated' : 'Task created', 'OK', { duration: 3000 });
          this.load();
          this.dashboardRefresh.notify();
        },
        error: (e) => this.snack.open(e.error?.error ?? 'Error', 'OK', { duration: 4000 }),
      });
    });
  }

  toggle(task: Task): void {
    this.taskService.toggle(task.id).subscribe(() => {
      this.load();
      this.dashboardRefresh.notify();
    });
  }

  delete(task: Task): void {
    if (!confirm('Delete this task?')) return;
    this.taskService.delete(task.id).subscribe({
      next: () => {
        this.snack.open('Task deleted', 'OK', { duration: 3000 });
        this.load();
        this.dashboardRefresh.notify();
      },
    });
  }

  selectFocus(task: Task): void {
    this.focusTaskId.set(task.id);
    this.refreshFocusStats(task.id);
  }

  startFocus(): void {
    const id = this.focusTaskId();
    if (!id) return;
    this.focusService.start(id).subscribe({
      next: (s) => {
        this.focusSessionId.set(s.id);
        this.focusStatus.set(s.status);
        this.startFocusTimer();
      },
      error: (e) => this.snack.open(e.error?.error ?? 'Cannot start focus', 'OK', { duration: 4000 }),
    });
  }

  pauseFocus(): void {
    const sid = this.focusSessionId();
    if (!sid) return;
    this.focusService.pause(sid).subscribe({
      next: (s) => {
        this.focusStatus.set(s.status);
        this.clearFocusTimer();
        this.refreshFocusStats(this.focusTaskId()!);
      },
    });
  }

  resumeFocus(): void {
    const sid = this.focusSessionId();
    if (!sid) return;
    this.focusService.resume(sid).subscribe({
      next: (s) => {
        this.focusStatus.set(s.status);
        this.startFocusTimer();
      },
    });
  }

  stopFocus(): void {
    const sid = this.focusSessionId();
    if (!sid) return;
    this.focusService.stop(sid).subscribe({
      next: () => {
        this.focusSessionId.set(null);
        this.focusStatus.set(null);
        this.clearFocusTimer();
        this.refreshFocusStats(this.focusTaskId()!);
      },
    });
  }

  private refreshFocusStats(taskId: string): void {
    this.focusService.stats(taskId).subscribe((stats) => {
      this.focusTotalSeconds.set(stats.totalSeconds);
      if (stats.activeSessionId) {
        this.focusSessionId.set(stats.activeSessionId);
        this.focusStatus.set(stats.status ?? null);
        this.focusDisplay.set(this.formatSeconds(stats.sessionSeconds));
        if (stats.status === 'ACTIVE') this.startFocusTimer();
        else this.clearFocusTimer();
      } else {
        this.focusDisplay.set(this.formatSeconds(stats.totalSeconds));
      }
    });
  }

  private startFocusTimer(): void {
    this.clearFocusTimer();
    const taskId = this.focusTaskId();
    if (!taskId) return;
    this.focusInterval = setInterval(() => {
      this.focusService.stats(taskId).subscribe((stats) => {
        this.focusDisplay.set(this.formatSeconds(stats.sessionSeconds));
      });
    }, 1000);
  }

  private clearFocusTimer(): void {
    if (this.focusInterval) {
      clearInterval(this.focusInterval);
      this.focusInterval = undefined;
    }
  }

  formatSeconds(total: number): string {
    const h = Math.floor(total / 3600);
    const m = Math.floor((total % 3600) / 60);
    const s = total % 60;
    return [h, m, s].map((n) => String(n).padStart(2, '0')).join(':');
  }
}
