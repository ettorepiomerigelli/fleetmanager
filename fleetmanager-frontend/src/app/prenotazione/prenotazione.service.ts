import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, switchMap, map } from 'rxjs';
import {
  PrenotazioneRequestDTO,
  PrenotazioneResponseDTO,
  BookingRequestDTO,
  BookingResponseDTO
} from './prenotazione.model';

interface PagamentoRequestDTO {
  idPrenotazione: number;
  totale: number;
  dataPagamento: string;     // ISO string
  metodoPagamento: string;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class PrenotazioneService {

  private API_PRENOTAZIONI = 'http://localhost:8080/api/Prenotazioni';
  private API_BOOKINGS = 'http://localhost:8080/api/bookings';
  private API_PAGAMENTI = 'http://localhost:8080/api/pagamenti';

  constructor(private http: HttpClient) {}

  /**
   * 1. Crea Prenotazione
   * 2. Crea Booking collegato
   * 3. Registra Pagamento (con totale reale!)
   */
  createPrenotazioneBookingPagamento(
    prenotazione: PrenotazioneRequestDTO,
    targaVeicolo: string,
    metodoPagamento: string
  ): Observable<BookingResponseDTO> {

    return this.http.post<PrenotazioneResponseDTO>(this.API_PRENOTAZIONI, prenotazione).pipe(

      // 1️⃣ CREA BOOKING
      switchMap(prenotazioneResp => {
        const bookingReq: BookingRequestDTO = {
          targa: targaVeicolo,
          idPrenotazione: prenotazioneResp.idPrenotazione
        };

        return this.http.post<BookingResponseDTO>(this.API_BOOKINGS, bookingReq).pipe(
          map(bookingResp => ({
            bookingResp,
            prenotazioneResp
          }))
        );
      }),

      // 2️⃣ CERCA IL TOTALE REALE
      switchMap(({ bookingResp, prenotazioneResp }) => {
        return this.calcolaTotalePrenotazione(
          targaVeicolo,
          prenotazione.dataInizio,
          prenotazione.dataFine
        ).pipe(
          map(totale => ({
            bookingResp,
            prenotazioneResp,
            totale
          }))
        );
      }),

      // 3️⃣ CREA PAGAMENTO
      switchMap(({ bookingResp, prenotazioneResp, totale }) => {
        const pagamentoReq: PagamentoRequestDTO = {
          idPrenotazione: prenotazioneResp.idPrenotazione,
          totale: Math.round(totale),                          // intero
          dataPagamento: new Date().toISOString().split('T')[0], // 'YYYY-MM-DD'
          metodoPagamento: metodoPagamento.toUpperCase()        // deve essere "CARTA_DI_CREDITO" o "BONIFICO"
        };

        return this.http.post<any>(this.API_PAGAMENTI, pagamentoReq).pipe(
          map(() => bookingResp)
        );
      })
    );
  }

  /**
   * Richiama endpoint Spring
   */
  calcolaTotalePrenotazione(
    targa: string,
    dataInizio: string,
    dataFine: string
  ): Observable<number> {

    const url = `${this.API_PRENOTAZIONI}/calcola-totale`
      + `?targa=${encodeURIComponent(targa)}`
      + `&dataInizio=${encodeURIComponent(dataInizio)}`
      + `&dataFine=${encodeURIComponent(dataFine)}`;

    return this.http.get<number>(url);
  }
}
