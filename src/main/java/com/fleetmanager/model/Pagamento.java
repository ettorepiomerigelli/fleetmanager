package com.fleetmanager.model;

import jakarta.persistence.*;

import java.util.Date;
import java.util.Objects;

@Entity
public class Pagamento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPagamento;

    private int totale;
    private Date dataPagamento;
    private String metodoPagamento;
    private String statoPagamento;

    @OneToOne
    @JoinColumn(name = "idPrenotazione", unique = true, nullable = false)
    private Prenotazione prenotazione;

    public Pagamento(Long idPagamento, int totale, Date dataPagamento, String metodoPagamento, String statoPagamento, Prenotazione prenotazione) {
        this.idPagamento = idPagamento;
        this.totale = totale;
        this.dataPagamento = dataPagamento;
        this.metodoPagamento = metodoPagamento;
        this.statoPagamento = statoPagamento;
        this.prenotazione = prenotazione;
    }

    public Pagamento() {

    }

    public Long getIdPagamento() {
        return idPagamento;
    }

    public void setIdPagamento(Long idPagamento) {
        this.idPagamento = idPagamento;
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

    public String getStatoPagamento() {
        return statoPagamento;
    }

    public void setStatoPagamento(String statoPagamento) {
        this.statoPagamento = statoPagamento;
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
        if (!(o instanceof Pagamento)) return false;
        Pagamento pagamento = (Pagamento) o;
        return Objects.equals(this.idPagamento, pagamento.idPagamento);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idPagamento);
    }
}
