//(Interfaccia che rispecchia il DTO Java)

export interface ManutenzioneRequestDTO {
  targa: string;
  dataManutenzione: string;
  descrizione: string;
  costo: number;
}


export interface ManutenzioneResponseDTO {
  id: number;
  targa: string;
  dataManutenzione: string;
  descrizione: string;
  costo: number;
}
