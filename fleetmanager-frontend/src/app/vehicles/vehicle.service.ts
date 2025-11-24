import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { map } from 'rxjs/operators'; // 🆕 Importa l'operatore map

// Interfaccia per l'Amministratore associato (come definito nel backend DTO)
export interface Amministratore {
  id?: number;
  email: string;
  nome?: string;
}

// Interfaccia COMPLETA per un veicolo. Questa struttura viene utilizzata sia
// per i dati pubblici (parziali) che per quelli amministrativi (completi).
// Corrisponde al VeicoloResponseDTO del backend Spring.
export interface Vehicle {
  targa: string;
  costruttore: string;
  modello: string;
  categoria: string;
  stato: string;
  imageUrl?: string;
  prezzoGiornaliero: number;

  // Campi specifici per la gestione Admin
  scadenzaAssicurazione: string;
  scadenzaRevisione: string;

  // Proprietario/gestore (oggetto complesso)
  amministratore: Amministratore;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleService {
  // ⚠️ Definisci l'URL base del server per la correzione delle immagini
  private SERVER_BASE_URL = 'http://localhost:8080';
  private API_BASE_URL = `${this.SERVER_BASE_URL}/api`;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  /**
   * Corregge l'URL dell'immagine aggiungendo il prefisso del server.
   * @param vehicles La lista dei veicoli.
   * @returns La lista dei veicoli con gli imageUrl corretti.
   */
  private fixImageUrls(vehicles: Vehicle[]): Vehicle[] {
    return vehicles.map(vehicle => {
      // Correggi solo se l'imageUrl esiste e inizia con un percorso relativo (es. /images/)
      if (vehicle.imageUrl && vehicle.imageUrl.startsWith('/images/')) {
        vehicle.imageUrl = `${this.SERVER_BASE_URL}${vehicle.imageUrl}`;
      }
      return vehicle;
    });
  }


  /**
   * Recupera la lista dei veicoli, scegliendo l'endpoint in base al ruolo.
   */
  getVehicles(): Observable<Vehicle[]> {
    const role = this.authService.getUserRole();
    let endpoint = '';

    if (role && role.toUpperCase() === 'AMMINISTRATORE') {
      endpoint = `${this.API_BASE_URL}/admin/vehicles`;
    } else {
      endpoint = `${this.API_BASE_URL}/vehicles`;
    }

    console.log(`Chiamata API all'endpoint: ${endpoint} per il ruolo: ${role}`);

    return this.http.get<Vehicle[]>(endpoint).pipe(
      // 🆕 Utilizza l'operatore map per intercettare la risposta e correggerla
      map(vehicles => this.fixImageUrls(vehicles))
    );
  }

  /**
   * Recupera un singolo veicolo tramite la sua targa.
   */
  getVehicle(targa: string): Observable<Vehicle> {
    const endpoint = `${this.API_BASE_URL}/admin/vehicles/${targa}`; // Ho ipotizzato un endpoint admin/vehicles/targa

    return this.http.get<Vehicle>(endpoint).pipe(
      // 🆕 Correzione anche per il singolo veicolo
      map(vehicle => this.fixImageUrls([vehicle])[0])
    );
  }

  deleteVehicle(targa: string): Observable<void> {
    // Presumendo che l'endpoint DELETE sia /api/{targa} come nel tuo VeicoloController
    const endpoint = `${this.API_BASE_URL}/${targa}`;

    // Il backend restituisce ResponseEntity.noContent().build() (204 No Content),
    // che è gestito correttamente da HttpClient, quindi usiamo <void>.
    return this.http.delete<void>(endpoint);
  }
}
