import { Routes } from '@angular/router';
import { LoginComponent } from './auth/login.component';
import { RoleGuard } from './auth/role.guard';
import { AuthGuard } from './auth/auth.guard';
import { AdminDashboardComponent } from './admin/admin-dashboard.component';
import { UserHomeComponent } from './user/user-home.component';
import { UnauthorizedComponent } from './common/unauthorized.component'; // creala per accesso negato

export const routes: Routes = [
  { path: 'login', component: LoginComponent },

  {
    path: 'admin',
    component: AdminDashboardComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'AMMINISTRATORE' },
  },
  {
    path: 'user',
    component: UserHomeComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'UTENTE' },
  },
  { path: 'unauthorized', component: UnauthorizedComponent },
  { path: '', redirectTo: 'login', pathMatch: 'full' },
];
