import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService, RegistrationRequest } from './auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './register.component.html',
  styleUrls: ['./login.component.css'] // riusiamo lo stesso CSS del login
})
export class RegisterComponent {
  username = '';
  password = '';
  userType: 'privato' | 'azienda' = 'privato';
  codiceFiscale: string | null = null;
  partitaIva: string | null = null;
  showPassword = false;

  // Messaggi dinamici
  message: string | null = null;
  messageType: 'success' | 'danger' = 'danger';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }

  setUserType(type: 'privato' | 'azienda'): void {
    this.userType = type;
    // reset campi non usati
    if (type === 'privato') {
      this.partitaIva = null;
    } else {
      this.codiceFiscale = null;
    }
  }

  onSubmitRegister(): void {
    if (!this.username || !this.password) {
      this.showMessage('Compila tutti i campi obbligatori.', 'danger');
      return;
    }

    if (this.userType === 'privato' && !this.codiceFiscale) {
      this.showMessage('Inserisci il Codice Fiscale.', 'danger');
      return;
    }

    if (this.userType === 'azienda' && !this.partitaIva) {
      this.showMessage('Inserisci la Partita IVA.', 'danger');
      return;
    }

    const req: RegistrationRequest = {
      user: this.username,
      password: this.password,
      userType: this.userType,
      codiceFiscale: this.userType === 'privato' ? this.codiceFiscale : null,
      partitaIva: this.userType === 'azienda' ? this.partitaIva : null
    };

    this.message = null;

    this.authService.register(req).subscribe({
      next: () => {
        this.showMessage('Registrazione avvenuta con successo!', 'success');
        // dopo 3 secondi, reindirizza alla login
        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 3000);
      },
      error: () => {
        this.showMessage('Errore durante la registrazione.', 'danger');
      }
    });
  }

  private showMessage(msg: string, type: 'success' | 'danger') {
    this.message = msg;
    this.messageType = type;

    if (type === 'success') {
      setTimeout(() => {
        this.message = null;
      }, 3000);
    }
  }
}
