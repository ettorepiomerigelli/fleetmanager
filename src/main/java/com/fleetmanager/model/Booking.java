package com.fleetmanager.model;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "targa", nullable = false)
    private Veicolo veicolo;

    @ManyToOne
    @JoinColumn(name = "idPrenotazione", nullable = false)
    private Prenotazione prenotazione;

    public Booking(Long id, Veicolo veicolo, Prenotazione prenotazione) {
        this.id = id;
        this.veicolo = veicolo;
        this.prenotazione = prenotazione;
    }

    public Booking() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Veicolo getVeicolo() {
        return veicolo;
    }

    public void setVeicolo(Veicolo veicolo) {
        this.veicolo = veicolo;
    }

    public Prenotazione getPrenotazione() {
        return prenotazione;
    }

    public void setPrenotazione(Prenotazione prenotazione) {
        this.prenotazione = prenotazione;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking)) return false;
        Booking booking = (Booking) o;
        return Objects.equals(this.id, booking.id);
    }

    @Override
    public int hashCode() {
        return  Objects.hash(id);
    }
}
