import { Injectable, Inject, PLATFORM_ID } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { isPlatformBrowser } from '@angular/common';

export interface LoginResponse {
  token: string;
  ruolo: string;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth/login';

  private tokenKey = 'auth_token';
  private ruoloKey = 'auth_ruolo';

  private loggedIn$ = new BehaviorSubject<boolean>(false); // Inizializza a false per sicurezza

  constructor(
    private http: HttpClient,
    @Inject(PLATFORM_ID) private platformId: Object // Serve per capire se siamo nel browser
  ) {
    // Controlliamo il token solo se siamo nel browser (non sul server)
    if (isPlatformBrowser(this.platformId)) {
      this.loggedIn$.next(this.hasToken());
    }
  }

  login(username: string, password: string): Observable<LoginResponse> {
    // Usa l'URL completo definito sopra
    return this.http.post<LoginResponse>(this.apiUrl, { username, password }).pipe(
      tap(response => {
        if (isPlatformBrowser(this.platformId)) {
          localStorage.setItem(this.tokenKey, response.token);
          localStorage.setItem(this.ruoloKey, response.ruolo);
        }
        this.loggedIn$.next(true);
      })
    );
  }

  logout(): void {
    if (isPlatformBrowser(this.platformId)) {
      localStorage.removeItem(this.tokenKey);
      localStorage.removeItem(this.ruoloKey);
    }
    this.loggedIn$.next(false);
  }

  getToken(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return localStorage.getItem(this.tokenKey);
    }
    return null;
  }

  getRuolo(): string | null {
    if (isPlatformBrowser(this.platformId)) {
      return localStorage.getItem(this.ruoloKey);
    }
    return null;
  }

  isLoggedIn(): Observable<boolean> {
    return this.loggedIn$.asObservable();
  }

  private hasToken(): boolean {
    if (isPlatformBrowser(this.platformId)) {
      return !!localStorage.getItem(this.tokenKey);
    }
    return false;
  }
}
