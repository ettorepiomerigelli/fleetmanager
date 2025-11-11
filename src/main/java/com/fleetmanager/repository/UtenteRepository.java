package com.fleetmanager.repository;


import com.fleetmanager.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtenteRepository extends JpaRepository<Utente, Integer> {
    //Filtra gli utenti sull'username
    Optional<Utente> findByUser(String username);

    //Filtra in base al tipo di utente
    List<Utente> findByUserType(String userType);
}
