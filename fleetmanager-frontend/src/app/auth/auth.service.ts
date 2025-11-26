import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { isPlatformBrowser } from '@angular/common';

export interface LoginResponse {
  token: string;
}

export interface RegistrationRequest {
  user: string;
  password: string;
  userType: 'privato' | 'azienda';
  codiceFiscale: string | null;
  partitaIva: string | null;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class AuthService {
  private apiUrlLogin = 'http://localhost:8080/api/auth/login';
  private apiUrlRegister = 'http://localhost:8080/api/utenti';

  private tokenKey = 'auth_token';

  private loggedIn$ = new BehaviorSubject<boolean>(false);
  private username$ = new BehaviorSubject<string | null>(null);

  constructor(
    private http: HttpClient,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {
    if (isPlatformBrowser(this.platformId)) {
      // Nessun auto-login al reload: si parte sempre come NON loggati
      this.loggedIn$.next(false);
      this.username$.next(null);
    }
  }

  private decodeToken(token: string): any | null {
    if (!token) return null;
    try {
      const payload = token.split('.')[1];
      let base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
      while (base64.length % 4) {
        base64 += '=';
      }

      const decodedPayload = atob(base64);
      return JSON.parse(decodedPayload);
    } catch (e) {
      console.error('Errore durante la decodifica del token JWT:', e);
      return null;
    }
  }

  getUserRole(): string | null {
    if (!isPlatformBrowser(this.platformId)) return null;

    const token = this.getToken();
    if (!token) return null;

    const decoded = this.decodeToken(token);

    if (decoded && decoded.roles && typeof decoded.roles === 'string' && decoded.roles.length > 0) {
      const role: string = decoded.roles;
      return role.replace('ROLE_', '').toLowerCase();
    }

    return null;
  }

  getUsername$(): Observable<string | null> {
    return this.username$.asObservable();
  }

  // Utente considerato autenticato SOLO se ha fatto login in questa sessione
  isAuthenticated(): boolean {
    return this.loggedIn$.getValue();
  }

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(this.apiUrlLogin, { username, password }).pipe(
      tap(response => {
        if (isPlatformBrowser(this.platformId)) {
          localStorage.setItem(this.tokenKey, response.token);
        }
        this.loggedIn$.next(true);

        const decoded = this.decodeToken(response.token);
        if (decoded && decoded.sub) {
          this.username$.next(decoded.sub);
        }
      })
    );
  }

  register(data: RegistrationRequest): Observable<any> {
    return this.http.post(this.apiUrlRegister, data);
  }

  logout(): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem(this.tokenKey);
    }
    this.loggedIn$.next(false);
    this.username$.next(null);
  }

  getToken(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return localStorage.getItem(this.tokenKey);
    }
    return null;
  }

  isLoggedIn(): Observable<boolean> {
    return this.loggedIn$.asObservable();
  }

  getUserId(): number | null {
    if (!isPlatformBrowser(this.platformId)) return null;

    const token = this.getToken();
    if (!token) return null;

    const decoded = this.decodeToken(token);
    if (decoded && decoded.id) {
      return Number(decoded.id);
    }
    return null;
  }

  getUsername(): string | null {
    const token = this.getToken();
    if (!token) return null;
    const payload = this.decodeToken(token);
    return payload?.sub || null;
  }
}
