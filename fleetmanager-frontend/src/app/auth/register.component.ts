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
  styleUrls: ['./login.component.css'] // puoi riusare lo stesso CSS del login
})
export class RegisterComponent {
  username = '';
  password = '';
  userType: 'privato' | 'azienda' = 'privato';
  codiceFiscale: string | null = null;
  partitaIva: string | null = null;
  showPassword = false;
  errorMessage: string | null = null;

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
      this.errorMessage = 'Compila tutti i campi obbligatori.';
      return;
    }

    if (this.userType === 'privato' && !this.codiceFiscale) {
      this.errorMessage = 'Inserisci il Codice Fiscale.';
      return;
    }

    if (this.userType === 'azienda' && !this.partitaIva) {
      this.errorMessage = 'Inserisci la Partita IVA.';
      return;
    }

    const req: RegistrationRequest = {
      user: this.username,
      password: this.password,
      userType: this.userType,
      codiceFiscale: this.userType === 'privato' ? this.codiceFiscale : null,
      partitaIva: this.userType === 'azienda' ? this.partitaIva : null
    };

    this.errorMessage = null;
    this.authService.register(req).subscribe({
      next: () => {
        // dopo registrazione, torna alla pagina di login
        this.router.navigate(['/login']);
      },
      error: () => {
        this.errorMessage = 'Errore durante la registrazione.';
      }
    });
  }
}
