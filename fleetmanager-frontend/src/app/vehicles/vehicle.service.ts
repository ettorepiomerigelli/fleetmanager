import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';

export interface Vehicle {
  id: number;
  name: string;
  type: string;
  status: string;
  imageUrl: string; // ✨ NUOVO: Campo richiesto per l'URL dell'immagine del veicolo
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleService {

  // URL del backend che punta al controller dei veicoli
  private apiUrl = 'http://localhost:8080/api/vehicles';

  constructor(private http: HttpClient) {}

  getVehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(this.apiUrl);
  }

  getVehicle(id: number): Observable<Vehicle> {
    // Abilitata la chiamata HTTP per il singolo veicolo
    return this.http.get<Vehicle>(`${this.apiUrl}/${id}`);
  }
}
