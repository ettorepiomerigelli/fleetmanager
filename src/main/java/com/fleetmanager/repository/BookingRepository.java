package com.fleetmanager.repository;

import com.fleetmanager.model.Booking;
import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Veicolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    //Filtra prenotazioni in base al veicolo
    List<Booking> findBookingByVeicolo(Veicolo veicolo);

    //Restituisce la booking dalla prenotazione
    Optional<Booking> findByPrenotazione(Prenotazione prenotazione);
}
