package com.fleetmanager.model;

import jakarta.persistence.*;

import java.util.Date;

@Entity
public class Manutenzione {
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long idManutenzione;

    private Date dataIntervento;
    private String descrizione;
    private int costo;

    @ManyToOne
    @JoinColumn(name = "targa")
    private Veicolo veicolo;

    public Manutenzione(Long idManutenzione, Date dataIntervento, String descrizione, int costo, Veicolo veicolo) {
        this.idManutenzione = idManutenzione;
        this.dataIntervento = dataIntervento;
        this.descrizione = descrizione;
        this.costo = costo;
        this.veicolo = veicolo;
    }

    public Manutenzione() {

    }

    public Long getIdManutenzione() {
        return idManutenzione;
    }

    public void setIdManutenzione(Long idManutenzione) {
        this.idManutenzione = idManutenzione;
    }

    public Date getDataIntervento() {
        return dataIntervento;
    }

    public void setDataIntervento(Date dataIntervento) {
        this.dataIntervento = dataIntervento;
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

    public Veicolo getVeicolo() {
        return veicolo;
    }

    public void setVeicolo(Veicolo veicolo) {
        this.veicolo = veicolo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Manutenzione)) return false;
        Manutenzione that = (Manutenzione) o;
        return java.util.Objects.equals(idManutenzione, that.idManutenzione);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(idManutenzione);
    }

}
