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
    // dati mock per ora; per backend: return this.http.get<Vehicle[]>(this.apiUrl);
    return of([
      { id: 1, name: 'Auto Alfa', type: 'Auto', status: 'Disponibile' },
      { id: 2, name: 'Furgone Beta', type: 'Furgone', status: 'In manutenzione' },
      { id: 3, name: 'Moto Gamma', type: 'Moto', status: 'Prenotata' }
    ]);
  }

  getVehicle(id: number): Observable<Vehicle> {
    return of({
      id,
      name: `Veicolo ${id}`,
      type: 'Tipo X',
      status: 'Disponibile'
    });
    // per backend: return this.http.get<Vehicle>(`${this.apiUrl}/${id}`);
  }
}
