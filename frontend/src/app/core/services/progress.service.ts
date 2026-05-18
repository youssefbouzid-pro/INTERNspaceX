import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { ProgressStats } from '../models';

@Injectable({ providedIn: 'root' })
export class ProgressService {
  constructor(private readonly http: HttpClient) {}

  stats() {
    return this.http.get<ProgressStats>(`${environment.apiUrl}/progress`);
  }
}
