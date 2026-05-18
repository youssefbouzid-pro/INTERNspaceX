import { Component, OnInit, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ScheduleService } from '../../core/services/schedule.service';
import { DayPlan, WeeklyPlan } from '../../core/models';
import { formatMinutes, mondayOfWeek } from '../../shared/utils/format';

@Component({
  selector: 'app-calendar',
  standalone: true,
  imports: [
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatSnackBarModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './calendar.component.html',
  styleUrl: './calendar.component.scss',
})
export class CalendarComponent implements OnInit {
  private readonly scheduleService = inject(ScheduleService);
  private readonly snack = inject(MatSnackBar);

  plan = signal<WeeklyPlan | null>(null);
  loading = signal(false);
  weekStart = signal(mondayOfWeek());
  formatMinutes = formatMinutes;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.scheduleService.getPlan(this.weekStart()).subscribe({
      next: (p) => {
        this.plan.set(p);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  generate(): void {
    this.loading.set(true);
    this.scheduleService.generate(this.weekStart()).subscribe({
      next: (p) => {
        this.plan.set(p);
        this.loading.set(false);
        this.snack.open('Weekly plan generated', 'OK', { duration: 3000 });
      },
      error: () => this.loading.set(false),
    });
  }

  exportPdf(): void {
    this.scheduleService.exportPdf(this.weekStart()).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'weekflow-report.pdf';
        a.click();
        URL.revokeObjectURL(url);
      },
    });
  }

  shiftWeek(delta: number): void {
    const d = new Date(this.weekStart());
    d.setDate(d.getDate() + delta * 7);
    this.weekStart.set(d.toISOString().slice(0, 10));
    this.load();
  }

  dayClass(day: DayPlan): string {
    return day.overloaded ? 'day-card overloaded' : 'day-card';
  }
}
