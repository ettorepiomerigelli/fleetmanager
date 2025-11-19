import { Component, signal } from '@angular/core';
import { Router } from '@angular/router';
// Assicurati che il percorso sia corretto: assumo sia ../auth/auth.service
import { AuthService } from '../auth/auth.service';
import { FormsModule } from '@angular/forms';
import {NgIf, NgClass, NgOptimizedImage} from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
  imports: [FormsModule, NgIf]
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

    if (this.isLoginMode()) {
      // 1. Esegui il login (salva il token)
      this.authService.login(this.username(), this.password()).subscribe({
        next: () => {

          // 2. Ottieni il ruolo decodificandolo dal token salvato
          const role = this.authService.getUserRole();

          if (role) {
            const normalizedRole = role.toUpperCase();

            if (normalizedRole === 'AMMINISTRATORE') {
              // ⭐ CORREZIONE: Naviga verso '/admin'
              this.router.navigate(['/admin']);
            }
              // I ruoli del DB 'privato' e 'azienda' (salvati in minuscolo nel token)
            // vanno alla rotta 'user'
            else if (normalizedRole === 'PRIVATO' || normalizedRole === 'AZIENDA') {
              // ⭐ CORREZIONE: Naviga verso '/user'
              this.router.navigate(['/user']);
            }
            else {
              // Ruolo non riconosciuto
              console.warn('Ruolo non riconosciuto:', role);
              this.router.navigate(['/unauthorized']);
            }
          } else {
            // Token presente, ma ruolo non recuperabile da localStorage
            console.error('Login successo, ma ruolo non trovato nel token.');
            this.router.navigate(['/unauthorized']);
          }
        },
        error: (err) => {
          console.error('Errore di login:', err);
          this.errorMessage.set('Credenziali errate o server non raggiungibile.');
        }
      });
    } else {
      // Logica di registrazione simulata
      console.log('Registrazione:', this.username(), this.email());
      this.errorMessage.set('Funzione di registrazione non ancora attiva nel backend.');
    }
  }
}
