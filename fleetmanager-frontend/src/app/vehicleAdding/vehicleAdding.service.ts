import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { VeicoloRequestDTO, VeicoloResponseDTO } from './vehicleAdding.model';

@Injectable({
  providedIn: '***REMOVED***'
})
export class VehicleAddingService {
  private apiUrl = 'api';

  constructor(private http: HttpClient) {}

  /**
   * Metodo originale per salvare solo i dati (mantenuto in caso serva ancora).
   */
  addVeicolo(requestBody: VeicoloRequestDTO): Observable<VeicoloResponseDTO> {
    const endpoint = `${this.apiUrl}/save-data-only`; // Endpoint modificato per distinguerlo
    return this.http.post<VeicoloResponseDTO>(endpoint, requestBody);
  }

  /**
   * Nuovo metodo per salvare i dati del veicolo INSIEME al file immagine.
   * Utilizza FormData per inviare una richiesta multipart/form-data.
   * * @param requestBody Il DTO contenente i dati del veicolo.
   * @param imageFile Il file immagine da caricare.
   */
  addVeicoloAndUploadImage(requestBody: VeicoloRequestDTO, imageFile: File): Observable<VeicoloResponseDTO> {
    // Questo endpoint dovrà essere implementato nel backend per accettare MultipartFile
    const endpoint = `${this.apiUrl}/save`;

    // 1. Creiamo un oggetto FormData
    const formData = new FormData();

    // 2. Aggiungiamo i dati strutturati (DTO) come una stringa JSON
    // Il backend dovrà deserializzare il campo 'veicolo'
    formData.append('veicolo', JSON.stringify(requestBody));

    // 3. Aggiungiamo il file immagine
    // 'file' sarà il nome del parametro che il tuo backend si aspetta (es. @RequestParam("file") MultipartFile file)
    formData.append('file', imageFile, imageFile.name);

    // Eseguiamo la POST. Angular/HttpClient gestirà automaticamente gli headers (Content-Type: multipart/form-data)
    return this.http.post<VeicoloResponseDTO>(endpoint, formData);
  }
}
