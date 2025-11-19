import { Injectable, inject } from '@angular/core';
import { Router, ActivatedRouteSnapshot, UrlTree, CanActivateFn } from '@angular/router';
import { AuthService } from './auth.service';

/**
 * RoleGuard verifica che l'utente sia autenticato e che il suo ruolo
 * effettivo (es. 'privato', 'azienda') corrisponda al ruolo logico richiesto
 * dalla rotta (es. 'UTENTE', 'AMMINISTRATORE').
 */
const roleGuardFn: CanActivateFn = (route: ActivatedRouteSnapshot): boolean | UrlTree => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // 1. Check Autenticazione (sincrona)
  if (!authService.isAuthenticated()) {
    return router.createUrlTree(['/login']);
  }

  // 2. Ottiene i ruoli
  const requiredRole = route.data['role'] as string; // Ruolo Logico (es. 'UTENTE')

  // ⭐⭐ CORREZIONE CHIAVE: Uso getUserRole() come definito nel tuo AuthService.ts
  const userRole = authService.getUserRole();        // Ruolo Effettivo dal JWT (es. 'privato')

  if (!userRole) {
    console.warn('RoleGuard: Ruolo utente non trovato nel token JWT.');
    return router.createUrlTree(['/unauthorized']);
  }

  // Normalizziamo il ruolo effettivo a maiuscolo per confronti più semplici
  const normalizedUserRole = userRole.toUpperCase();

  // 3. Logica di Mappatura e Verifica

  // Se la rotta richiede il ruolo logico 'UTENTE'
  if (requiredRole === 'UTENTE') {
    // Permetti l'accesso se il ruolo effettivo è 'PRIVATO' o 'AZIENDA'
    if (normalizedUserRole === 'PRIVATO' || normalizedUserRole === 'AZIENDA') {
      console.log('RoleGuard: Accesso UTENTE consentito per ruolo:', normalizedUserRole);
      return true;
    }
  }
  // Se la rotta richiede il ruolo logico 'AMMINISTRATORE'
  else if (requiredRole === 'AMMINISTRATORE') {
    // Richiede un match esatto
    if (normalizedUserRole === 'AMMINISTRATORE') {
      console.log('RoleGuard: Accesso AMMINISTRATORE consentito.');
      return true;
    }
  }

  // 4. Fallback: Ruolo non corrispondente
  console.warn(`RoleGuard: Accesso negato. Ruolo richiesto: ${requiredRole}, Ruolo utente: ${userRole}`);
  return router.createUrlTree(['/unauthorized']);
};

export const RoleGuard = roleGuardFn;
