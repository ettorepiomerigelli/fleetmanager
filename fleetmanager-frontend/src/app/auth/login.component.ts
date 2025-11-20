import { Component, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { FormsModule } from '@angular/forms';
import { NgIf } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
  imports: [FormsModule, NgIf]
})
export class LoginComponent {
  username = signal('');
  password = signal('');
  email = signal('');

  isLoginMode = signal(true);
  showPassword = signal(false);
  errorMessage = signal('');

  constructor(private authService: AuthService, private router: Router) {}

  toggleMode() {
    this.isLoginMode.set(!this.isLoginMode());
    this.errorMessage.set('');
  }

  togglePasswordVisibility() {
    this.showPassword.set(!this.showPassword());
  }

  onSubmit() {
    this.errorMessage.set('');

    if (this.isLoginMode()) {
      // --- LOGIN ---
      this.authService.login(this.username(), this.password()).subscribe({
        next: () => {
          const role = this.authService.getUserRole();

          if (!role) {
            this.errorMessage.set('Errore nel token di accesso.');
            return;
          }

          const normalizedRole = role.toUpperCase();

          if (normalizedRole === 'AMMINISTRATORE') {
            this.router.navigate(['/admin']);
          }
          else if (normalizedRole === 'PRIVATO' || normalizedRole === 'AZIENDA') {
            this.router.navigate(['/user']);
          }
          else {
            this.router.navigate(['/unauthorized']);
          }
        },
        error: () => {
          this.errorMessage.set('Credenziali errate o server non raggiungibile.');
        }
      });
    } else {
      // --- REGISTRAZIONE (simulata) ---
      this.errorMessage.set('La registrazione non è ancora attiva.');
    }
  }
}
