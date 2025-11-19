import { Component, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { FormsModule } from '@angular/forms';
import {NgIf, NgClass, NgOptimizedImage} from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
  imports: [FormsModule, NgIf, NgClass, NgOptimizedImage]
})
export class LoginComponent {
  // Dati del form
  username = signal('');
  password = signal('');
  email = signal(''); // Usato solo in registrazione

  // Stati della UI
  isLoginMode = signal(true);
  showPassword = signal(false); // Per l'icona occhio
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

    // Qui gestiresti la distinzione tra Login e Register
    if (this.isLoginMode()) {
      this.authService.login(this.username(), this.password()).subscribe({
        next: (res) => {
          if (res.ruolo === 'AMMINISTRATORE') this.router.navigate(['/admin']);
          else this.router.navigate(['/user']);
        },
        error: () => this.errorMessage.set('Credenziali errate o server non raggiungibile.')
      });
    } else {
      // Logica di registrazione simulata
      console.log('Registrazione:', this.username(), this.email());
      this.errorMessage.set('Funzione di registrazione non ancora attiva nel backend.');
    }
  }
}
