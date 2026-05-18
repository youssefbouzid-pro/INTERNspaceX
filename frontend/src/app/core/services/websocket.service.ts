import { Injectable, inject } from '@angular/core';
import { Client } from '@stomp/stompjs';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class WebsocketService {
  private readonly auth = inject(AuthService);
  private client: Client | null = null;

  connect(onConnect?: () => void): void {
    if (this.client?.connected) {
      onConnect?.();
      return;
    }
    const wsBase = environment.apiUrl.replace('/api', '');
    const token = this.auth.token;
    if (!token) return;

    this.client = new Client({
      webSocketFactory: () => {
        // Lazy-load SockJS to avoid breaking app bootstrap (global is not defined)
        const SockJS = (window as unknown as { SockJS?: new (url: string) => WebSocket }).SockJS;
        if (SockJS) {
          return new SockJS(`${wsBase}/ws`) as unknown as WebSocket;
        }
        return new WebSocket(`${wsBase}/ws/websocket`);
      },
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => onConnect?.(),
      onStompError: () => {},
      onWebSocketError: () => {},
    });
    try {
      this.client.activate();
    } catch {
      this.client = null;
    }
  }

  subscribe<T>(destination: string, handler: (body: T) => void): void {
    this.connect(() => {
      this.client?.subscribe(destination, (msg) => {
        try {
          handler(JSON.parse(msg.body) as T);
        } catch {
          /* ignore malformed payloads */
        }
      });
    });
  }

  disconnect(): void {
    try {
      this.client?.deactivate();
    } catch {
      /* ignore */
    }
    this.client = null;
  }
}
