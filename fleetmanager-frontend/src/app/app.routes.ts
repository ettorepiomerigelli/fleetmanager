import { Routes } from '@angular/router';
import { LoginComponent } from './auth/login.component';
import { RoleGuard } from './auth/role.guard';
import { AuthGuard } from './auth/auth.guard';
import { AdminHomeComponent } from './admin/adminHome.component';
import { UserHomeComponent } from './user/userHomeComponent';
import { UnauthorizedComponent } from './common/unauthorized.component';
import { bookingsHome } from './bookings/bookingsHome';
import { VehicleAddingHome } from './vehicleAdding/vehicleAddingHome';
import {vehicleManagementHome} from './vehicleManagement/vehicleManagementHome';
import {PrenotazioneHomeComponent} from './prenotazione/prenotazioneHome.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: 'admin',
    component: AdminHomeComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'AMMINISTRATORE' },
  },
  {
    path: 'user',
    component: UserHomeComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'UTENTE' },
  },

  {
    path: 'prenotazioni/:targa',
    component: bookingsHome,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'AMMINISTRATORE' },
  },

  {
    path: 'prenotazioni-user/:targa',
    component: PrenotazioneHomeComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'UTENTE' },
  },

  {
    path: 'manutenzioni/:targa',
    component: vehicleManagementHome,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'AMMINISTRATORE' },
  },

  {
    path: 'add-veicolo',
    component: VehicleAddingHome, // Utilizza lo stesso componente che contiene la logica del form
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'AMMINISTRATORE' },
  },

  { path: 'unauthorized', component: UnauthorizedComponent },
  { path: '', redirectTo: 'login', pathMatch: 'full' },
];
