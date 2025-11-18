import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';
import { HttpClientModule } from '@angular/common/http';
import { vehiclesRoutes } from './vehicles-routing.module';

@NgModule({
  imports: [
    RouterModule.forChild(vehiclesRoutes),
    HttpClientModule  // << aggiungi questo
  ],
  exports: [RouterModule]
})
export class VehiclesModule {}
