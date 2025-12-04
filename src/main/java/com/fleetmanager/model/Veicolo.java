package com.fleetmanager.model;

import jakarta.persistence.*;

import java.util.Date;
import java.util.Objects;


@Entity
public class Veicolo {
    @Id
    private String targa;

    private String costruttore;
    private String modello;
    private String categoria;
    private Date dataImmatricolazione;
    private Date scadenzaAssicurazione;
    private Date scadenzaRevisione;
    private String stato;
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "idAmministratore")
    private Amministratore amministratore;

    public Veicolo(String targa, String costruttore, String modello, String categoria, Date dataImmatricolazione, Date scadenzaAssicurazione, Date scadenzaRevisione, String stato, Amministratore amministratore, String imageUrl) {
        this.targa = targa;
        this.costruttore = costruttore;
        this.modello = modello;
        this.categoria = categoria;
        this.dataImmatricolazione = dataImmatricolazione;
        this.scadenzaAssicurazione = scadenzaAssicurazione;
        this.scadenzaRevisione = scadenzaRevisione;
        this.stato = stato;
        this.amministratore = amministratore;
        this.imageUrl = imageUrl;
    }

    public Veicolo() {

    }

    // Getter e Setter per imageUrl
    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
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

    public Date getDataImmatricolazione() {
        return dataImmatricolazione;
    }

    public void setDataImmatricolazione(Date dataImmatricolazione) {
        this.dataImmatricolazione = dataImmatricolazione;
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

    public Amministratore getAmministratore() {
        return amministratore;
    }

    public void setAmministratore(Amministratore amministratore) {
        this.amministratore = amministratore;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Veicolo veicolo = (Veicolo) o;
        return Objects.equals(targa, veicolo.getTarga());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(targa);
    }
}