package com.fleetmanager.repository;

import com.fleetmanager.model.Amministratore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AmministratoreRepository extends JpaRepository<Amministratore, Long> {
    Optional<Amministratore> findByEmail(String email);
    Optional<Amministratore> findByIdAmministratore(Long idAmministratore);
}
