package com.fleetmanager.repository;

import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Utente;
import com.fleetmanager.model.Veicolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PrenotazioneRepository extends JpaRepository<Prenotazione, Long> {

    List<Prenotazione> findByUtente(Utente utente);

    List<Prenotazione> findByDurataGreaterThan(int durata);

    List<Prenotazione> findByDataInizioAfter(Date date);

    List<Prenotazione> findByDataFineBefore(Date date);

    List<Prenotazione> findByDataInizioLessThanEqualAndDataFineGreaterThanEqual(Date dataInizio, Date dataFine);

    @Query("SELECT DISTINCT p FROM Prenotazione p JOIN Booking b ON p = b.prenotazione WHERE b.veicolo IN :veicoli")
    List<Prenotazione> findByVeicoliGestiti(@Param("veicoli") List<Veicolo> veicoli);

}
