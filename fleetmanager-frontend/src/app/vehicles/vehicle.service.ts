import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';

export interface Vehicle {
  id: number;
  name: string;
  type: string;
  status: string;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleService {

  private apiUrl = 'http://localhost:8080/api/vehicles';

  constructor(private http: HttpClient) {}

  getVehicles(): Observable<Vehicle[]> {
    // Dati mock estesi per testare la griglia CSS.
    // Per backend: return this.http.get<Vehicle[]>(this.apiUrl);
    return of([
      { id: 1, name: 'Ford Focus ST', type: 'Auto', status: 'Disponibile' },
      { id: 2, name: 'Iveco Daily 35S', type: 'Furgone', status: 'In manutenzione' },
      { id: 3, name: 'Yamaha MT-07', type: 'Moto', status: 'Prenotata' },
      { id: 4, name: 'Tesla Model 3', type: 'Elettrica', status: 'Disponibile' },
      { id: 5, name: 'Ducati Multistrada', type: 'Moto', status: 'Disponibile' },
      { id: 6, name: 'Fiat Ducato Maxi', type: 'Furgone', status: 'In manutenzione' },
      { id: 7, name: 'Ferrari 488 Pista', type: 'Sportiva', status: 'Prenotata' },
      { id: 8, name: 'Jeep Wrangler', type: 'SUV/4x4', status: 'Disponibile' },
      { id: 9, name: 'Volkswagen Golf 8', type: 'Auto', status: 'Disponibile' },
      { id: 10, name: 'Porsche 911 GT3', type: 'Sportiva', status: 'Prenotata' },
      { id: 11, name: 'Camper Challenger', type: 'Camper', status: 'Disponibile' },
      { id: 12, name: 'Smart Fortwo', type: 'City Car', status: 'Disponibile' }
    ]);
  }

  getVehicle(id: number): Observable<Vehicle> {
    // Implementazione placeholder
    return of({
      id,
      name: `Veicolo ${id}`,
      type: 'Tipo X',
      status: 'Disponibile'
    });
    // per backend: return this.http.get<Vehicle>(`${this.apiUrl}/${id}`);
  }
}
