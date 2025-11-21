package com.fleetmanager.services;

import com.fleetmanager.model.*;
import com.fleetmanager.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class PrenotazioneService {
    private final PrenotazioneRepository prenotazioneRepository;
    private final UtenteRepository utenteRepository;
    private final VeicoloRepository veicoloRepository;
    private final BookingRepository bookingRepository;
    private final ManutenzioneRepository manutenzioneRepository;

    @Autowired
    public PrenotazioneService(PrenotazioneRepository prenotazioneRepository, UtenteRepository utenteRepository, VeicoloRepository veicoloRepository, BookingRepository bookingRepository, ManutenzioneRepository manutenzioneRepository) {
        this.prenotazioneRepository = prenotazioneRepository;
        this.utenteRepository = utenteRepository;
        this.veicoloRepository = veicoloRepository;
        this.bookingRepository = bookingRepository;
        this.manutenzioneRepository = manutenzioneRepository;
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_AMMINISTRATORE"));
    }

    private String getAuthenticatedUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? null : auth.getName();
    }

    private Veicolo getVeicoloFromPrenotazione(Prenotazione prenotazione) {
        Optional<Booking> bookingOpt = bookingRepository.findByPrenotazione(prenotazione);
        if (bookingOpt.isEmpty()) {
            throw new IllegalArgumentException("Nessun booking associato alla prenotazione");
        }
        return bookingOpt.get().getVeicolo();
    }

    public List<Prenotazione> findByUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("L'username non può essere nullo o vuoto");
        }
        String currentUsername = getAuthenticatedUsername();

        if (isAdmin()) {
            if (!username.equals(currentUsername)) {
                // Admin vuole vedere prenotazioni per i veicoli gestiti
                List<Veicolo> veicoliGestiti = veicoloRepository.findByAmministratoreEmail(currentUsername);
                return prenotazioneRepository.findByVeicoliGestiti(veicoliGestiti);
            }
        } else {
            if (!username.equals(currentUsername)) {
                throw new SecurityException("Non puoi accedere alle prenotazioni di altri utenti");
            }
        }

        Optional<Utente> optionalUtente = utenteRepository.findByUser(username);
        if (optionalUtente.isEmpty()) {
            throw new IllegalArgumentException("Non esiste alcun utente con l'username " + username);
        }
        Utente utente = optionalUtente.get();
        return prenotazioneRepository.findByUtente(utente);
    }

    public List<Prenotazione> findByDurataGreaterThan(int durata) {
        if (durata <= 0) {
            throw new IllegalArgumentException("La durata deve essere positiva");
        }
        return prenotazioneRepository.findByDurataGreaterThan(durata);
    }

    public List<Prenotazione> findByDataInizioAfter(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        return prenotazioneRepository.findByDataInizioAfter(date);
    }

    public List<Prenotazione> findByDataFineBefore(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        return prenotazioneRepository.findByDataFineBefore(date);
    }

    public Optional<Prenotazione> findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'id non può essere nullo");
        }
        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(id);
        if (prenotazioneOpt.isEmpty()) {
            throw new IllegalArgumentException("Non esiste alcuna prenotazione con id " + id);
        }
        String username = getAuthenticatedUsername();
        if (isAdmin()) {
            Veicolo veicolo = getVeicoloFromPrenotazione(prenotazioneOpt.get());
            if (veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)) {
                throw new SecurityException("Non puoi accedere a questa prenotazione");
            }
        } else {
            if (!prenotazioneOpt.get().getUtente().getUser().equals(username)) {
                throw new SecurityException("Non puoi accedere a questa prenotazione");
            }
        }
        return prenotazioneOpt;
    }

    public void prenotazioneConflittoConManutenzione(Prenotazione prenotazione) {
        if (prenotazione.getDataInizio() == null || prenotazione.getDataFine() == null) {
            throw new IllegalArgumentException("Le date di inizio e fine non possono essere nulle");
        }
        if (prenotazione.getUtente() == null) {
            throw new IllegalArgumentException("L'utente della prenotazione non può essere nullo");
        }
        Optional<Booking> bookingOptional = bookingRepository.findByPrenotazione(prenotazione);
        if (bookingOptional.isEmpty()) {
            throw new IllegalArgumentException("Non esiste alcun oggetto booking assciato alla prenotazione inserita");
        }
        Booking booking = bookingOptional.get();
        if (veicoloRepository.findVeicoloByTarga(booking.getVeicolo().getTarga()).isEmpty()) {
            throw new IllegalArgumentException("Il veicolo cui si riferisce la prenotazione non esiste");
        }
        Veicolo veicolo = booking.getVeicolo();
        for (Manutenzione manutenzione : manutenzioneRepository.findManutenzioneByVeicolo(veicolo)) {
            if (!manutenzione.getDataIntervento().before(prenotazione.getDataInizio()) && !manutenzione.getDataIntervento().after(prenotazione.getDataFine())) {
                throw new IllegalArgumentException("La manutenzione ricade nell'intervallo della prenotazione");
            }
        }
    }

    @Transactional
    public Prenotazione save(Prenotazione prenotazione) {
        if (prenotazione.getDataInizio() == null || prenotazione.getDataFine() == null) {
            throw new IllegalArgumentException("Le date di inizio e fine non possono essere nulle");
        }
        if (prenotazione.getUtente() == null) {
            throw new IllegalArgumentException("L'utente della prenotazione non può essere nullo");
        }
        int durata = (int) TimeUnit.DAYS.convert(prenotazione.getDataFine().getTime() - prenotazione.getDataInizio().getTime(), TimeUnit.MILLISECONDS);
        prenotazione.setDurata(durata);
        prenotazioneConflittoConManutenzione(prenotazione);
        return prenotazioneRepository.save(prenotazione);
    }

    @Transactional
    public void delete(Prenotazione prenotazione) {
        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(prenotazione.getIdPrenotazione());
        if (prenotazioneOpt.isEmpty()) {
            throw new IllegalArgumentException("La prenotazione inserita non esiste");
        }
        // Puoi aggiungere controlli di autorizzazione come in findById se necessario
        prenotazioneRepository.delete(prenotazione);
    }
}
