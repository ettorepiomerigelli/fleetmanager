import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../auth/auth.service';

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
  costruttore: string; // Campo mantenuto/aggiunto
  modello: string;
  categoria: string;
  stato: string; // Campo mantenuto/aggiunto
  imageUrl?: string; // Campo opzionale mantenuto/aggiunto
  prezzoGiornaliero: number;

  // Campi specifici per la gestione Admin (presenti nel VeicoloResponseDTO)
  scadenzaAssicurazione: string;
  scadenzaRevisione: string;

  // Proprietario/gestore (oggetto complesso)
  amministratore: Amministratore;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleService {
  // L'URL base senza l'ultima parte (vehicles o admin/vehicles)
  private baseUrl = 'http://localhost:8080/api';

  constructor(
    private http: HttpClient,
    // L'AuthService è necessario per recuperare il ruolo dell'utente loggato
    private authService: AuthService
  ) {}

  /**
   * Recupera la lista dei veicoli, scegliendo l'endpoint in base al ruolo.
   * L'HTTP Interceptor aggiunge il JWT.
   */
  getVehicles(): Observable<Vehicle[]> {
    const role = this.authService.getUserRole();
    let endpoint = '';

    if (role && role.toUpperCase() === 'AMMINISTRATORE') {
      // Chiama l'endpoint sicuro: il backend filtra per email e restituisce il DTO completo.
      endpoint = `${this.baseUrl}/admin/vehicles`;
    } else {
      // Chiama l'endpoint pubblico: per utenti normali o non loggati.
      // Restituisce VeicoloListDTO (un sottoinsieme di campi di Vehicle).
      endpoint = `${this.baseUrl}/vehicles`;
    }

    console.log(`Chiamata API all'endpoint: ${endpoint} per il ruolo: ${role}`);

    return this.http.get<Vehicle[]>(endpoint);
  }

  /**
   * Recupera un singolo veicolo tramite la sua targa.
   * Il backend usa la targa come path variable: /api/{targa}
   */
  getVehicle(targa: string): Observable<Vehicle> {
    // Assumiamo che la rotta per il singolo veicolo sia /api/{targa}
    return this.http.get<Vehicle>(`${this.baseUrl}/${targa}`);
  }
}
