package com.fleetmanager.dto;

import java.util.Date;

public class PagamentoResponseDTO {
    private Long idPagamento;
    private Long idPrenotazione;
    private int totale;
    private Date dataPagamento;
    private String metodoPagamento;

    public PagamentoResponseDTO() {}

    public PagamentoResponseDTO(Long idPagamento, Long idPrenotazione, int totale, Date dataPagamento, String metodoPagamento) {
        this.idPagamento = idPagamento;
        this.idPrenotazione = idPrenotazione;
        this.totale = totale;
        this.dataPagamento = dataPagamento;
        this.metodoPagamento = metodoPagamento;
    }

    public Long getIdPagamento() {
        return idPagamento;
    }

    public void setIdPagamento(Long idPagamento) {
        this.idPagamento = idPagamento;
    }

    public Long getIdPrenotazione() {
        return idPrenotazione;
    }

    public void setIdPrenotazione(Long idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
    }

    public int getTotale() {
        return totale;
    }

    public void setTotale(int totale) {
        this.totale = totale;
    }

    public Date getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(Date dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public String getMetodoPagamento() {
        return metodoPagamento;
    }

    public void setMetodoPagamento(String metodoPagamento) {
        this.metodoPagamento = metodoPagamento;
    }
}

