import { Injectable, signal, computed } from '@angular/core';
import { environment } from '../../environments/environment';
import { Observable, tap, catchError, of, map } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

export type UserRole = 'helper' | 'manager' | null;

interface LoginResponse {
  token?: string;
  role?: 'helper' | 'manager';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly ROLE_KEY = 'auth_role';
  private readonly USERNAME_KEY = 'auth_username';

  private _isLoggedIn = signal<boolean>(false);
  private _role = signal<UserRole>(null);
  private _username = signal<string>('');

  readonly isLoggedIn = this._isLoggedIn.asReadonly();
  readonly role = this._role.asReadonly();
  readonly username = this._username.asReadonly();
  readonly isManager = computed(() => this._role() === 'manager');

  constructor(
    private http: HttpClient,
    private router: Router,
  ) {
    if (environment.authEnabled) {
      this.restoreSession();
    } else {
      this._isLoggedIn.set(true);
      this._role.set('helper');
      this._username.set('dev-user');
    }
  }

  login(username: string, password: string): Observable<boolean> {
    if (!environment.authEnabled) {
      this._isLoggedIn.set(true);
      this._role.set(username === 'admin' ? 'manager' : 'helper');
      this._username.set(username);
      return of(true);
    }

    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/login`, { username, password })
      .pipe(
        tap((response) => {
          const token = response.token;
          if (token) {
            localStorage.setItem(this.TOKEN_KEY, token);
          }
          const role = response.role ?? (username === 'admin' ? 'manager' : 'helper');
          localStorage.setItem(this.ROLE_KEY, role);
          localStorage.setItem(this.USERNAME_KEY, username);
          this._isLoggedIn.set(true);
          this._role.set(role);
          this._username.set(username);
        }),
        // Errors are passed on so the login modal can show the backend's message
        map(() => true),
      );
  }

  logout(): Observable<boolean> {
    if (!environment.authEnabled) {
      this.clearSession();
      this.redirectIfOnBasket();
      return of(true);
    }

    return this.http.post(`${environment.apiUrl}/logout`, {}, { withCredentials: true }).pipe(
      tap(() => {
        this.clearSession();
        this.redirectIfOnBasket();
      }),
      map(() => true),
      catchError(() => {
        this.clearSession();
        this.redirectIfOnBasket();
        return of(true);
      }),
    );
  }

  getToken(): string | null {
    if (!environment.authEnabled) {
      return 'dev-token';
    }

    return localStorage.getItem(this.TOKEN_KEY);
  }

  private restoreSession(): void {
    const token = localStorage.getItem(this.TOKEN_KEY);
    const role = localStorage.getItem(this.ROLE_KEY) as UserRole;
    const username = localStorage.getItem(this.USERNAME_KEY);
    if (token && role) {
      this._isLoggedIn.set(true);
      this._role.set(role);
      this._username.set(username ?? '');
    }
  }

  private clearSession(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
    localStorage.removeItem(this.USERNAME_KEY);
    this._isLoggedIn.set(false);
    this._role.set(null);
    this._username.set('');
  }

  private redirectIfOnBasket(): void {
    if (this.router.url === '/basket') {
      this.router.navigate(['/']);
    }
  }

  changePassword(username: string, password: string) {
    return this.http.post(
      `${environment.apiUrl}/forgot`,
      {
        username,
        password,
      }
    );
  }
}
