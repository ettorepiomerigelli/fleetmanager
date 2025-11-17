package com.fleetmanager.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Date;

public class PagamentoRequestDTO {

    @NotNull(message = "L'id della prenotazione è obbligatorio")
    private Long idPrenotazione;

    @Min(value = 1, message = "Il totale deve essere almeno 1")
    private int totale;

    @NotNull(message = "La data del pagamento è obbligatoria")
    private Date dataPagamento;

    @NotBlank(message = "Il metodo di pagamento è obbligatorio")
    private String metodoPagamento;

    // Getter e setter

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

