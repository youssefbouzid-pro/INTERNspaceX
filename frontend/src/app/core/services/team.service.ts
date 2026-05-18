import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Team, User } from '../models';

@Injectable({ providedIn: 'root' })
export class TeamService {
  private readonly base = `${environment.apiUrl}/teams`;

  constructor(private readonly http: HttpClient) {}

  list() {
    return this.http.get<Team[]>(this.base);
  }

  create(name: string, memberEmails: string[]) {
    return this.http.post<Team>(this.base, { name, memberEmails });
  }

  members(teamId: string) {
    return this.http.get<User[]>(`${this.base}/${teamId}/members`);
  }
}
