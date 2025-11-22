package com.fleetmanager.mapper;

import com.fleetmanager.dto.ManutenzioneRequestDTO;
import com.fleetmanager.dto.ManutenzioneResponseDTO;
import com.fleetmanager.model.Manutenzione;
import com.fleetmanager.model.Veicolo; // Importa l'entità Veicolo
import com.fleetmanager.services.VeicoloService; // Importa il servizio Veicolo
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component; // Importa l'annotazione Component

import java.util.NoSuchElementException; // Per la gestione dell'errore

@Component // Rendi la classe un componente Spring
public class ManutenzioneMapper {

    // Iniettiamo il servizio necessario per la lookup del Veicolo
    private final VeicoloService veicoloService;

    @Autowired
    public ManutenzioneMapper(VeicoloService veicoloService) {
        this.veicoloService = veicoloService;
    }

    // Conversione da entity Manutenzione a DTO di risposta (metodo unchanged, ma non statico)
    public ManutenzioneResponseDTO toResponseDTO(Manutenzione manutenzione) {
        if (manutenzione == null) {
            return null;
        }
        // Il campo Veicolo non sarà nullo qui, grazie alla correzione in toEntity
        return new ManutenzioneResponseDTO(
                manutenzione.getIdManutenzione(),
                manutenzione.getVeicolo().getTarga(),
                manutenzione.getDataIntervento(),
                manutenzione.getDescrizione(),
                manutenzione.getCosto()
        );
    }

    // Conversione da DTO di richiesta a entity Manutenzione
    public Manutenzione toEntity(ManutenzioneRequestDTO request) {
        if (request == null) {
            return null;
        }

        // 1. Cerca l'entità Veicolo usando la targa fornita nel DTO
        Veicolo veicolo = veicoloService.findById(request.getTarga())
                .orElseThrow(() -> new NoSuchElementException("Veicolo non trovato con targa: " + request.getTarga()));

        // 2. Mappa i campi
        Manutenzione manutenzione = new Manutenzione();
        manutenzione.setDescrizione(request.getDescrizione());
        manutenzione.setCosto(request.getCosto());
        manutenzione.setDataIntervento(request.getDataManutenzione());

        // 3. ASSOCIA L'ENTITÀ VEICOLO (RISOLVE LA NULLPOINTEREXCEPTION)
        manutenzione.setVeicolo(veicolo);

        return manutenzione;
    }
}