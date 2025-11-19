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
  // Ho lasciato l'URL esplicito come nell'ultima versione, assumendo che tu non stia usando il proxy
  private apiUrl = 'http://localhost:8080/api/auth/login';

  private tokenKey = 'auth_token';
  private ruoloKey = 'auth_ruolo';

  private loggedIn$ = new BehaviorSubject<boolean>(false);

  constructor(
    private http: HttpClient,
    @Inject(PLATFORM_ID) private platformId: Object
  ) {
    if (isPlatformBrowser(this.platformId)) {
      this.loggedIn$.next(this.hasToken());
    }
  }

  // ⭐⭐ METODO DECODIFICA AGGIORNATO (rimosso il log di debug) ⭐⭐
  private decodeToken(token: string): any | null {
    if (!token) return null;
    try {
      // I JWT sono composti da 3 parti separate da punti: Header.Payload.Signature
      const payload = token.split('.')[1];
      // Decodifica Base64 URL Safe e converte in stringa JSON
      const decodedPayload = atob(payload);
      const decodedObject = JSON.parse(decodedPayload);

      // console.log('Decoded JWT Payload (Cerca il Ruolo!):', decodedObject); // LOG Rimosso

      return decodedObject;
    } catch (e) {
      console.error('Errore durante la decodifica del token JWT:', e);
      return null;
    }
  }

  /**
   * Estrae il ruolo dell'utente (userType) dal JWT salvato.
   */
  getUserRole(): string | null {
    if (!isPlatformBrowser(this.platformId)) return null;

    const token = this.getToken();
    if (!token) return null;

    const decoded = this.decodeToken(token);

    // ⭐⭐ CORREZIONE CHIAVE: Legge il campo 'roles', rimuove 'ROLE_' e lo converte in minuscolo.
    if (decoded && decoded.roles) {
      // Esempio: "ROLE_PRIVATO" -> "privato"
      return decoded.roles.replace('ROLE_', '').toLowerCase();
    }

    return null;
  }
  // ⭐⭐ FINE MODIFICA ⭐⭐


  isAuthenticated(): boolean {
    return this.hasToken();
  }

  login(username: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(this.apiUrl, { username, password }).pipe(
      tap(response => {
        if (isPlatformBrowser(this.platformId)) {
          localStorage.setItem(this.tokenKey, response.token);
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
