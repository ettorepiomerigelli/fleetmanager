package com.fleetmanager.mapper;

import com.fleetmanager.dto.UtenteRequestDTO;
import com.fleetmanager.dto.UtenteResponseDTO;
import com.fleetmanager.model.Utente;

public class UtenteMapper {

    // Conversione da entity Utente a DTO di risposta
    public static UtenteResponseDTO toResponseDTO(Utente utente) {
        if (utente == null) {
            return null;
        }
        return new UtenteResponseDTO(
                utente.getIdUtente(),
                utente.getUser(),
                utente.getUserType(),
                utente.getCodiceFiscale(),
                utente.getPartitaIva()
        );
    }

    // Conversione da DTO di richiesta a entity Utente
    public static Utente toEntity(UtenteRequestDTO request) {
        if (request == null) {
            return null;
        }
        Utente utente = new Utente();
        utente.setUser(request.getUser());
        utente.setPassword(request.getPassword());
        utente.setUserType(request.getUserType());
        utente.setCodiceFiscale(request.getCodiceFiscale());
        utente.setPartitaIva(request.getPartitaIva());
        return utente;
    }
}
