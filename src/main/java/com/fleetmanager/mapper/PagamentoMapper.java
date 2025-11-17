package com.fleetmanager.mapper;

import com.fleetmanager.dto.PagamentoRequestDTO;
import com.fleetmanager.dto.PagamentoResponseDTO;
import com.fleetmanager.model.Pagamento;

public class PagamentoMapper {

    // Conversione da entity Pagamento a DTO di risposta
    public static PagamentoResponseDTO toResponseDTO(Pagamento pagamento) {
        if (pagamento == null) {
            return null;
        }
        return new PagamentoResponseDTO(
                pagamento.getIdPagamento(),
                pagamento.getPrenotazione().getIdPrenotazione(),
                pagamento.getTotale(),
                pagamento.getDataPagamento(),
                pagamento.getMetodoPagamento()
        );
    }

    // Conversione da DTO di richiesta a entity Pagamento
    public static Pagamento toEntity(PagamentoRequestDTO request) {
        if (request == null) {
            return null;
        }
        Pagamento pagamento = new Pagamento();
        pagamento.setTotale(request.getTotale());
        pagamento.setDataPagamento(request.getDataPagamento());
        pagamento.setMetodoPagamento(request.getMetodoPagamento());
        return pagamento;
    }
}
