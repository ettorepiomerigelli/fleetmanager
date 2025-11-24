import { Component, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Observable, of } from 'rxjs';
import { switchMap, tap, catchError, concatMap, finalize } from 'rxjs/operators';
import { VehicleManagementService } from './vehicleManagement.service';
import { ManutenzioneResponseDTO } from './vehicleManagement.model';
import { ManutenzioneRequestDTO } from './vehicleManagement.model';
import { Vehicle, VehicleService } from '../vehicles/vehicle.service';
import { CurrencyPipe, DatePipe, NgClass, NgIf, NgFor } from '@angular/common';
import {FormsModule, NgForm} from '@angular/forms';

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
  ],
  styleUrls: ['vehicleManagementHome.css'],
  standalone: true
})

export class vehicleManagementHome implements OnInit {

  @ViewChild('manutenzioneForm') manutenzioneForm!: NgForm;

  vehicle: Vehicle | undefined = undefined;
  public backendBaseUrl = 'http://localhost:8080';
  maintenances: ManutenzioneResponseDTO[] = [];

  // STATI PRINCIPALI
  loading = true;
  error: string | null = null;
  maintenancesLoadError: string | null = null;

  // STATI E DATI PER IL FORM DI AGGIUNTA MANUTENZIONE
  newManutenzione: ManutenzioneRequestDTO = {
    targa: '',
    dataManutenzione: new Date().toISOString().split('T')[0] as any,
    descrizione: '',
    costo: 1,
  };
  savingMaintenance = false;
  addMaintenanceError: string | null = null;
  addMaintenanceSuccess = false;

  // STATI AGGIUNTI PER CONSISTENZA
  deletingVehicle = false;
  deleteError: string | null = null;
  showDeleteConfirm = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private vehicleService: VehicleService,
    private maintenanceService: VehicleManagementService // Il service che gestisce l'eliminazione manutenzioni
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
          // Inizializza la targa per il form di nuova manutenzione
          this.newManutenzione.targa = vehicle.targa;
        } else {
          this.error = this.error || "Veicolo non trovato nel database.";
        }
      }),
      switchMap(vehicle => {
        if (vehicle && vehicle.targa) {
          return this.maintenanceService.getManutenzioniByVeicolo(vehicle.targa).pipe(
            catchError(err => {
              console.warn("Errore durante il caricamento delle manutenzioni (continuo con veicolo):", err);
              this.maintenancesLoadError = "Impossibile caricare lo storico manutenzioni. Errore di connessione o del server.";
              return of([] as ManutenzioneResponseDTO[]);
            })
          );
        }
        return of([] as ManutenzioneResponseDTO[]);
      })
    ).subscribe({
      next: (maintenances) => {
        this.maintenances = maintenances;
        this.loading = false;
      },
      error: (err) => {
        console.error('Errore grave nel caricamento dei dati del veicolo:', err);
        this.error = 'Errore grave nel caricamento dei dati del veicolo.';
        this.loading = false;
      }
    });
  }

  trackByMaintenanceId(index: number, maintenance: ManutenzioneResponseDTO): number {
    return maintenance.id;
  }

  submitManutenzione(form: NgForm): void {
    if (form.invalid || !this.vehicle) {
      this.addMaintenanceError = 'Dati non validi. Compila tutti i campi richiesti.';
      return;
    }

    this.savingMaintenance = true;
    this.addMaintenanceError = null;
    this.addMaintenanceSuccess = false;

    // Assicurati che la targa sia inclusa prima di inviare
    this.newManutenzione.targa = this.vehicle.targa;
    const targaVeicolo = this.vehicle.targa; // Salva la targa

    this.maintenanceService.addManutenzione(this.newManutenzione).pipe(
      // 1. Successo: Ricarica i dati completi del veicolo (incluso lo stato aggiornato dal backend)
      switchMap(() => {
        // La chiamata a getVehicle è cruciale perché solo lei riporta lo stato aggiornato
        return this.vehicleService.getVehicle(targaVeicolo);
      }),
      // 2. Successo ricaricamento veicolo: Ricarica la lista delle manutenzioni aggiornata
      switchMap(updatedVehicle => {
        if (!updatedVehicle) {
          throw new Error("Veicolo non trovato dopo l'aggiornamento.");
        }
        this.vehicle = updatedVehicle; // Aggiorna l'oggetto Veicolo nel componente!

        return this.maintenanceService.getManutenzioniByVeicolo(targaVeicolo).pipe(
          catchError(err => {
            // Se fallisce il caricamento delle manutenzioni, usiamo una lista vuota ma non blocchiamo
            return of([] as ManutenzioneResponseDTO[]);
          })
        );
      }),
      // 3. Finalizzazione
      finalize(() => {
        this.savingMaintenance = false;
      })
    ).subscribe({
      next: (updatedMaintenances) => {
        // La lista delle manutenzioni è aggiornata
        this.maintenances = updatedMaintenances;

        this.addMaintenanceSuccess = true;

        // Resetta il form e prepara per la prossima aggiunta
        form.resetForm({
          targa: this.vehicle?.targa, // Mantiene la targa
          dataManutenzione: new Date().toISOString().split('T')[0],
          costo: 1, // Imposta un valore iniziale
          descrizione: '',
        });
      },
      error: (err) => {
        console.error('Errore durante l\'aggiunta della manutenzione:', err);
        // Utilizza il messaggio di errore se disponibile, altrimenti un messaggio generico
        this.addMaintenanceError = err.error?.message || 'Impossibile salvare la manutenzione. Controlla il conflitto con le prenotazioni.';
      }
    });
  }

  confirmDelete(): void {
    this.showDeleteConfirm = true;
    this.deleteError = null;
  }

  cancelDelete(): void {
    this.showDeleteConfirm = false;
  }

  /**
   * Elimina prima le manutenzioni associate (azione a cascata),
   * poi il veicolo e infine naviga alla schermata admin.
   */
  deleteVehicle(): void {
    if (!this.vehicle || !this.vehicle.targa) {
      this.deleteError = "Targa del veicolo non disponibile per l'eliminazione.";
      return;
    }

    this.deletingVehicle = true;
    this.deleteError = null;
    const targa = this.vehicle.targa;

    // 1. Elimina tutte le manutenzioni associate.
    this.maintenanceService.deleteManutenzioniByVeicolo(targa).pipe(
      // 2. Se l'eliminazione delle manutenzioni ha successo, procede con l'eliminazione del veicolo.
      concatMap(() => {
        return this.vehicleService.deleteVehicle(targa);
      }),
      // 3. Esegui la pulizia degli stati (sia in caso di successo che di errore)
      finalize(() => {
        this.deletingVehicle = false;
        this.showDeleteConfirm = false;
      })
    ).subscribe({
      next: () => {
        // Reindirizza alla schermata admin/home. Se non è il percorso corretto, dovrai cambiarlo.
        this.router.navigate(['/admin']);
      },
      error: (err) => {
        console.error('Errore durante l\'eliminazione a cascata:', err);
        this.deleteError = err.error?.message || 'Errore di eliminazione finale. Verifica log del server.';
      }
    });
  }
}
