import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../auth/auth.service';
import { VehicleService, Vehicle } from '../vehicles/vehicle.service';
import { Observable, forkJoin, of } from 'rxjs';
import { switchMap, map, catchError } from 'rxjs/operators';

// DTO come PrenotazioneResponseDTO
export interface PrenotazioneDTO {
  idPrenotazione: number;
  idUtente: number;
  dataInizio: string;
  dataFine: string;
}

// DTO come BookingResponseDTO
export interface BookingDTO {
  idBooking: number;
  targaVeicolo: string;
  idPrenotazione: number;
  statoVeicolo: string;
  dataInizioPrenotazione: string;
  dataFinePrenotazione: string;
  statoPagamento: string;
}

// DTO come PagamentoResponseDTO (senza statoPagamento)
export interface PagamentoDTO {
  idPagamento: number;
  idPrenotazione: number;
  totale: number;
  dataPagamento: string;
  metodoPagamento: string;
}

// DTO combinato per la tabella
export interface PrenotazioneConPagamento {
  idPrenotazione: number;
  targa: string;
  costruttore: string;
  modello: string;
  dataInizio: string;
  dataFine: string;
  durata: number;
  totalePrenotazione: number;
  statoPagamentoBooking: string;
  pagamento?: PagamentoDTO | null;
}

@Injectable({
  providedIn: '***REMOVED***'
})
export class UserPrenotazioniService {

  private SERVER_BASE_URL = 'http://localhost:8080';
  private API_BASE_URL = `${this.SERVER_BASE_URL}/api`;

  constructor(
    private http: HttpClient,
    private authService: AuthService,
    private vehicleService: VehicleService
  ) {}

  // Prenotazioni per utente loggato
  private getPrenotazioniByUser(user: string): Observable<PrenotazioneDTO[]> {
    const url = `${this.API_BASE_URL}/Prenotazioni/by-userUtente/${encodeURIComponent(user)}`;
    return this.http.get<PrenotazioneDTO[]>(url);
  }

  // Booking per idPrenotazione
  private getBookingByPrenotazione(idPrenotazione: number): Observable<BookingDTO> {
    const url = `${this.API_BASE_URL}/bookings/by-prenotazione/${idPrenotazione}`;
    return this.http.get<BookingDTO>(url);
  }

  // Pagamento per idPrenotazione
  private getPagamentoByPrenotazione(idPrenotazione: number): Observable<PagamentoDTO | null> {
    const url = `${this.API_BASE_URL}/pagamenti/by-prenotazione/${idPrenotazione}`;
    return this.http.post<PagamentoDTO>(url, {}).pipe(
      catchError(() => of(null))
    );
  }

  // Veicolo per targa: usa VehicleService
  private getVehicleByTarga(targa: string): Observable<Vehicle | null> {
    return this.vehicleService.getVehicle(targa).pipe(
      catchError(() => of(null))
    );
  }

  // Calcolo durata in giorni includendo gli estremi
  private calcolaDurata(dataInizio: string, dataFine: string): number {
    const start = new Date(dataInizio);
    const end = new Date(dataFine);
    const diff = end.getTime() - start.getTime();
    const giorni = Math.round(diff / (1000 * 60 * 60 * 24));
    return giorni + 1;
  }

  /**
   * Prenotazioni dell'utente loggato arricchite con
   * veicolo (costruttore/modello) e pagamento.
   */
  getMyBookingsWithPayments(): Observable<PrenotazioneConPagamento[]> {
    const username = this.authService.getUsername();

    if (!username) {
      return of([]);
    }

    return this.getPrenotazioniByUser(username).pipe(
      switchMap(prenotazioni => {
        if (!prenotazioni.length) {
          return of([]);
        }

        const richieste = prenotazioni.map(pren =>
          // 1. per ogni prenotazione prendo il booking
          this.getBookingByPrenotazione(pren.idPrenotazione).pipe(
            switchMap(booking =>
              // 2. in parallelo prendo pagamento e veicolo (targa dal booking)
              forkJoin({
                pagamento: this.getPagamentoByPrenotazione(pren.idPrenotazione),
                veicolo: this.getVehicleByTarga(booking.targaVeicolo)
              }).pipe(
                // 3. combino tutti i dati in un oggetto unico
                map(({ pagamento, veicolo }) => ({
                  idPrenotazione: pren.idPrenotazione,
                  targa: booking.targaVeicolo,
                  costruttore: veicolo?.costruttore || 'N/D',
                  modello: veicolo?.modello || 'N/D',
                  dataInizio: pren.dataInizio,
                  dataFine: pren.dataFine,
                  durata: this.calcolaDurata(pren.dataInizio, pren.dataFine),
                  // al momento PrenotazioneResponseDTO non ha totalePrenotazione → 0
                  totalePrenotazione: 0,
                  statoPagamentoBooking: booking.statoPagamento,
                  pagamento
                }))
              )
            )
          )
        );

        return forkJoin(richieste);
      })
    );
  }
}
