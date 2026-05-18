import { Component, DestroyRef, ElementRef, OnInit, ViewChild, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatChipsModule } from '@angular/material/chips';
import { MatListModule } from '@angular/material/list';
import { Chart, ChartConfiguration } from 'chart.js/auto';
import { AuthService } from '../../core/services/auth.service';
import { InternDashboardService } from '../../core/services/intern-dashboard.service';
import { DashboardRefreshService } from '../../core/services/dashboard-refresh.service';
import { DashboardData } from '../../core/models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    RouterLink,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatChipsModule,
    MatListModule,
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  private readonly internDashboard = inject(InternDashboardService);
  private readonly dashboardRefresh = inject(DashboardRefreshService);
  private readonly destroyRef = inject(DestroyRef);
  readonly auth = inject(AuthService);

  data = signal<DashboardData | null>(null);
  loading = signal(true);

  @ViewChild('taskChart') taskChartRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('scoreChart') scoreChartRef!: ElementRef<HTMLCanvasElement>;

  private taskChart?: Chart;
  private scoreChart?: Chart;

  ngOnInit(): void {
    this.load();
    this.dashboardRefresh.onRefresh
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => this.load());
  }

  load(): void {
    this.loading.set(true);
    this.internDashboard.get().subscribe({
      next: (d) => {
        this.data.set(d);
        this.loading.set(false);
        setTimeout(() => this.renderCharts(), 0);
      },
      error: () => this.loading.set(false),
    });
  }

  private renderCharts(): void {
    const d = this.data();
    if (!d) return;

    if (this.taskChartRef) {
      this.taskChart?.destroy();
      const cfg: ChartConfiguration = {
        type: 'doughnut',
        data: {
          labels: ['Completed', 'Pending'],
          datasets: [{
            data: [d.taskStats['completed'] ?? 0, d.taskStats['pending'] ?? 0],
            backgroundColor: ['#2563eb', '#e2e8f0'],
          }],
        },
        options: { plugins: { legend: { position: 'bottom' } }, maintainAspectRatio: true },
      };
      this.taskChart = new Chart(this.taskChartRef.nativeElement, cfg);
    }

    if (this.scoreChartRef && d.scoreHistory?.length) {
      this.scoreChart?.destroy();
      this.scoreChart = new Chart(this.scoreChartRef.nativeElement, {
        type: 'line',
        data: {
          labels: d.scoreHistory.map((s) => s.week),
          datasets: [{
            label: 'Score',
            data: d.scoreHistory.map((s) => s.score),
            borderColor: '#2563eb',
            tension: 0.3,
          }],
        },
        options: { scales: { y: { beginAtZero: true } }, maintainAspectRatio: true },
      });
    }
  }

  scoreProgress(): number {
    const score = this.data()?.score ?? this.auth.currentUser()?.score ?? 0;
    return Math.min(100, score);
  }
}
