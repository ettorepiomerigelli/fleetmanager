package com.fleetmanager.model;


import jakarta.persistence.*;

import java.util.Date;
import java.util.Objects;

@Entity
public class Prenotazione {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long idPrenotazione;

    private Date dataInizio;
    private Date dataFine;
    private int durata;
    private int totalePrenotazione;

    @ManyToOne
    @JoinColumn(name = "idUtente")
    private Utente utente;

    public Prenotazione(long idPrenotazione, Date dataInizio, Date dataFine, int durata, int totalePrrenotazione, Utente utente) {
        this.idPrenotazione = idPrenotazione;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
        this.durata = durata;
        this.totalePrenotazione = totalePrrenotazione;
        this.utente = utente;
    }

    public Prenotazione() {

    }

    public long getIdPrenotazione() {
        return idPrenotazione;
    }

    public void setIdPrenotazione(long idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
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

    public int getDurata() {
        return durata;
    }

    public void setDurata(int durata) {
        this.durata = durata;
    }

    public int getTotalePrenotazione() {return totalePrenotazione;}

    public void setTotalePrenotazione(int totalePrenotazione) {this.totalePrenotazione = totalePrenotazione;}

    public Utente getUtente() {
        return utente;
    }

    public void setUtente(Utente utente) {
        this.utente = utente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Prenotazione)) return false;
        Prenotazione that = (Prenotazione) o;
        return Objects.equals(this.idPrenotazione, that.idPrenotazione);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPrenotazione);
    }
}
