import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-unauthorized',
  standalone: true,
  template: `
    <h1>Accesso Negato</h1>
    <p>Non hai i permessi necessari per visualizzare questa pagina.</p>
    <button (click)="goToLogin()">Torna al Login</button>
  `
})
export class UnauthorizedComponent {
  constructor(private router: Router) {}

  goToLogin(): void {
    this.router.navigate(['/login']);
  }
}
