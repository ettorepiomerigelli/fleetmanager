package com.fleetmanager.services;

import com.fleetmanager.model.Amministratore;
import com.fleetmanager.repository.AmministratoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AmministratoreService {
    private final AmministratoreRepository amministratoreRepository;

    @Autowired
    public AmministratoreService(AmministratoreRepository amministratoreRepository) {
        this.amministratoreRepository = amministratoreRepository;
    }

    public Optional<Amministratore> findByEmail(String email) {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email non può essere nulla o vuota");
        }
        return amministratoreRepository.findByEmail(email);
    }

    public Optional<Amministratore> findByIdAmministratore(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Id non valido");
        }
        return amministratoreRepository.findById(id);
    }

    public Amministratore save(Amministratore amministratore) {
        if (amministratore.getEmail() == null || amministratore.getEmail().isEmpty()) {
            throw new IllegalArgumentException("Email non può essere nulla o vuota");
        }
        if (amministratore.getNome() == null || amministratore.getNome().isEmpty()) {
            throw new IllegalArgumentException("Il nome non può essere nullo o vuoto");
        }
        if (amministratore.getCognome() == null || amministratore.getCognome().isEmpty()) {
            throw new IllegalArgumentException("Il cognome non può essere nullo o vuoto");
        }
        if (amministratore.getPassword() == null || amministratore.getPassword().isEmpty()) {
            throw new IllegalArgumentException("La password non può essere nulla o vuota");
        }
        return amministratoreRepository.save(amministratore);
    }

    public void deleteByID(Amministratore amministratore) {
        Optional<Amministratore> optionalAmministratore = amministratoreRepository.findByIdAmministratore(amministratore.getIdAmministratore());
        if (optionalAmministratore.isEmpty()){
            throw new IllegalArgumentException("L'amministratore non esiste");
        }
        amministratoreRepository.delete(optionalAmministratore.get());
    }

}
