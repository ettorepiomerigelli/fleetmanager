package com.fleetmanager.repository;


import com.fleetmanager.model.Amministratore;
import com.fleetmanager.model.Veicolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface VeicoloRepository extends JpaRepository<Veicolo, String> {
    //Filtra i veicolo in base allo stato
    List<Veicolo> findVeicoloByStato(String stato);

    List<Veicolo> findByAmministratoreEmail(String email);

    Optional<Veicolo> findByTargaAndAmministratore(String targa, Amministratore amministratore);

    List<Veicolo> findVeicoloByCategoriaAndAmministratoreEmail(String categoria, String email);

    //Filtra i veicoli in base alla categoria
    List<Veicolo> findVeicoloByCategoria(String categoria);

    //Filtra i veicoli con assicurazione in scadenza o scaduta prima della data passata
    List<Veicolo> findVeicoloByScadenzaAssicurazioneBefore(Date date);

    //Filtra i veicoli con revisione in scadenza o scaduta prima della data passata
    List<Veicolo> findVeicoloByScadenzaRevisioneBefore(Date date);

    //Trova un veicolo con la targa
    Optional<Veicolo> findVeicoloByTarga(String targa);

}
