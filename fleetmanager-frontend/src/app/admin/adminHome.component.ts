import { Component, OnInit, signal, WritableSignal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { Vehicle, VehicleService } from '../vehicles/vehicle.service';
import {RouterLink} from '@angular/router';

@Component({
  selector: 'app-admin-home',
  standalone: true,
  imports: [
    CommonModule,
    HttpClientModule,
    RouterLink,
    // Necessario per HttpClient e interceptor
  ],
  templateUrl: './adminHomeComponent.html',
  styleUrls: ['./adminHomeComponent.css']
})
export class AdminHomeComponent implements OnInit {
  vehicles: WritableSignal<Vehicle[]> = signal([]);
  loading: WritableSignal<boolean> = signal(false);
  error: WritableSignal<string> = signal('');

  constructor(private vehicleService: VehicleService) {}

  ngOnInit() {
    this.loadVehicles();
  }

  loadVehicles() {
    this.loading.set(true);
    this.error.set('');

    this.vehicleService.getVehicles().subscribe({
      next: (data) => {
        this.vehicles.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Errore durante il recupero dei veicoli:', err);
        this.error.set('Errore nel caricamento dei veicoli.');
        this.loading.set(false);
      }
    });
  }
}
