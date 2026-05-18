import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { AuthResponse, Role } from '../models';

const TOKEN_KEY = 'weekflow_token';
const USER_KEY = 'weekflow_user';

export interface StoredUser {
  userId: string;
  email: string;
  fullName: string;
  role: Role;
  score: number;
  teamLeader: boolean;
  teamId?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly currentUserSignal = signal<StoredUser | null>(this.loadUser());

  readonly currentUser = this.currentUserSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.currentUserSignal());
  readonly isAdmin = computed(() => this.currentUserSignal()?.role === 'ADMIN');
  readonly isEngineer = computed(() => this.currentUserSignal()?.role === 'ENGINEER');

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router
  ) {}

  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  login(email: string, password: string) {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/login`, { email, password })
      .pipe(tap((res) => this.persistSession(res)));
  }

  register(data: {
    email: string;
    password: string;
    fullName: string;
    role?: Role;
  }) {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/register`, data)
      .pipe(tap((res) => this.persistSession(res)));
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.currentUserSignal.set(null);
    this.router.navigate(['/login']);
  }

  private persistSession(res: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, res.token);
    const user: StoredUser = {
      userId: res.userId,
      email: res.email,
      fullName: res.fullName,
      role: res.role,
      score: res.score ?? 0,
      teamLeader: res.teamLeader ?? false,
      teamId: res.teamId,
    };
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    this.currentUserSignal.set(user);
  }

  private loadUser(): StoredUser | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      const parsed = JSON.parse(raw) as Partial<StoredUser>;
      if (!parsed.userId || !parsed.email) return null;
      return {
        userId: parsed.userId,
        email: parsed.email,
        fullName: parsed.fullName ?? '',
        role: parsed.role ?? 'STUDENT',
        score: parsed.score ?? 0,
        teamLeader: parsed.teamLeader ?? false,
        teamId: parsed.teamId,
      };
    } catch {
      localStorage.removeItem(USER_KEY);
      localStorage.removeItem(TOKEN_KEY);
      return null;
    }
  }
}
