import { Component, OnInit, signal, WritableSignal } from '@angular/core';
import { Vehicle, VehicleService } from '../vehicles/vehicle.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-user-home',
  standalone: true,
  imports: [CommonModule],
  // ⭐ CORREZIONE: Aggiornato per riflettere il nome del file 'userHomeComponent'
  templateUrl: './userHomeComponent.html',
  styleUrls: ['./userHomeComponent.css']
})
export class UserHomeComponent implements OnInit {
  // Signals per veicoli, loading ed error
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
