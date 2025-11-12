package com.fleetmanager.dto;

import org.antlr.v4.runtime.misc.NotNull;

import java.util.Date;


public class VeicoloRequest {
    @NotNull
    private String targa;
    @NotNull
    private String costruttore;
    @NotNull
    private String modello;
    @NotNull
    private String categoria;
    @NotNull
    private Date scadenzaAssicurazione;
    @NotNull
    private Date scadenzaRevisione;
    @NotNull
    private String stato;

    public String getTarga() {
        return targa;
    }

    public void setTarga(String targa) {
        this.targa = targa;
    }

    public String getCostruttore() {
        return costruttore;
    }

    public void setCostruttore(String costruttore) {
        this.costruttore = costruttore;
    }

    public String getModello() {
        return modello;
    }

    public void setModello(String modello) {
        this.modello = modello;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Date getScadenzaAssicurazione() {
        return scadenzaAssicurazione;
    }

    public void setScadenzaAssicurazione(Date scadenzaAssicurazione) {
        this.scadenzaAssicurazione = scadenzaAssicurazione;
    }

    public Date getScadenzaRevisione() {
        return scadenzaRevisione;
    }

    public void setScadenzaRevisione(Date scadenzaRevisione) {
        this.scadenzaRevisione = scadenzaRevisione;
    }

    public String getStato() {
        return stato;
    }

    public void setStato(String stato) {
        this.stato = stato;
    }
}
