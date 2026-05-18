import { Component, OnInit, inject, signal } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { FormsModule } from '@angular/forms';
import { LeaderboardService } from '../../core/services/leaderboard.service';
import { TeamService } from '../../core/services/team.service';
import { LeaderboardEntry, Team } from '../../core/models';

@Component({
  selector: 'app-leaderboard',
  standalone: true,
  imports: [MatCardModule, MatTableModule, MatChipsModule, MatFormFieldModule, MatSelectModule, FormsModule],
  templateUrl: './leaderboard.component.html',
  styleUrl: './leaderboard.component.scss',
})
export class LeaderboardComponent implements OnInit {
  private readonly leaderboard = inject(LeaderboardService);
  private readonly teams = inject(TeamService);

  entries = signal<LeaderboardEntry[]>([]);
  teamList = signal<Team[]>([]);
  teamFilter = '';
  columns = ['rank', 'fullName', 'score', 'teamName', 'badge'];

  ngOnInit(): void {
    this.teams.list().subscribe((t) => this.teamList.set(t));
    this.load();
  }

  load(): void {
    this.leaderboard.list(this.teamFilter || undefined).subscribe((e) => this.entries.set(e));
  }
}
