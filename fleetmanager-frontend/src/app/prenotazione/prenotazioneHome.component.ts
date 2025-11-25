import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Vehicle, VehicleService } from '../vehicles/vehicle.service';
import { PrenotazioneService } from './prenotazione.service';
import { PrenotazioneRequestDTO } from './prenotazione.model';
import { CommonModule, DatePipe, NgClass } from '@angular/common';
import { AuthService } from '../auth/auth.service';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

@Component({
  selector: 'app-prenotazione-home',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DatePipe, NgClass],
  templateUrl: './prenotazioneHome.html',
  styleUrls: ['./prenotazioneHome.css']
})
export class PrenotazioneHomeComponent implements OnInit {

  vehicle: Vehicle | null = null;
  loading = false;
  error: string | null = null;
  prenotazioneForm: FormGroup;
  successMessage: string | null = null;
  totale: number = 0;

  constructor(
    private route: ActivatedRoute,
    private vehicleService: VehicleService,
    private prenotazioneService: PrenotazioneService,
    private fb: FormBuilder,
    private authService: AuthService
  ) {
    this.prenotazioneForm = this.fb.group({
      dataInizio: ['', Validators.required],
      dataFine: ['', Validators.required],
      metodoPagamento: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    const targa = this.route.snapshot.paramMap.get('targa');

    if (targa) {
      this.loadVehicleDetails(targa);
    } else {
      this.error = 'Targa veicolo non valida o mancante.';
    }

    // Aggiornamento totale con debounce (evita chiamate premature)
    this.prenotazioneForm.get('dataInizio')?.valueChanges
      .pipe(
        debounceTime(150),
        distinctUntilChanged()
      )
      .subscribe(() => this.aggiornaTotale());

    this.prenotazioneForm.get('dataFine')?.valueChanges
      .pipe(
        debounceTime(150),
        distinctUntilChanged()
      )
      .subscribe(() => this.aggiornaTotale());
  }

  loadVehicleDetails(targa: string): void {
    this.loading = true;
    this.vehicleService.getVehicle(targa).subscribe({
      next: (vehicle) => {
        this.vehicle = vehicle;
        this.loading = false;

        // Se già esistono date, calcolo immediato
        this.aggiornaTotale();
      },
      error: () => {
        this.error = 'Errore nel caricamento dei dettagli del veicolo.';
        this.loading = false;
      }
    });
  }

  aggiornaTotale(): void {
    const dataInizio = this.prenotazioneForm.get('dataInizio')?.value;
    const dataFine   = this.prenotazioneForm.get('dataFine')?.value;

    // Se uno dei due è null/undefined/stringa vuota → NON calcolare
    if (!dataInizio || !dataFine || !this.vehicle) {
      this.totale = 0;
      return;
    }

    // Converti in stringhe YYYY-MM-DD (sempre sicure)
    const inizioStr = new Date(dataInizio).toISOString().split('T')[0];
    const fineStr   = new Date(dataFine).toISOString().split('T')[0];

    this.prenotazioneService
      .calcolaTotalePrenotazione(this.vehicle.targa, inizioStr, fineStr)
      .subscribe({
        next: (importo) => this.totale = importo,
        error: () => this.totale = 0
      });
  }

  submitPrenotazione(): void {
    if (this.prenotazioneForm.invalid || !this.vehicle) {
      this.error = 'Compilare correttamente tutti i campi.';
      return;
    }

    const idUtente = this.authService.getUserId();
    if (!idUtente) {
      this.error = 'Utente non autenticato.';
      return;
    }

    this.error = null;
    this.successMessage = null;

    const prenotazioneData: PrenotazioneRequestDTO = {
      idUtente: idUtente,
      dataInizio: this.prenotazioneForm.value.dataInizio,
      dataFine: this.prenotazioneForm.value.dataFine
    };

    const targa = this.vehicle.targa;

    this.prenotazioneService
      .createPrenotazioneBookingPagamento(
        prenotazioneData,
        targa,
        this.prenotazioneForm.value.metodoPagamento
      )
      .subscribe({
        next: () => {
          // Ricarico il veicolo per aggiornare subito lo stato (Prenotata)
          this.vehicleService.getVehicle(targa).subscribe({
            next: (v) => {
              this.vehicle = v;
              this.successMessage = 'Prenotazione effettuata con successo.';
              this.prenotazioneForm.reset();
              this.totale = 0;
            },
            error: () => {
              this.successMessage = 'Prenotazione effettuata con successo, ma non è stato possibile aggiornare i dati del veicolo.';
            }
          });
        },
        error: () => {
          this.error = 'Errore durante l\'invio della prenotazione.';
        }
      });
  }

}
