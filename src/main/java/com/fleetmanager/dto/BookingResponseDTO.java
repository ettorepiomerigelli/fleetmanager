package com.fleetmanager.dto;

import java.util.Date;

public class BookingResponseDTO {
    private Long idBooking;
    private String targaVeicolo;
    private Long idPrenotazione;
    private String statoVeicolo;  // se rilevante, es. "BOOKED", "AVAILABLE"
    private Date dataInizioPrenotazione;
    private Date dataFinePrenotazione;
    private String statoPagamento;

    public BookingResponseDTO() {}

    public BookingResponseDTO(Long idBooking, String targaVeicolo, Long idPrenotazione,
                              String statoVeicolo, Date dataInizioPrenotazione, Date dataFinePrenotazione, String statoPagamento) {
        this.idBooking = idBooking;
        this.targaVeicolo = targaVeicolo;
        this.idPrenotazione = idPrenotazione;
        this.statoVeicolo = statoVeicolo;
        this.dataInizioPrenotazione = dataInizioPrenotazione;
        this.dataFinePrenotazione = dataFinePrenotazione;
        this.statoPagamento = statoPagamento;
    }

    public Long getIdBooking() {
        return idBooking;
    }

    public void setIdBooking(Long idBooking) {
        this.idBooking = idBooking;
    }

    public String getTargaVeicolo() {
        return targaVeicolo;
    }

    public void setTargaVeicolo(String targaVeicolo) {
        this.targaVeicolo = targaVeicolo;
    }

    public Long getIdPrenotazione() {
        return idPrenotazione;
    }

    public void setIdPrenotazione(Long idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
    }

    public String getStatoVeicolo() {
        return statoVeicolo;
    }

    public void setStatoVeicolo(String statoVeicolo) {
        this.statoVeicolo = statoVeicolo;
    }

    public Date getDataInizioPrenotazione() {
        return dataInizioPrenotazione;
    }

    public void setDataInizioPrenotazione(Date dataInizioPrenotazione) {
        this.dataInizioPrenotazione = dataInizioPrenotazione;
    }

    public Date getDataFinePrenotazione() {
        return dataFinePrenotazione;
    }

    public void setDataFinePrenotazione(Date dataFinePrenotazione) {
        this.dataFinePrenotazione = dataFinePrenotazione;
    }

    public String getStatoPagamento() {
        return statoPagamento;
    }

    public void setStatoPagamento(String statoPagamento) {
        this.statoPagamento = statoPagamento;
    }
}

