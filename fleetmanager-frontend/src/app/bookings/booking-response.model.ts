/**
 * Modello di dati per la risposta del backend per una singola prenotazione.
 * Corrisponde a BookingResponseDTO.
 */
export interface BookingResponse {
  idBooking: number;
  targaVeicolo: string;
  idPrenotazione: number;
  statoVeicolo: string; // Es. "BOOKED", "AVAILABLE"
  dataInizioPrenotazione: string; // Usiamo string per le date da API
  dataFinePrenotazione: string;   // Usiamo string per le date da API
  statoPagamento: string;
}
