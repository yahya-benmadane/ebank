import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap, catchError, of, map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface User {
  login: string;
  role: string;
  mustChangePassword: boolean;
}

export interface LoginResult {
  success: boolean;
  role?: string;
  mustChangePassword?: boolean;
  message?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'ebank_token';
  private readonly USER_KEY = 'ebank_user';

  private userSignal = signal<User | null>(null);
  private tokenSignal = signal<string | null>(null);

  user = this.userSignal.asReadonly();
  token = this.tokenSignal.asReadonly();
  isAuthenticated = computed(() => !!this.tokenSignal());
  loading = signal(true);

  constructor(
    private http: HttpClient,
    private router: Router
  ) {
    this.loadFromStorage();
  }

  private loadFromStorage(): void {
    const savedToken = localStorage.getItem(this.TOKEN_KEY);
    const savedUser = localStorage.getItem(this.USER_KEY);
    if (savedToken && savedUser) {
      this.tokenSignal.set(savedToken);
      try {
        const parsed = JSON.parse(savedUser);
        this.userSignal.set({ mustChangePassword: false, ...parsed });
      } catch {
        this.userSignal.set(null);
      }
    }
    this.loading.set(false);
  }

  login(login: string, password: string): Observable<LoginResult> {
    return this.http
      .post<{ token: string; login: string; role: string; mustChangePassword?: boolean }>(
        `${environment.apiUrl}/auth/login`,
        { login, password }
      )
      .pipe(
        tap((data) => {
          this.tokenSignal.set(data.token);
          const userData: User = {
            login: data.login,
            role: data.role,
            mustChangePassword: data.mustChangePassword ?? false,
          };
          this.userSignal.set(userData);
          localStorage.setItem(this.TOKEN_KEY, data.token);
          localStorage.setItem(this.USER_KEY, JSON.stringify(userData));
        }),
        map((data) => ({
          success: true as const,
          role: data.role,
          mustChangePassword: data.mustChangePassword ?? false,
        })),
        catchError((err) => {
          if (err?.status === 401) {
            return of({ success: false, message: 'Login ou mot de passe erronés' });
          }
          return of({ success: false, message: 'Erreur de connexion au serveur' });
        })
      );
  }

  logout(): void {
    this.tokenSignal.set(null);
    this.userSignal.set(null);
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.USER_KEY);
    this.router.navigate(['/login']);
  }

  markPasswordChanged(): void {
    const u = this.userSignal();
    if (u) {
      const updated = { ...u, mustChangePassword: false };
      this.userSignal.set(updated);
      localStorage.setItem(this.USER_KEY, JSON.stringify(updated));
    }
  }

  getStoredToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }
}
