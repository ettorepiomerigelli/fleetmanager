import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { map } from 'rxjs/operators';

export interface Amministratore {
  id?: number;
  email: string;
  nome?: string;
}

export interface Vehicle {
  targa: string;
  costruttore: string;
  modello: string;
  categoria: string;
  stato: string;
  imageUrl?: string;
  prezzoGiornaliero: number;
  scadenzaAssicurazione: string;
  scadenzaRevisione: string;
  amministratore: Amministratore;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleService {
  private SERVER_BASE_URL = 'http://localhost:8080';
  private API_BASE_URL = `${this.SERVER_BASE_URL}/api`;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private fixImageUrls(vehicles: Vehicle[]): Vehicle[] {
    return vehicles.map(vehicle => {
      if (vehicle.imageUrl && vehicle.imageUrl.startsWith('/images/')) {
        vehicle.imageUrl = `${this.SERVER_BASE_URL}${vehicle.imageUrl}`;
      }
      return vehicle;
    });
  }

  getVehicles(): Observable<Vehicle[]> {
    const role = this.authService.getUserRole();
    let endpoint = '';

    if (role && role.toUpperCase() === 'AMMINISTRATORE') {
      endpoint = `${this.API_BASE_URL}/admin/vehicles`;
    } else {
      endpoint = `${this.API_BASE_URL}/vehicles`;
    }

    return this.http.get<Vehicle[]>(endpoint).pipe(
      map(vehicles => this.fixImageUrls(vehicles))
    );
  }

  getVehicle(targa: string): Observable<Vehicle> {
    const encodedTarga = encodeURIComponent(targa);
    const endpoint = `${this.API_BASE_URL}/${encodedTarga}`;
    return this.http.get<Vehicle>(endpoint).pipe(
      map(vehicle => this.fixImageUrls([vehicle])[0])
    );
  }

  deleteVehicle(targa: string): Observable<void> {
    const endpoint = `${this.API_BASE_URL}/${targa}`;
    return this.http.delete<void>(endpoint);
  }

  deleteVehicleFull(targa: string): Observable<void> {
    const encodedTarga = encodeURIComponent(targa);
    const endpoint = `${this.API_BASE_URL}/vehicles/${encodedTarga}/full-delete`;
    return this.http.delete<void>(endpoint);
  }
}
