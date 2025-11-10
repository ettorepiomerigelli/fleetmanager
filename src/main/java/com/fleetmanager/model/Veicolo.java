package com.fleetmanager.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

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

    public Veicolo(String targa, String costruttore, String modello, String categoria, Date data_immatricolazione, Date scadenza_assicurazione, Date scadenza_revisione) {
        this.targa = targa;
        this.costruttore = costruttore;
        this.modello = modello;
        this.categoria = categoria;
        this.dataImmatricolazione = data_immatricolazione;
        this.scadenzaAssicurazione = scadenza_assicurazione;
        this.scadenzaRevisione = scadenza_revisione;
    }

    public Veicolo() {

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

    public void setDataImmatricolazione(Date data_immatricolazione) {
        this.dataImmatricolazione = data_immatricolazione;
    }

    public Date getScadenzaAssicurazione() {
        return scadenzaAssicurazione;
    }

    public void setScadenzaAssicurazione(Date scadenza_assicurazione) {
        this.scadenzaAssicurazione = scadenza_assicurazione;
    }

    public Date getScadenzaRevisione() {
        return scadenzaRevisione;
    }

    public void setScadenzaRevisione(Date scadenza_revisione) {
        this.scadenzaRevisione = scadenza_revisione;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Veicolo veicolo = (Veicolo) o;
        return veicolo.equals(this);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(targa);
    }
}
