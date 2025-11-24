import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ManutenzioneRequestDTO } from './vehicleManagement.model';
import { ManutenzioneResponseDTO } from './vehicleManagement.model';

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleManagementService {
  private apiUrl = 'api/manutenzioni';

  constructor(private http: HttpClient) {}

  /**
   * Ottiene tutte le manutenzioni associate a un veicolo specifico.
   */
  getManutenzioniByVeicolo(targaVeicolo: string): Observable<ManutenzioneResponseDTO[]> {
    return this.http.get<ManutenzioneResponseDTO[]>(`${this.apiUrl}/by-veicolo/${targaVeicolo}`);
  }

  /**
   * ✅ NUOVO METODO: Aggiunge una manutenzione al veicolo
   * Chiama l'endpoint PUT /api/manutenzioni/salva nel backend
   */
  addManutenzione(requestBody: ManutenzioneRequestDTO): Observable<ManutenzioneResponseDTO> {
    const endpoint = `${this.apiUrl}/salva`
    return this.http.post<ManutenzioneResponseDTO>(endpoint, requestBody);
  }

  deleteManutenzioniByVeicolo(targaVeicolo: string): Observable<void> {
    // Chiama il nuovo endpoint DELETE /api/manutenzioni/by-veicolo/{targa}
    return this.http.delete<void>(`${this.apiUrl}/by-veicolo/${targaVeicolo}`);
  }

}
