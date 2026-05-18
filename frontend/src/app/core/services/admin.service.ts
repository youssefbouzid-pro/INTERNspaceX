import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { AdminTeamRequest, AdminUserRequest, Role, Team, User } from '../models';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/admin`;

  users(search?: string, role?: Role) {
    const params: Record<string, string> = {};
    if (search) params['search'] = search;
    if (role) params['role'] = role;
    return this.http.get<User[]>(`${this.base}/users`, { params });
  }

  createUser(body: AdminUserRequest) {
    return this.http.post<User>(`${this.base}/users`, body);
  }

  updateUser(id: string, body: AdminUserRequest) {
    return this.http.put<User>(`${this.base}/users/${id}`, body);
  }

  deleteUser(id: string) {
    return this.http.delete<void>(`${this.base}/users/${id}`);
  }

  assignTeam(userId: string, teamId: string, leader = false) {
    return this.http.post<void>(`${this.base}/users/${userId}/team/${teamId}`, null, {
      params: { leader: String(leader) },
    });
  }

  teams() {
    return this.http.get<Team[]>(`${this.base}/teams`);
  }

  createTeam(body: AdminTeamRequest) {
    return this.http.post<Team>(`${this.base}/teams`, body);
  }

  updateTeam(id: string, body: AdminTeamRequest) {
    return this.http.put<Team>(`${this.base}/teams/${id}`, body);
  }

  deleteTeam(id: string) {
    return this.http.delete<void>(`${this.base}/teams/${id}`);
  }

  setLeader(teamId: string, userId: string) {
    return this.http.post<void>(`${this.base}/teams/${teamId}/leader/${userId}`, {});
  }

  removeMember(teamId: string, userId: string) {
    return this.http.delete<void>(`${this.base}/teams/${teamId}/members/${userId}`);
  }

  dashboard() {
    return this.http.get<Record<string, number>>(`${this.base}/dashboard`);
  }
}
