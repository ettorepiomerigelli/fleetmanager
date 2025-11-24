package com.fleetmanager.mapper;


import com.fleetmanager.dto.VeicoloListDTO;
import com.fleetmanager.dto.VeicoloRequestDTO;
import com.fleetmanager.dto.VeicoloResponseDTO;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.services.BookingService;

public class VeicoloMapper {

    private static BookingService bookingService;

    // Conversione da entity Veicolo a DTO di risposta
    public static VeicoloResponseDTO toResponseDTO(Veicolo veicolo) {
        if (veicolo == null) {
            return null;
        }
        return new VeicoloResponseDTO(
                veicolo.getTarga(),
                veicolo.getCostruttore(),
                veicolo.getModello(),
                veicolo.getCategoria(),
                veicolo.getScadenzaAssicurazione(),
                veicolo.getScadenzaRevisione(),
                veicolo.getStato(),
                veicolo.getImageUrl()
        );
    }

    // Conversione da DTO di richiesta a entity Veicolo
    public static Veicolo toEntity(VeicoloRequestDTO request) {
        if (request == null) {
            return null;
        }
        Veicolo veicolo = new Veicolo();
        veicolo.setTarga(request.getTarga());
        veicolo.setCostruttore(request.getCostruttore());
        veicolo.setModello(request.getModello());
        veicolo.setCategoria(request.getCategoria());

        veicolo.setDataImmatricolazione(request.getDataImmatricolazione());

        veicolo.setScadenzaAssicurazione(request.getScadenzaAssicurazione());
        veicolo.setScadenzaRevisione(request.getScadenzaRevisione());
        veicolo.setStato(request.getStato());
        veicolo.setImageUrl(request.getImageUrl());
        return veicolo;
    }

    public static VeicoloListDTO toListDTO(Veicolo veicolo, BookingService bookingService) {
        if (veicolo == null) return null;
        double prezzo = bookingService.getTariffaGiornaliera(veicolo.getCategoria());
        String baseUrl = "http://localhost:8080"; // URL di backend
        String publicImageUrl = baseUrl + veicolo.getImageUrl();
        return new VeicoloListDTO(
                veicolo.getTarga(),
                veicolo.getCostruttore(),
                veicolo.getModello(),
                veicolo.getCategoria(),
                veicolo.getStato(),
                publicImageUrl,
                prezzo
        );
    }
}