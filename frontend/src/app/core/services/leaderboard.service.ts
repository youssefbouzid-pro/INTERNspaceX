import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { LeaderboardEntry } from '../models';

@Injectable({ providedIn: 'root' })
export class LeaderboardService {
  private readonly http = inject(HttpClient);

  list(teamId?: string) {
    if (teamId) {
      return this.http.get<LeaderboardEntry[]>(`${environment.apiUrl}/leaderboard`, {
        params: { teamId },
      });
    }
    return this.http.get<LeaderboardEntry[]>(`${environment.apiUrl}/leaderboard`);
  }
}
