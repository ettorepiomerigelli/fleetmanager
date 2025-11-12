package com.fleetmanager.dto;

import org.antlr.v4.runtime.misc.NotNull;

public class BookingRequest {
    @NotNull
    private String targa;
    @NotNull
    private Long idPrenotazione;

    public String getTarga() {
        return targa;
    }

    public void setTarga(String targa) {
        this.targa = targa;
    }

    public Long getIdPrenotazione() {
        return idPrenotazione;
    }

    public void setIdPrenotazione(Long idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
    }
}
