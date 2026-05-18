import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FileType, TeamFile } from '../models';

@Injectable({ providedIn: 'root' })
export class TeamFileService {
  private readonly http = inject(HttpClient);

  list(teamId: string) {
    return this.http.get<TeamFile[]>(`${environment.apiUrl}/teams/${teamId}/files`);
  }

  upload(teamId: string, file: File, type: FileType = 'PROJECT') {
    const form = new FormData();
    form.append('file', file);
    form.append('type', type);
    return this.http.post<TeamFile>(`${environment.apiUrl}/teams/${teamId}/files`, form);
  }

  delete(teamId: string, fileId: string) {
    return this.http.delete<void>(`${environment.apiUrl}/teams/${teamId}/files/${fileId}`);
  }

  /** Download via /api/files/download/{fileId} (team membership verified on server). */
  download(fileId: string, fileName: string): Observable<Blob> {
    return this.http
      .get(`${environment.apiUrl}/files/download/${fileId}`, {
        responseType: 'blob',
      })
      .pipe(tap((blob) => this.triggerBrowserDownload(blob, fileName)));
  }

  downloadUrl(teamId: string, fileId: string) {
    return `${environment.apiUrl}/teams/${teamId}/files/${fileId}/download`;
  }

  private triggerBrowserDownload(blob: Blob, fileName: string): void {
    const url = window.URL.createObjectURL(blob);
    const anchor = document.createElement('a');
    anchor.href = url;
    anchor.download = fileName;
    anchor.click();
    window.URL.revokeObjectURL(url);
  }
}
