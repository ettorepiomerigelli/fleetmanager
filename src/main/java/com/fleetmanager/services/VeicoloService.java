package com.fleetmanager.services;

import com.fleetmanager.model.Veicolo;
import com.fleetmanager.repository.VeicoloRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class VeicoloService {
    private final VeicoloRepository veicoloRepository;

    private Set<String> categorieValide = Set.of("auto economy", "auto premium", "furgone", "furgone commerciale");

    @Autowired
    public VeicoloService(VeicoloRepository veicoloRepository) {
        this.veicoloRepository = veicoloRepository;
    }

    public List<Veicolo> findAll() {
        return veicoloRepository.findAll();
    }

    public List<Veicolo> findVeicoloByCategoria(String categoria) {
        if (categoria == null || categoria.isEmpty()) {
            throw new IllegalArgumentException("Categoria non può essere nulla o vuota");
        }
        if (!(categorieValide.contains(categoria.toLowerCase().trim()))) {
            throw new IllegalArgumentException("La categoria inserita non è tra quelle valide. Le valide sono: "+categorieValide);
        }
        return veicoloRepository.findVeicoloByCategoria(categoria);
    }

    public Optional<Veicolo> findById(String targa) {
        if (targa == null || targa.isEmpty()) {
            throw new IllegalArgumentException("La targa non può essere nulla o vuota");
        }
        if (targa.length() != 7){
            throw new IllegalArgumentException("La targa è troppo breve o troppo lunga");
        }
        if (!(targa.matches("^[A-Z]{2}\\d{3}[A-Z]{2}$"))) {
            throw new IllegalArgumentException("Formato della targa non valido");
        }
        return veicoloRepository.findById(targa);
    }

    @Transactional
    public Veicolo save(Veicolo veicolo) {
        if (veicolo == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }
        if (veicolo.getTarga() == null || veicolo.getTarga().isEmpty()) {
            throw new IllegalArgumentException("Il veicolo da inserire non può avere targa nulla o vuota");
        }
        if (veicolo.getCategoria() == null || veicolo.getCategoria().isEmpty()) {
            throw new IllegalArgumentException("La categoria non può essere nulla o vuota");
        }
        if (!categorieValide.contains(veicolo.getCategoria().toLowerCase().trim())) {
            throw new IllegalArgumentException("La categoria inserita non è tra quelle valide. Le valide sono: "+categorieValide);
        }
        if (veicolo.getTarga().length() != 7){
            throw new IllegalArgumentException("La targa è troppo breve o troppo lunga");
        }
        if (!(veicolo.getTarga().matches("^[A-Z]{2}\\d{3}[A-Z]{2}$"))){
            throw new IllegalArgumentException("Formato della targa non valido");
        }
        Date oggi = new Date();
        if (veicolo.getScadenzaAssicurazione().before(oggi)) {
            throw new IllegalArgumentException("Non può essere inserito un veicolo con assicurazione scaduta");
        }
        if (veicolo.getScadenzaRevisione().before(oggi)) {
            throw new IllegalArgumentException("Non può essere inserito un veicolo con revisione scaduta");
        }
        return veicoloRepository.save(veicolo);
    }

    @Transactional
    public void deleteByTarga(String targa) {
        if (targa == null || targa.isEmpty()) {
            throw new IllegalArgumentException("La targa non può essere nulla o vuota");
        }
        if (!(targa.matches("^[A-Z]{2}\\d{3}[A-Z]{2}$"))){
            throw new IllegalArgumentException("Formato della targa non valido");
        }
        Optional<Veicolo> veicolo = veicoloRepository.findById(targa);
        if (veicolo.isEmpty()) {
            throw new IllegalArgumentException("Il veicolo con targa "+targa+" non è stato trrovato");
        }
        veicoloRepository.deleteById(targa);
    }

    public List<Veicolo> veicoliAssicurazioneScaduta(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        return veicoloRepository.findVeicoloByScadenzaAssicurazioneBefore(date);
    }

    public List<Veicolo> veicoliRevisioneScaduta(Date date) {
        if (date == null) {
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        return veicoloRepository.findVeicoloByScadenzaRevisioneBefore(date);
    }
}
