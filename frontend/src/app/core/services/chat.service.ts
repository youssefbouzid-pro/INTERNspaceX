import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { ChatMessage } from '../models';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private readonly http = inject(HttpClient);

  history(teamId: string) {
    return this.http.get<ChatMessage[]>(`${environment.apiUrl}/chat/${teamId}`);
  }

  send(teamId: string, content: string, fileName?: string) {
    return this.http.post<ChatMessage>(`${environment.apiUrl}/chat`, { teamId, content, fileName });
  }
}
