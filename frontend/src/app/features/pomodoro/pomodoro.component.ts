import { Component, OnInit, inject, signal, OnDestroy } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatListModule } from '@angular/material/list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { DatePipe } from '@angular/common';
import { TaskService } from '../../core/services/task.service';
import { PomodoroService } from '../../core/services/pomodoro.service';
import { PomodoroSession, Task } from '../../core/models';

@Component({
  selector: 'app-pomodoro',
  standalone: true,
  imports: [
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatSelectModule,
    MatFormFieldModule,
    MatListModule,
    MatProgressSpinnerModule,
    DatePipe,
  ],
  templateUrl: './pomodoro.component.html',
  styleUrl: './pomodoro.component.scss',
})
export class PomodoroComponent implements OnInit, OnDestroy {
  private readonly pomodoroService = inject(PomodoroService);
  private readonly taskService = inject(TaskService);
  private timerId?: ReturnType<typeof setInterval>;

  tasks = signal<Task[]>([]);
  history = signal<PomodoroSession[]>([]);
  selectedTaskId = signal<string | undefined>(undefined);
  secondsLeft = signal(25 * 60);
  phase = signal<'work' | 'break' | 'idle'>('idle');
  activeSessionId = signal<string | undefined>(undefined);

  ngOnInit(): void {
    this.taskService.list().subscribe((t) => this.tasks.set(t.filter((x) => !x.completed)));
    this.pomodoroService.history().subscribe((h) => this.history.set(h.slice(0, 10)));
  }

  ngOnDestroy(): void {
    this.clearTimer();
  }

  start(): void {
    this.pomodoroService.start(this.selectedTaskId()).subscribe((s) => {
      this.activeSessionId.set(s.id);
      this.phase.set('work');
      this.secondsLeft.set(25 * 60);
      this.runTimer();
    });
  }

  private runTimer(): void {
    this.clearTimer();
    this.timerId = setInterval(() => {
      const left = this.secondsLeft() - 1;
      if (left <= 0) {
        if (this.phase() === 'work') {
          this.phase.set('break');
          this.secondsLeft.set(5 * 60);
        } else {
          this.completeSession();
        }
      } else {
        this.secondsLeft.set(left);
      }
    }, 1000);
  }

  completeSession(): void {
    this.clearTimer();
    const id = this.activeSessionId();
    if (id) {
      this.pomodoroService.complete(id).subscribe(() => {
        this.pomodoroService.history().subscribe((h) => this.history.set(h.slice(0, 10)));
      });
    }
    this.phase.set('idle');
    this.secondsLeft.set(25 * 60);
    this.activeSessionId.set(undefined);
  }

  stop(): void {
    this.clearTimer();
    this.phase.set('idle');
    this.secondsLeft.set(25 * 60);
  }

  formatTime(sec: number): string {
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
  }

  private clearTimer(): void {
    if (this.timerId) clearInterval(this.timerId);
  }
}
