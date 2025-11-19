import { Component, signal } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from './auth.service';
import {FormsModule} from '@angular/forms';
import {NgIf} from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  templateUrl: './login.component.html',
  imports: [
    FormsModule,
    NgIf
  ],
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  username = signal('');
  password = signal('');
  errorMessage = signal('');

  constructor(private authService: AuthService, private router: Router) {}

  loginUser() {
    this.errorMessage.set('');
    this.authService.login(this.username(), this.password()).subscribe({
      next: (response) => {
        if (response.ruolo === 'AMMINISTRATORE') {
          this.router.navigate(['/admin/dashboard']);
        } else {
          this.router.navigate(['/user/home']);
        }
      },
      error: () => {
        this.errorMessage.set('Username o password errati.');
      }
    });
  }
}
