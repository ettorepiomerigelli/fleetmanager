//(Interfaccia che rispecchia il DTO Java)

export interface VeicoloRequestDTO {
  targa: string;
  costruttore: string;
  modello: string;
  categoria: number;
  dataImmatricolazione: string;
  scadenzaAssicurazione: string;
  scadenzaRevisione: string;
  stato: string;
  imageUrl: string;
}


export interface VeicoloResponseDTO {
  targa: string;
  costruttore: string;
  modello: string;
  categoria: number;
  dataImmatricolazione: string;
  scadenzaAssicurazione: string;
  scadenzaRevisione: string;
  stato: string;
  imageUrl: string;
}
