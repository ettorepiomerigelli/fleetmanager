import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { BookingResponse } from './booking-response.model';

@Injectable({
  providedIn: '***REMOVED***'
})
export class BookingService {
  private apiUrl = 'api/bookings';

  constructor(private http: HttpClient) {}

  /**
   * Ottiene tutte le prenotazioni associate a un veicolo specifico.
   */
  getBookingsByVeicolo(targaVeicolo: string): Observable<BookingResponse[]> {
    const requestBody = {
      targa: targaVeicolo,
      idPrenotazione: 999
    };
    return this.http.post<BookingResponse[]>(`${this.apiUrl}/by-veicolo`, requestBody);
  }

  /**
   * ✅ NUOVO METODO: Aggiorna lo stato del pagamento per una prenotazione specifica.
   * Chiama l'endpoint PUT /api/bookings/{idPrenotazione}/payment-status nel backend.
   */
  updatePaymentStatus(idPrenotazione: number, nuovoStato: string): Observable<BookingResponse> {
    const endpoint = `${this.apiUrl}/${idPrenotazione}/payment-status`;

    // Il body deve rispecchiare il PaymentStatusUpdateRequest DTO nel backend: { nuovoStato: "STATO" }
    const requestBody = { nuovoStato: nuovoStato };

    return this.http.put<BookingResponse>(endpoint, requestBody);
  }
}
