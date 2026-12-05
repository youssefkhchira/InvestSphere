import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, finalize, shareReplay, tap } from 'rxjs';
import { AuthResponse, AuthUser, LoginRequest, RegisterRequest, RegistrationResponse } from './auth.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly accessTokenState = signal<string | null>(null);
  private refreshTokenState: string | null = null;
  private refreshRequest$: Observable<AuthResponse> | null = null;
  readonly currentUser = signal<AuthUser | null>(null);
  readonly isAuthenticated = signal(false);

  constructor(private readonly http: HttpClient) {}
  get accessToken(): string | null { return this.accessTokenState(); }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>('/api/v1/auth/login', request).pipe(tap(response => this.accept(response)));
  }
  register(request: RegisterRequest): Observable<RegistrationResponse> {
    return this.http.post<RegistrationResponse>('/api/v1/auth/register', request);
  }
  refresh(): Observable<AuthResponse> {
    if (!this.refreshTokenState) throw new Error('No refresh token is available');
    if (!this.refreshRequest$) {
      this.refreshRequest$ = this.http.post<AuthResponse>('/api/v1/auth/refresh', { refreshToken: this.refreshTokenState }).pipe(
        tap(response => this.accept(response)),
        finalize(() => { this.refreshRequest$ = null; }),
        shareReplay({ bufferSize: 1, refCount: false })
      );
    }
    return this.refreshRequest$;
  }
  logout(): void {
    const refreshToken = this.refreshTokenState;
    this.clear();
    if (refreshToken) this.http.post<void>('/api/v1/auth/logout', { refreshToken }).subscribe({ error: () => undefined });
  }
  private accept(response: AuthResponse): void {
    this.accessTokenState.set(response.accessToken);
    this.refreshTokenState = response.refreshToken;
    this.currentUser.set(response.user);
    this.isAuthenticated.set(true);
  }
  private clear(): void {
    this.accessTokenState.set(null);
    this.refreshTokenState = null;
    this.currentUser.set(null);
    this.isAuthenticated.set(false);
  }
}
