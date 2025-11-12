package com.fleetmanager.dto;

import org.antlr.v4.runtime.misc.NotNull;

import java.util.Date;

public class PrenotazioneRequest {
    @NotNull
    private Long idUtente;
    @NotNull
    private Date  dataInizio;
    @NotNull
    private Date dataFine;

    public Long getIdUtente() {
        return idUtente;
    }

    public void setIdUtente(Long idUtente) {
        this.idUtente = idUtente;
    }

    public Date getDataInizio() {
        return dataInizio;
    }

    public void setDataInizio(Date dataInizio) {
        this.dataInizio = dataInizio;
    }

    public Date getDataFine() {
        return dataFine;
    }

    public void setDataFine(Date dataFine) {
        this.dataFine = dataFine;
    }
}
