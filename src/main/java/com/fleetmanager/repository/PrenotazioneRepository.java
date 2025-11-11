package com.fleetmanager.repository;



import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface PrenotazioneRepository extends JpaRepository<Prenotazione, Long> {
    //Filtra prenotazioni in base all'utente
    List<Prenotazione> findByUtente(Utente utente);

    //Filtra le prenotazioni che hanno una durata maggiore di un valore inserito
    List<Prenotazione> findByDurataGreaterThan(int durataIsGreaterThan);

    //Filtra tutte le prenotazioni successive ad una data passata
    List<Prenotazione> findByDataInizioAfter(Date data);

    //Filtra tutte le prenotazioni precedenti alla data passata
    List<Prenotazione> findByDataFineBefore(Date date);
}
