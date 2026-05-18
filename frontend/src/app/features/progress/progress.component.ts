import { Component, OnInit, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatIconModule } from '@angular/material/icon';
import { DecimalPipe } from '@angular/common';
import { ProgressService } from '../../core/services/progress.service';
import { ProgressStats } from '../../core/models';
import { formatMinutes } from '../../shared/utils/format';
import {MatInputModule} from '@angular/material/input';
import {FormBuilder, FormControl, FormsModule, ReactiveFormsModule} from '@angular/forms';
@Component({
  selector: 'app-progress',
  standalone: true,
  imports: [MatCardModule, MatProgressBarModule, MatIconModule, DecimalPipe],
  templateUrl: './progress.component.html',
  styleUrl: './progress.component.scss',
})
export class ProgressComponent implements OnInit {
  private readonly progressService = inject(ProgressService);

  stats = signal<ProgressStats | null>(null);
  formatMinutes = formatMinutes;

  ngOnInit(): void {
    this.progressService.stats().subscribe((s) => this.stats.set(s));
  }

  capacityPercent(s: ProgressStats): number {
    if (s.weeklyCapacityMinutes === 0) return 0;
    return Math.min(100, (s.weeklyScheduledMinutes / s.weeklyCapacityMinutes) * 100);
  }
}
