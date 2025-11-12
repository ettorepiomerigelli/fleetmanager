package com.fleetmanager.services;

import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Utente;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.model.Booking;
import com.fleetmanager.repository.PrenotazioneRepository;
import com.fleetmanager.repository.UtenteRepository;
import com.fleetmanager.repository.VeicoloRepository;
import com.fleetmanager.repository.BookingRepository;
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

    @Autowired
    public PrenotazioneService(PrenotazioneRepository prenotazioneRepository,
                               UtenteRepository utenteRepository,
                               VeicoloRepository veicoloRepository,
                               BookingRepository bookingRepository) {
        this.prenotazioneRepository = prenotazioneRepository;
        this.utenteRepository = utenteRepository;
        this.veicoloRepository = veicoloRepository;
        this.bookingRepository = bookingRepository;
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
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

    public Prenotazione findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'id non può essere nullo");
        }
        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(id);
        if (prenotazioneOpt.isEmpty()) {
            throw new IllegalArgumentException("Non esiste alcuna prenotazione con id " + id);
        }
        Prenotazione prenotazione = prenotazioneOpt.get();

        String username = getAuthenticatedUsername();
        if (isAdmin()) {
            Veicolo veicolo = getVeicoloFromPrenotazione(prenotazione);
            if (veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)) {
                throw new SecurityException("Non puoi accedere a questa prenotazione");
            }
        } else {
            if (!prenotazione.getUtente().getUser().equals(username)) {
                throw new SecurityException("Non puoi accedere a questa prenotazione");
            }
        }
        return prenotazione;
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
