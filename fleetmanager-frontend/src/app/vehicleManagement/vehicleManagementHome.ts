import { Component, OnInit, ViewChild } from '@angular/core'; // Aggiunto ViewChild
import { ActivatedRoute } from '@angular/router';
import { Observable, of } from 'rxjs';
import { switchMap, tap } from 'rxjs/operators';
import { VehicleManagementService } from './vehicleManagement.service';
import { ManutenzioneResponseDTO } from './vehicleManagement.model';
import { ManutenzioneRequestDTO } from './vehicleManagement.model';
import { Vehicle, VehicleService } from '../vehicles/vehicle.service';
import { CurrencyPipe, DatePipe, NgClass, NgIf, NgFor } from '@angular/common';
import {FormsModule, NgForm} from '@angular/forms'; // Aggiunto NgForm

@Component({
  selector: 'vehicleManagementHome',
  templateUrl: 'vehicleManagementHome.html',
  imports: [
    CurrencyPipe,
    DatePipe,
    NgClass,
    NgIf,
    NgFor,
    FormsModule,
    // Devi includere FormsModule o ReactiveFormsModule qui o nel modulo principale
    // se il form è complesso. Assumiamo che NgForm basti per ora (è implicito nel template).
  ],
  styleUrls: ['vehicleManagementHome.css'],
  standalone: true
})

export class vehicleManagementHome implements OnInit {

  @ViewChild('manutenzioneForm') manutenzioneForm!: NgForm; // Riferimento al form HTML

  vehicle: Vehicle | undefined = undefined;
  public backendBaseUrl = 'http://localhost:8080';
  maintenances: ManutenzioneResponseDTO[] = [];

  // STATI PRINCIPALI
  loading = true;
  error: string | null = null;

  // STATI E DATI PER IL FORM DI AGGIUNTA MANUTENZIONE
  newManutenzione: ManutenzioneRequestDTO = {
    targa: '',
    // Imposta la data di default al formato YYYY-MM-DD necessario per l'input type="date"
    dataManutenzione: new Date().toISOString().split('T')[0] as any,
    descrizione: '',
    costo: 1,
  };
  savingMaintenance = false;
  addMaintenanceError: string | null = null;
  addMaintenanceSuccess = false;

  constructor(
    private route: ActivatedRoute,
    private vehicleService: VehicleService,
    private maintenanceService: VehicleManagementService
  ) {}

  ngOnInit(): void {
    // La logica di caricamento esistente è corretta e rimane invariata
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
          return this.maintenanceService.getManutenzioniByVeicolo(vehicle.targa);
        }
        return of([] as ManutenzioneResponseDTO[]);
      })
    ).subscribe({
      next: (maintenances) => {
        this.maintenances = maintenances;
        this.loading = false;
      },
      error: (err) => {
        console.error('Errore durante il caricamento:', err);
        this.error = 'Errore nel caricamento dei dati delle manutenzioni.';
        this.loading = false;
      }
    });
  }

  /**
   * Traccia l'ID per ottimizzare il rendering della tabella.
   */
  trackByMaintenanceId(index: number, maintenance: ManutenzioneResponseDTO): number {
    // Assumendo che ManutenzioneResponseDTO abbia un campo 'idManutenzione'
    return maintenance.id;
  }

  /**
   * Metodo chiamato alla sottomissione del form di aggiunta manutenzione.
   */
  submitManutenzione(form: NgForm): void {
    this.addMaintenanceError = null; // Resetta l'errore
    this.addMaintenanceSuccess = false; // Resetta il successo

    if (form.invalid || !this.vehicle) {
      return;
    }

    // 1. Prepara il corpo della richiesta, aggiungendo la targa del veicolo corrente
    const requestToSend: ManutenzioneRequestDTO = {
      ...this.newManutenzione,
      targa: this.vehicle.targa // Imposta la targa necessaria al DTO Java
    };

    this.savingMaintenance = true; // Imposta lo stato di caricamento del form

    // 2. Chiama il service
    this.maintenanceService.addManutenzione(requestToSend)
      .subscribe({
        next: (savedManutenzione: ManutenzioneResponseDTO) => {
          this.savingMaintenance = false;
          this.addMaintenanceSuccess = true;

          // Aggiorna l'array delle manutenzioni
          this.maintenances = [...this.maintenances, savedManutenzione];

          // Resetta il form
          this.manutenzioneForm.resetForm({
            targa: '',
            dataManutenzione: new Date().toISOString().split('T')[0],
            descrizione: '',
            costo: 0,
          });

          // Nascondi il messaggio di successo dopo 3 secondi
          setTimeout(() => { this.addMaintenanceSuccess = false; }, 3000);
        },
        error: (err) => {
          this.savingMaintenance = false;
          console.error('Errore durante il salvataggio:', err);
          // Tenta di estrarre un messaggio di errore dal backend, altrimenti usa un messaggio generico
          this.addMaintenanceError = err.error?.message || 'Errore di salvataggio. Controllare i campi (data/costo/descrizione).';
        }
      });
  }
}
