package com.fleetmanager.services;

import com.fleetmanager.model.Utente;
import com.fleetmanager.repository.UtenteRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UtenteService {
    private final UtenteRepository utenteRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UtenteService(UtenteRepository utenteRepository, PasswordEncoder passwordEncoder) {
        this.utenteRepository = utenteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Utente> findAll() {
        return utenteRepository.findAll();
    }

    public Optional<Utente> findByUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("l'username non può essere nullo o vuoto");
        }
        Optional<Utente> optUtente = utenteRepository.findByUser(username);
        if (optUtente.isEmpty()){
            throw new IllegalArgumentException("l'utente con user "+username+" non trovato");
        }
        return optUtente;
    }

    @Transactional
    public Utente save(Utente utente) {
        if (utente == null) {
            throw new IllegalArgumentException("L'utente non può essere nullo");
        }
        if (utente.getUser() == null || utente.getUser().isEmpty()) {
            throw new IllegalArgumentException("L'username non può essere nullo o vuoto");
        }
        if (utente.getPassword() == null || utente.getPassword().isEmpty()) {
            throw new IllegalArgumentException("La password non può essere nulla oppure vuota");
        }
        if (!(utente.getUserType().equals("privato")) && !(utente.getUserType().equals("azienda"))) {
            throw new IllegalArgumentException("L'utente deve essere necessariamente un privato o un'azienda");
        }
        if (utente.getUserType().equals("privato")) {
            if (utente.getCodiceFiscale() == null ||  utente.getCodiceFiscale().isEmpty()) {
                throw new IllegalArgumentException("Un privato non può avere codice fiscale nullo oppure vuoto");
            }
            if (!utente.getCodiceFiscale().matches("^[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]$")){
                throw new IllegalArgumentException("Il codice fiscale ha un formato errato");
            }
        }
        if (utente.getUserType().equals("azienda")) {
            if (utente.getPartitaIva() == null ||  utente.getPartitaIva().isEmpty()) {
                throw new IllegalArgumentException("Un'azienda non può avere partita iva nulla oppure vuota");
            }
            if (!utente.getPartitaIva().matches("^\\d{11}$")){
                throw new IllegalArgumentException("La partita iva ha un formato errato");
            }
        }
        String passwordInChiaro = utente.getPassword();
        String hashedPassword = this.passwordEncoder.encode(passwordInChiaro);
        utente.setPassword(hashedPassword);
        return utenteRepository.save(utente);
    }

    @Transactional
    public void deleteByUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("L'username non può essere nullo o vuoto");
        }
        Optional<Utente> optUtente = utenteRepository.findByUser(username);
        if (optUtente.isEmpty()){
            throw new IllegalArgumentException("L'utente con username "+username+" non trovato");
        }
        utenteRepository.deleteById(Math.toIntExact(optUtente.get().getIdUtente()));
    }

}
