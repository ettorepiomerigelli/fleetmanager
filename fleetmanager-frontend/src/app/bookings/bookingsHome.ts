import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Observable, of } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { BookingService } from './booking.service';
import { BookingResponse } from './booking-response.model';
import { Vehicle, VehicleService } from '../vehicles/vehicle.service';
import { CurrencyPipe, DatePipe, NgClass, NgIf, NgFor } from '@angular/common';
import { FormsModule } from '@angular/forms'; // ⚠️ Importante per il dropdown!

@Component({
  selector: 'bookingsHome',
  templateUrl: 'bookingsHome.html',
  imports: [
    CurrencyPipe,
    DatePipe,
    NgClass,
    NgIf,
    NgFor,
    FormsModule // ✅ AGGIUNTO FormsModule per [ngModel]
  ],
  styleUrls: ['bookingsHome.css'],
  standalone: true
})
export class bookingsHome implements OnInit {

  vehicle: Vehicle | undefined = undefined;
  public backendBaseUrl = 'http://localhost:8080';
  bookings: BookingResponse[] = [];
  loading = true;
  error: string | null = null;

  // ✅ NUOVO: Opzioni per il dropdown (devono rispecchiare i valori nel tuo DB/Spring Enum)
  paymentStatuses = ['COMPLETATO', 'FALLITO'];

  constructor(
    private route: ActivatedRoute,
    private vehicleService: VehicleService,
    private bookingService: BookingService
  ) {}

  ngOnInit(): void {
    this.route.paramMap.pipe(
      switchMap(params => {
        const targaVeicolo = params.get('targa');
        if (!targaVeicolo) {
          this.error = "Targa veicolo non trovata nell'URL.";
          this.loading = false;
          return of(null as Vehicle | null);
        }
        return this.vehicleService.getVehicle(targaVeicolo);
      }),
      tap(vehicle => {
        if (vehicle) {
          this.vehicle = vehicle;
        } else {
          this.error = this.error || "Veicolo non trovato nel database.";
        }
      }),
      switchMap(vehicle => {
        if (vehicle && vehicle.targa) {
          return this.bookingService.getBookingsByVeicolo(vehicle.targa);
        }
        return of([] as BookingResponse[]);
      })
    ).subscribe({
      next: (bookings) => {
        this.bookings = bookings;
        this.loading = false;
      },
      error: (err) => {
        console.error('Errore durante il caricamento:', err);
        this.error = 'Errore nel caricamento dei dati di gestione o delle prenotazioni.';
        this.loading = false;
      }
    });
  }

  // ✅ NUOVO METODO: Gestisce l'aggiornamento dello stato del pagamento
  updatePaymentStatus(idPrenotazione: number, nuovoStato: string): void {

    // 1. Aggiornamento Optimistic UI
    const bookingToUpdate = this.bookings.find(b => b.idPrenotazione === idPrenotazione);
    if (bookingToUpdate) {
      bookingToUpdate.statoPagamento = nuovoStato;
    }

    // 2. Chiamata al Service
    this.bookingService.updatePaymentStatus(idPrenotazione, nuovoStato).subscribe({
      next: (updatedBooking) => {
        console.log(`Pagamento aggiornato per ID ${idPrenotazione} a ${nuovoStato}`);
      },
      error: (err) => {
        console.error('Errore backend:', err);
        // 3. Rollback in caso di errore
        if (bookingToUpdate) {
          // Se fallisce, prova a ripristinare lo stato precedente (richiede lo stato pre-update)
          // Qui, per semplicità, ricarichiamo i dati o notifichiamo l'utente
          alert('Errore nell\'aggiornamento del pagamento. Il dato potrebbe non essere salvato.');

          // Se vuoi ripristinare il dato:
          // Se la risposta di errore contiene il vecchio stato, usalo. Altrimenti, ricarica.
        }
      }
    });
  }

  trackByBookingId(index: number, booking: BookingResponse): number {
    return booking.idPrenotazione;
  }
}
