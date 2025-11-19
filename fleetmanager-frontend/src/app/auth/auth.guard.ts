import { inject } from '@angular/core';
import { Router, CanActivateFn, UrlTree } from '@angular/router';
import { AuthService } from './auth.service';

/**
 * AuthGuard verifica che l'utente sia autenticato controllando la presenza del token.
 * Questo guard usa il pattern CanActivateFn introdotto in Angular 15+.
 */
const authGuardFn: CanActivateFn = (): boolean | UrlTree => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // ⭐ CORREZIONE: Uso il metodo sincrono isAuthenticated() definito in AuthService.
  if (authService.isAuthenticated()) {
    // Se autenticato (token presente in localStorage), l'accesso è consentito.
    return true;
  } else {
    // Altrimenti, reindirizza alla pagina di login.
    return router.createUrlTree(['/login']);
  }
};

export const AuthGuard = authGuardFn;
