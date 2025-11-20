import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Vehicle {
  targa: string;
  costruttore: string;
  modello: string;
  categoria: string;
  stato: string;
  imageUrl?: string; // opzionale, può essere valorizzata dal componente
  prezzoGiornaliero: number;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleService {

  private apiUrl = 'http://localhost:8080/api/vehicles';

  constructor(private http: HttpClient) {}

  getVehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(this.apiUrl);
  }

  getVehicle(id: number): Observable<Vehicle> {
    return this.http.get<Vehicle>(`${this.apiUrl}/${id}`);
  }
}
