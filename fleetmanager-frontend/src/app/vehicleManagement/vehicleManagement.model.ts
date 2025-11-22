// manutenzione.model.ts (Interfaccia che rispecchia il DTO Java)

export interface ManutenzioneRequestDTO {
  targa: string;
  dataManutenzione: string;
  descrizione: string;
  costo: number;
}

// Assicurati di definire anche la Response DTO se necessario:
export interface ManutenzioneResponseDTO {
  id: number;
  targa: string;
  dataManutenzione: string;
  descrizione: string;
  costo: number;
}
