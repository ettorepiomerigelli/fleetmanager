import { Injectable } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const LoginGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Se NON loggato → puoi andare a /login o /register
  if (!authService.isAuthenticated()) {
    return true;
  }

  // Se sei già loggato → rimanda alla home corretta e blocca /login /register
  const role = authService.getUserRole(); // 'amministratore' | 'privato' | 'azienda' | null

  if (role === 'amministratore') {
    router.navigate(['/admin']);
  } else {
    router.navigate(['/user']);
  }
  return false;
};
