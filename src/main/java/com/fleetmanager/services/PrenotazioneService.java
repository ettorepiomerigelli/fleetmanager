package com.fleetmanager.services;

import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Utente;
import com.fleetmanager.repository.PrenotazioneRepository;
import com.fleetmanager.repository.UtenteRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class PrenotazioneService {
    private final PrenotazioneRepository prenotazioneRepository;
    private final UtenteRepository utenteRepository;

    @Autowired
    public PrenotazioneService(PrenotazioneRepository prenotazioneRepository,  UtenteRepository utenteRepository) {
        this.prenotazioneRepository = prenotazioneRepository;
        this.utenteRepository = utenteRepository;
    }

    public List<Prenotazione> findByUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("L'username non può essere nullo o vuoto");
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

    public List<Prenotazione> findByDataInizioAfter(Date date){
        if (date == null) {
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        return prenotazioneRepository.findByDataInizioAfter(date);
    }

    public List<Prenotazione> findByDataFineBefore(Date date){
        if (date == null) {
            throw new IllegalArgumentException("La data deve essere nulla");
        }
        return prenotazioneRepository.findByDataFineBefore(date);
    }

    public Prenotazione findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'id non può essere nullo");
        }
        if (prenotazioneRepository.findById(id).isEmpty()) {
            throw new IllegalArgumentException("Non esiste alcun prenotazione " + id);
        }
        return prenotazioneRepository.findById(id).get();
    }

    @Transactional
    public Prenotazione save(Prenotazione prenotazione) {
        if (prenotazione.getDataInizio() == null || prenotazione.getDataFine() == null) {
            throw new IllegalArgumentException("Le date di inizio e fine non possono essere nulle");
        }
        if (prenotazione.getUtente() == null) {
            throw new IllegalArgumentException("L'utente della prenotazione non può essere nullo");
        }
        int durata;
        long diffMillis = prenotazione.getDataFine().getTime() - prenotazione.getDataInizio().getTime();
        durata = (int) TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
        prenotazione.setDurata(durata);
        return prenotazioneRepository.save(prenotazione);
    }

    @Transactional
    public void delete(Prenotazione prenotazione) {
        if (prenotazioneRepository.findById(prenotazione.getIdPrenotazione()).isEmpty()) {
            throw new IllegalArgumentException("La prenotazione inserita non esiste");
        }
        prenotazioneRepository.delete(prenotazione);
    }
}
