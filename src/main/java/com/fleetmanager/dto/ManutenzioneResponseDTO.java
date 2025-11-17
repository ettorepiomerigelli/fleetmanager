package com.fleetmanager.dto;

import java.util.Date;

public class ManutenzioneResponseDTO {
    private Long idManutenzione;
    private String targaVeicolo;
    private Date dataManutenzione;
    private String descrizione;
    private int costo;

    public ManutenzioneResponseDTO() {}

    public ManutenzioneResponseDTO(Long idManutenzione, String targaVeicolo, Date dataManutenzione, String descrizione, int costo) {
        this.idManutenzione = idManutenzione;
        this.targaVeicolo = targaVeicolo;
        this.dataManutenzione = dataManutenzione;
        this.descrizione = descrizione;
        this.costo = costo;
    }


    public Long getIdManutenzione() {
        return idManutenzione;
    }

    public void setIdManutenzione(Long idManutenzione) {
        this.idManutenzione = idManutenzione;
    }

    public String getTargaVeicolo() {
        return targaVeicolo;
    }

    public void setTargaVeicolo(String targaVeicolo) {
        this.targaVeicolo = targaVeicolo;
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
