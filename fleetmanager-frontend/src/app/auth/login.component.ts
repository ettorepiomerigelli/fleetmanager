import { Component, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';
import { FormsModule } from '@angular/forms';
import { NgIf, NgClass } from '@angular/common'; // NgClass aggiunto per lo switch del ruolo

@Component({
  selector: 'app-login',
  standalone: true,
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
  imports: [FormsModule, NgIf, NgClass]
})
export class LoginComponent {
  // Campi di Login e Registrazione (Username corrisponde al campo 'user' nel modello Java)
  username = signal('');
  password = signal('');

  // Campi specifici per la Registrazione
  codiceFiscale = signal('');
  partitaIva = signal('');

  // Tipo di utente (Valori possibili: 'privato' o 'azienda')
  userType = signal<'privato' | 'azienda'>('privato');

  isLoginMode = signal(true);
  showPassword = signal(false);
  errorMessage = signal('');

  constructor(private authService: AuthService, private router: Router) {}

  toggleMode() {
    this.isLoginMode.set(!this.isLoginMode());
    this.errorMessage.set('');
    // Resetta i campi per chiarezza quando si cambia modalità
    this.username.set('');
    this.password.set('');
    this.codiceFiscale.set('');
    this.partitaIva.set('');
    this.userType.set('privato');
  }

  togglePasswordVisibility() {
    this.showPassword.set(!this.showPassword());
  }

  setUserType(type: 'privato' | 'azienda') {
    this.userType.set(type);
    // Azzera i campi fiscali incrociati
    this.codiceFiscale.set('');
    this.partitaIva.set('');
  }

  onSubmit() {
    this.errorMessage.set('');

    if (this.isLoginMode()) {
      // --- LOGICA LOGIN ---
      this.authService.login(this.username(), this.password()).subscribe({
        next: () => {
          const role = this.authService.getUserRole();

          if (!role) {
            this.errorMessage.set('Errore nel token di accesso. Ruolo non trovato.');
            return;
          }

          // Normalizza il ruolo in maiuscolo per il confronto (AMMINISTRATORE, PRIVATO, AZIENDA)
          const normalizedRole = role.toUpperCase();

          if (normalizedRole === 'AMMINISTRATORE') {
            this.router.navigate(['/admin']);
          }
          // I ruoli PRIVATO e AZIENDA vengono reindirizzati alla dashboard utente standard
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
      // --- LOGICA REGISTRAZIONE ---

      const registrationData = {
        user: this.username(),
        password: this.password(),
        userType: this.userType(),
        codiceFiscale: this.userType() === 'privato' ? this.codiceFiscale() : null,
        partitaIva: this.userType() === 'azienda' ? this.partitaIva() : null,
      };

      if (registrationData.userType === 'privato' && !registrationData.codiceFiscale) {
        this.errorMessage.set('Inserisci il Codice Fiscale.');
        return;
      }
      if (registrationData.userType === 'azienda' && !registrationData.partitaIva) {
        this.errorMessage.set('Inserisci la Partita IVA.');
        return;
      }

      this.authService.register(registrationData).subscribe({
        next: () => {
          this.errorMessage.set('✅ Registrazione avvenuta con successo. Accedi ora con le tue credenziali.');
          // Passa alla modalità login dopo il successo
          this.isLoginMode.set(true);
          this.password.set('');
        },
        error: (error) => {
          let message = 'Errore sconosciuto durante la registrazione.';

          if (error.error && typeof error.error === 'string') {
            message = error.error;
          } else if (error.status === 400) {
            message = 'Errore di validazione. Controlla che i dati (Username, CF/PIVA) siano corretti.';
          }

          this.errorMessage.set(`❌ Errore: ${message}`);
        }
      });
    }
  }
}
