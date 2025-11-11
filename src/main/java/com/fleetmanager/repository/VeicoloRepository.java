package com.fleetmanager.repository;


import com.fleetmanager.model.Veicolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface VeicoloRepository extends JpaRepository<Veicolo, String> {
    //Filtra i veicolo in base allo stato
    List<Veicolo> findByStato(String stato);

    //Filtra i veicoli in base alla categoria
    List<Veicolo> findByCategoria(String categoria);

    //Filtra i veicoli con assicurazione in scadenza o scaduta prima della data passata
    List<Veicolo> findByScadenzaAssicurazioneBefore(Date date);

    //Filtra i veicoli con revisione in scadenza o scaduta prima della data passata
    List<Veicolo> findByScadenzaRevisioneBefore(Date date);

    //Trova un veicolo con la targa
    Optional<Veicolo> findByTarga(String targa);

}
