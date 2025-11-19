import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, tap } from 'rxjs';

interface LoginResponse {
    token: string;
    ruolo: string;
}

@Injectable({
    providedIn: '***REMOVED***'
})
export class AuthService {
    private tokenKey = 'auth_token';
    private ruoloKey = 'auth_ruolo';

    private loggedIn$ = new BehaviorSubject<boolean>(this.hasToken());

    constructor(private http: HttpClient) {}

    login(username: string, password: string): Observable<LoginResponse> {
        return this.http.post<LoginResponse>('/api/auth/login', { username, password }).pipe(
            tap(response => {
                localStorage.setItem(this.tokenKey, response.token);
                localStorage.setItem(this.ruoloKey, response.ruolo);
                this.loggedIn$.next(true);
            })
        );
    }

    logout(): void {
        localStorage.removeItem(this.tokenKey);
        localStorage.removeItem(this.ruoloKey);
        this.loggedIn$.next(false);
    }

    getToken(): string | null {
        return localStorage.getItem(this.tokenKey);
    }

    getRuolo(): string | null {
        return localStorage.getItem(this.ruoloKey);
    }

    isLoggedIn(): Observable<boolean> {
        return this.loggedIn$.asObservable();
    }

    private hasToken(): boolean {
        return !!localStorage.getItem(this.tokenKey);
    }
}
