package com.fleetmanager.repository;


import com.fleetmanager.model.Manutenzione;
import com.fleetmanager.model.Veicolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ManutenzioneRepository extends JpaRepository<Manutenzione, Long> {
    //Filtra le manutenzioni in base al veicolo sul quale sono state eseguite
    List<Manutenzione> findManutenzioneByVeicolo(Veicolo veicolo);

    //Filtra le manutenzione seguite in un intervallo di date
    List<Manutenzione> findManutenzioneByDataInterventoBetween(Date dataStart, Date dataEnd);

    //Cancella le manutenzioni associate al veicolo
    void deleteByVeicolo_Targa(String targa);
}
