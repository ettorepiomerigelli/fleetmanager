package com.fleetmanager.dto;

import java.util.Date;

public class VeicoloResponseDTO {
    private String targa;
    private String costruttore;
    private String modello;
    private String categoria;
    private Date scadenzaAssicurazione;
    private Date scadenzaRevisione;
    private String stato;
    private String imageUrl;

    public VeicoloResponseDTO() {}

    public VeicoloResponseDTO(String targa, String costruttore, String modello, String categoria, Date scadenzaAssicurazione, Date scadenzaRevisione, String stato, String imageUrl) {
        this.targa = targa;
        this.costruttore = costruttore;
        this.modello = modello;
        this.categoria = categoria;
        this.scadenzaAssicurazione = scadenzaAssicurazione;
        this.scadenzaRevisione = scadenzaRevisione;
        this.stato = stato;
        this.imageUrl = imageUrl;
    }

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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}

