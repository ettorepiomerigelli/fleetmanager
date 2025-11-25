export interface PrenotazioneRequestDTO {
  idUtente: number;
  dataInizio: string;   // ISO string (es. 2025-11-25T00:00:00Z)
  dataFine: string;
}

export interface PrenotazioneResponseDTO {
  idPrenotazione: number;
  idUtente: number;
  dataInizio: string;
  dataFine: string;
}

export interface BookingRequestDTO {
  targa: string;
  idPrenotazione: number;
}

export interface BookingResponseDTO {
  idBooking: number;
  targaVeicolo: string;
  idPrenotazione: number;
  statoVeicolo: string;
  dataInizioPrenotazione: string;
  dataFinePrenotazione: string;
  statoPagamento: string;
}
