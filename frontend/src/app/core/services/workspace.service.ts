import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Workspace } from '../models';

@Injectable({ providedIn: 'root' })
export class WorkspaceService {
  private readonly http = inject(HttpClient);

  mine() {
    return this.http.get<Workspace>(`${environment.apiUrl}/workspaces/me`);
  }

  byTeam(teamId: string) {
    return this.http.get<Workspace>(`${environment.apiUrl}/workspaces/team/${teamId}`);
  }
}
