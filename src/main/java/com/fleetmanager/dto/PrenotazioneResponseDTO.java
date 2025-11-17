package com.fleetmanager.dto;

import java.util.Date;

public class PrenotazioneResponseDTO {
    private Long idPrenotazione;
    private Long idUtente;
    private Date dataInizio;
    private Date dataFine;

    public PrenotazioneResponseDTO() {}

    public PrenotazioneResponseDTO(Long idPrenotazione, Long idUtente, Date dataInizio, Date dataFine) {
        this.idPrenotazione = idPrenotazione;
        this.idUtente = idUtente;
        this.dataInizio = dataInizio;
        this.dataFine = dataFine;
    }

    // Getter e setter

    public Long getIdPrenotazione() {
        return idPrenotazione;
    }

    public void setIdPrenotazione(Long idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
    }

    public Long getIdUtente() {
        return idUtente;
    }

    public void setIdUtente(Long idUtente) {
        this.idUtente = idUtente;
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
}

