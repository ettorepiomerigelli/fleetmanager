package com.fleetmanager.mapper;


import com.fleetmanager.dto.PrenotazioneRequestDTO;
import com.fleetmanager.dto.PrenotazioneResponseDTO;
import com.fleetmanager.model.Prenotazione;

public class PrenotazioneMapper {

    // Conversione da entity Prenotazione a DTO di risposta
    public static PrenotazioneResponseDTO toResponseDTO(Prenotazione prenotazione) {
        if (prenotazione == null) {
            return null;
        }
        return new PrenotazioneResponseDTO(
                prenotazione.getIdPrenotazione(),
                prenotazione.getUtente().getIdUtente(),
                prenotazione.getDataInizio(),
                prenotazione.getDataFine()
        );
    }

    // Conversione da DTO di richiesta a entity Prenotazione
    public static Prenotazione toEntity(PrenotazioneRequestDTO request) {
        if (request == null) {
            return null;
        }
        Prenotazione prenotazione = new Prenotazione();
        // Setta solo i campi base dal DTO
        prenotazione.setDataInizio(request.getDataInizio());
        prenotazione.setDataFine(request.getDataFine());
        // L’associazione a Utente va gestita nel service usando request.getIdUtente()
        return prenotazione;
    }
}
