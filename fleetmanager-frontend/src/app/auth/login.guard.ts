import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const LoginGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Se NON sei autenticato → puoi andare su /login o /register
  if (!authService.isAuthenticated()) {
    return true;
  }

  // Se sei autenticato → rimanda alla home corretta per ruolo
  const role = authService.getUserRole(); // 'amministratore' | 'privato' | 'azienda' ecc.

  if (role === 'amministratore') {
    router.navigate(['/admin']);
  } else {
    router.navigate(['/user']);
  }
  return false;
};
