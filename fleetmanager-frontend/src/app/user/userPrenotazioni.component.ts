import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe, CurrencyPipe, NgIf, NgFor } from '@angular/common';
import { UserPrenotazioniService, PrenotazioneConPagamento } from './userPrenotazioni.service';

@Component({
  selector: 'app-user-prenotazioni',
  standalone: true,
  imports: [CommonModule, NgIf, NgFor, DatePipe, CurrencyPipe],
  templateUrl: './userPrenotazioni.html',
  styleUrls: ['./userPrenotazioni.css']
})
export class UserPrenotazioniComponent implements OnInit {
  bookings: PrenotazioneConPagamento[] = [];
  loading = true;
  error: string | null = null;

  constructor(private userPrenotazioniService: UserPrenotazioniService) {}

  ngOnInit(): void {
    this.userPrenotazioniService.getMyBookingsWithPayments().subscribe({
      next: res => {
        this.bookings = res;
        this.loading = false;
      },
      error: () => {
        this.error = 'Errore nel caricamento delle prenotazioni.';
        this.loading = false;
      }
    });
  }

  getStatoPagamento(row: PrenotazioneConPagamento): string {
    return row.statoPagamentoBooking || 'Non disponibile';
  }

  getTotalePagamento(row: PrenotazioneConPagamento): number | null {
    return row.pagamento?.totale ?? null;
  }
}
