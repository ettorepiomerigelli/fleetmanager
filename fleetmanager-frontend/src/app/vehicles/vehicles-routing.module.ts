import { Routes } from '@angular/router';
import { VehicleListComponent } from './vehicle-list/vehicle-list.component';
import { VehicleDetailComponent } from './vehicle-detail/vehicle-detail.component';

export const vehiclesRoutes: Routes = [
  { path: '', component: VehicleListComponent },
  { path: ':id', component: VehicleDetailComponent }
];
