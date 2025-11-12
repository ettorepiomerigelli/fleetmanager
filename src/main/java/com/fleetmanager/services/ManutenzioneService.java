package com.fleetmanager.services;

import com.fleetmanager.model.Manutenzione;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.repository.ManutenzioneRepository;
import com.fleetmanager.repository.VeicoloRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ManutenzioneService {
    private final ManutenzioneRepository manutenzioneRepository;
    private final VeicoloRepository veicoloRepository;

    @Autowired
    public ManutenzioneService(ManutenzioneRepository manutenzioneRepository,  VeicoloRepository veicoloRepository) {
        this.manutenzioneRepository = manutenzioneRepository;
        this.veicoloRepository = veicoloRepository;
    }

    public List<Manutenzione> findManutenzioneByVeicolo(Veicolo veicolo){
        if (veicolo == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }
        if (veicoloRepository.findVeicoloByTarga(veicolo.getTarga()).isEmpty()){
            throw new IllegalArgumentException("Il veicolo inserito non esiste");
        }
        return manutenzioneRepository.findManutenzioneByVeicolo(veicolo);
    }

    public List<Manutenzione> findManutenzioneByDataInterventoBetween(Date dataStart, Date dataEnd){
        if (dataStart == null || dataEnd == null) {
            throw new IllegalArgumentException("Le date non possono essere nulle");
        }
        if (dataEnd.before(dataStart)) {
            throw new IllegalArgumentException("La data di fine non può essere prima di quella di inizio");
        }
        if (dataStart.after(dataEnd)){
            throw new IllegalArgumentException("La data di inizio non può essere dopo quella di fine");
        }
        return manutenzioneRepository.findManutenzioneByDataInterventoBetween(dataStart, dataEnd);
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
    }

    @Transactional
    public Manutenzione save(Manutenzione manutenzione){
        if (manutenzione == null) {
            throw new IllegalArgumentException("La manutenzione non può essere nulla");
        }
        if (!isAdmin())
            throw new SecurityException("Solo un amministratore può impostare la manutenzione");
        if (veicoloRepository.findVeicoloByTarga(manutenzione.getVeicolo().getTarga()).isEmpty()){
            throw new IllegalArgumentException("Il veicolo inserito non esiste");
        }
        if (manutenzione.getDataIntervento() == null){
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        if (manutenzione.getDescrizione().isBlank()){
            throw new IllegalArgumentException("La descrizione non può essere nulla o vuoto");
        }
        if (manutenzione.getCosto() <= 0){
            throw new IllegalArgumentException("Il costo non può essere minore uguale a 0");
        }
        return manutenzioneRepository.save(manutenzione);
    }

    @Transactional
    public void delete(Manutenzione manutenzione){
        if (manutenzione == null) {
            throw new IllegalArgumentException("La manutenzione non può essere nulla");
        }
        manutenzioneRepository.delete(manutenzione);
    }
}
