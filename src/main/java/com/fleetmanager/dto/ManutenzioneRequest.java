package com.fleetmanager.dto;


import org.antlr.v4.runtime.misc.NotNull;

import java.util.Date;

public class ManutenzioneRequest {
    @NotNull
    private Long idManutenzione;
    @NotNull
    private String targa;
    @NotNull
    private Date dataManutenzione;
    @NotNull
    private String descrizione;
    @NotNull
    private int costo;

    public Long getIdManutenzione() {
        return idManutenzione;
    }

    public void setIdManutenzione(Long idManutenzione) {
        this.idManutenzione = idManutenzione;
    }

    public String getTarga() {
        return targa;
    }

    public void setTarga(String targa) {
        this.targa = targa;
    }

    public Date getDataManutenzione() {
        return dataManutenzione;
    }

    public void setDataManutenzione(Date dataManutenzione) {
        this.dataManutenzione = dataManutenzione;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public int getCosto() {
        return costo;
    }

    public void setCosto(int costo) {
        this.costo = costo;
    }
}
