import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../auth/auth.service';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent {
  username$: Observable<string | null>;
  isLoggedIn$: Observable<boolean>;
  menuOpen = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {
    this.username$ = this.authService.getUsername$();
    this.isLoggedIn$ = this.authService.isLoggedIn();
  }

  // Controlla se l'utente loggato è l'amministratore
  // Il ruolo viene ottenuto in modo sincrono dal token decodificato
  isAdministrator(): boolean {
    // Restituisce TRUE se il ruolo è 'amministratore', altrimenti FALSE
    return this.authService.getUserRole() === 'amministratore';
  }

  toggleMenu(): void {
    this.menuOpen = !this.menuOpen;
  }

  logout(): void {
    this.authService.logout();
    this.menuOpen = false;
    this.router.navigate(['/login']);
  }

  goHome(): void {
    const role = this.authService.getUserRole();

    if (!role) {
      this.router.navigate(['/login']);
      return;
    }

    if (role === 'amministratore') {
      this.router.navigate(['/admin']);
    } else {
      this.router.navigate(['/user']);
    }
  }

  goToMyBookings(): void {
    this.menuOpen = false;
    this.router.navigate(['/user/prenotazioni']);
  }
}
