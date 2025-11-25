package com.fleetmanager.mapper;

import com.fleetmanager.dto.PagamentoRequestDTO;
import com.fleetmanager.dto.PagamentoResponseDTO;
import com.fleetmanager.model.Pagamento;
import com.fleetmanager.model.Prenotazione;

public class PagamentoMapper {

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

    public static Pagamento toEntity(PagamentoRequestDTO request) {
        if (request == null) {
            return null;
        }
        Pagamento pagamento = new Pagamento();
        pagamento.setTotale(request.getTotale());
        pagamento.setDataPagamento(request.getDataPagamento());
        pagamento.setMetodoPagamento(request.getMetodoPagamento());

        // Collega la prenotazione usando solo l'id ricevuto dal DTO
        if (request.getIdPrenotazione() != null) {
            Prenotazione p = new Prenotazione();
            p.setIdPrenotazione(request.getIdPrenotazione());
            pagamento.setPrenotazione(p);
        }

        return pagamento;
    }
}
