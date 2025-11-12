package com.fleetmanager.services;

import com.fleetmanager.model.Booking;
import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.repository.BookingRepository;
import com.fleetmanager.repository.PrenotazioneRepository;
import com.fleetmanager.repository.VeicoloRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final VeicoloRepository veicoloRepository;
    private final PrenotazioneRepository prenotazioneRepository;

    private final Map<String, Double> tariffeGiornaliere = Map.of(
            "furgone", 60.0,
            "auto premium", 80.0,
            "auto economy", 30.0,
            "furgone commerciale", 70.0
    );

    @Autowired
    public BookingService(BookingRepository bookingRepository, VeicoloRepository veicoloRepository, PrenotazioneRepository prenotazioneRepository) {
        this.bookingRepository = bookingRepository;
        this.veicoloRepository = veicoloRepository;
        this.prenotazioneRepository = prenotazioneRepository;
    }

    public Booking findByPrenotazioneId(Long idPrenotazione){
        if (idPrenotazione == null)
            throw new IllegalArgumentException("L'id non può essere nullo");
        if (prenotazioneRepository.findById(idPrenotazione).isEmpty()){
            throw new IllegalArgumentException("Non esiste alcuna prenotazione con l'id "+idPrenotazione);
        }
        Prenotazione prenotazione = prenotazioneRepository.findById(idPrenotazione).get();
        Optional<Booking> optionalBooking = bookingRepository.findByPrenotazione(prenotazione);
        if (optionalBooking.isEmpty()){
            throw new IllegalArgumentException("Non esiste alcun oggetto booking associato alla prenotazione inserita");
        }
        return optionalBooking.get();
    }

    public List<Booking> findBookingByVeicolo(Veicolo veicolo){
        if (veicolo == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }
        if (veicoloRepository.findVeicoloByTarga(veicolo.getTarga()).isEmpty()) {
            throw new IllegalArgumentException("Il veicolo non esiste");
        }
        return bookingRepository.findBookingByVeicolo(veicolo);
    }

    @Transactional
    public Booking save(Booking booking){
        if (booking == null){
            throw new IllegalArgumentException("l'oggetto della prenotazione non esiste");
        }
        if (veicoloRepository.findVeicoloByTarga(booking.getVeicolo().getTarga()).isEmpty()){
            throw new IllegalArgumentException("Il veicolo cui si riferisce la prenotazione non esiste");
        }
        if (prenotazioneRepository.findById(booking.getPrenotazione().getIdPrenotazione()).isEmpty()){
            throw new IllegalArgumentException("La prenotazione non esiste");
        }
        int durata = booking.getPrenotazione().getDurata();
        if (durata <= 0){
            throw new IllegalArgumentException("La durata deve essere almeno di un giorno");
        }
        int totPre = 0;
        String catVeicolo = booking.getVeicolo().getCategoria();
        double catPre = tariffeGiornaliere.get(catVeicolo);
        totPre = (int) catPre * durata;
        booking.getPrenotazione().setTotalePrenotazione(totPre);
        return bookingRepository.save(booking);
    }

    @Transactional
    public void deleteByPrenotazioneId(Long idPrenotazione){
        if (idPrenotazione == null)
            throw new IllegalArgumentException("L'id non può essere nullo");
        if (prenotazioneRepository.findById(idPrenotazione).isEmpty()){
            throw new IllegalArgumentException("Non esiste la prenotazione con l'id "+idPrenotazione);
        }
        Prenotazione prenotazione =  prenotazioneRepository.findById(idPrenotazione).get();
        if (bookingRepository.findByPrenotazione(prenotazione).isEmpty()){
            throw new IllegalArgumentException("Non esiste alcun oggetto booking associato alla prenotazione inserita");
        }
        bookingRepository.delete(bookingRepository.findByPrenotazione(prenotazione).get());
    }
}
