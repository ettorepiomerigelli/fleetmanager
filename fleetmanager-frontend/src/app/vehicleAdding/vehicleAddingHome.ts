import { Component, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { CommonModule, TitleCasePipe } from '@angular/common';
import { Router } from '@angular/router'; // Importato Router per la navigazione

// Importa il Service e i DTO
import { VehicleAddingService } from './vehicleAdding.service';
import { VeicoloRequestDTO } from './vehicleAdding.model';

@Component({
  selector: 'vehicleAddingHome',
  templateUrl: 'vehicleAddingHome.html',
  styleUrls: ['vehicleAddingHome.css'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, TitleCasePipe]
})
export class VehicleAddingHome {

  // Segnali di stato
  isLoading = signal(false); // Usato per lo stato di submit
  isDragging = signal(false);
  error = signal<string | null>(null);
  successMessage = signal<string | null>(null); // Nuovo segnale per il successo

  // Proprietà per l'upload
  selectedFile: File | null = null;
  selectedFileName: string = '';

  // Iniezione di dipendenze
  private fb = inject(FormBuilder);
  private vehicleAddingService = inject(VehicleAddingService);
  private router = inject(Router);

  // Definizione del form
  vehicleForm: FormGroup;

  // Lista delle categorie
  categories = [
    'auto economy',
    'auto premium',
    'furgone',
    'furgone commerciale'
  ];

  constructor() {
    this.vehicleForm = this.fb.group({
      targa: ['', Validators.required],
      costruttore: ['', Validators.required],
      modello: ['', Validators.required],
      categoria: ['', Validators.required],
      dataImmatricolazione: ['', Validators.required],
      scadenzaAssicurazione: ['', Validators.required],
      scadenzaRevisione: ['', Validators.required],
      stato: [{ value: 'Disponibile', disabled: true }, Validators.required]
    });
  }

  // --- Logica Upload e Drag & Drop ---

  onFileSelected(event: any): void {
    const file: File = event.target.files[0];
    if (file && file.type.startsWith('image/')) {
      this.selectedFile = file;
      this.selectedFileName = file.name;
    } else {
      this.selectedFile = null;
      this.selectedFileName = '';
      if (file) {
        this.error.set("Per favore, seleziona un file immagine valido.");
      }
    }
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(false);

    if (event.dataTransfer && event.dataTransfer.files.length > 0) {
      const file = event.dataTransfer.files[0];
      if (file.type.startsWith('image/')) {
        this.onFileSelected({ target: { files: [file] } });
      } else {
        this.error.set("Per favore, rilascia un file immagine valido.");
      }
    }
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(true);
  }

  onDragLeave(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(false);
  }

  // --- Logica Form e Submit ---

  /**
   * Gestisce l'invio del form e chiama il service con il file.
   */
  onSubmit() {
    if (this.vehicleForm.invalid || !this.selectedFile) {
      this.vehicleForm.markAllAsTouched();
      this.error.set('Per favore, compila tutti i campi obbligatori e carica un file immagine.');
      return;
    }

    // Resetta i messaggi di stato prima di iniziare
    this.error.set(null);
    this.successMessage.set(null);
    this.isLoading.set(true);

    const vehicleData: VeicoloRequestDTO = this.vehicleForm.getRawValue();

    this.vehicleAddingService.addVeicoloAndUploadImage(vehicleData, this.selectedFile).subscribe({
      next: (response) => {

        // Imposta il messaggio di successo
        const message = `Veicolo ${response.modello} (Targa: ${response.targa}) aggiunto con successo!`;
        this.successMessage.set(message);

        // Naviga l'utente alla vista admin/lista veicoli dopo 2 secondi
        setTimeout(() => {
          this.router.navigate(['/admin']);
        }, 2000);

        this.isLoading.set(false);
      },
      error: (err) => {
        console.error('Errore durante l\'aggiunta del veicolo:', err);
        const errorMessage = err.error?.message || err.error?.error || 'Si è verificato un errore durante il salvataggio del veicolo.';
        this.error.set(errorMessage);
        this.isLoading.set(false);
      }
    });
  }

  /**
   * Naviga l'utente alla vista admin/lista veicoli in caso di annullamento.
   */
  onCancel() {
    this.router.navigate(['/admin']);
  }
}
