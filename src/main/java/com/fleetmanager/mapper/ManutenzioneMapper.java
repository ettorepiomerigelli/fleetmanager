package com.fleetmanager.mapper;

import com.fleetmanager.dto.ManutenzioneRequestDTO;
import com.fleetmanager.dto.ManutenzioneResponseDTO;
import com.fleetmanager.model.Manutenzione;

public class ManutenzioneMapper {

    // Conversione da entity Manutenzione a DTO di risposta
    public static ManutenzioneResponseDTO toResponseDTO(Manutenzione manutenzione) {
        if (manutenzione == null) {
            return null;
        }
        return new ManutenzioneResponseDTO(
                manutenzione.getIdManutenzione(),
                manutenzione.getVeicolo().getTarga(),
                manutenzione.getDataIntervento(),
                manutenzione.getDescrizione(),
                manutenzione.getCosto()
        );
    }

    // Conversione da DTO di richiesta a entity Manutenzione
    public static Manutenzione toEntity(ManutenzioneRequestDTO request) {
        if (request == null) {
            return null;
        }
        Manutenzione manutenzione = new Manutenzione();
        manutenzione.setDescrizione(request.getDescrizione());
        manutenzione.setCosto(request.getCosto());
        manutenzione.setDataIntervento(request.getDataManutenzione());
        return manutenzione;
    }
}

