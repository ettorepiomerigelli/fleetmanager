package com.fleetmanager.repository;


import com.fleetmanager.model.Pagamento;
import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Veicolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {
    //Filtra il pagamento in base alla prenotazione
    List<Pagamento> findByPrenotazione(Prenotazione prenotazione);

    //Filtra i pagamenti in base al metodo
    List<Pagamento> findByMetodoPagamento(String metodoPagamento);

    //Filtra i pagamenti in base allo stato
    List<Pagamento> findByStatoPagamento(String statoPagamento);

    //Filtra i pagamenti avvenuti in un intervallo di date
    List<Pagamento> findByDataPagamentoBetween(Date start, Date end);

    //Filtra i pagamenti avvenuti dopo una data inserita
    List<Pagamento> findByDataPagamentoAfter(Date data);

    //Filtra i pagamenti avvenuti prima di una data inserita
    List<Pagamento> findByDataPagamentoBefore(Date data);
}
