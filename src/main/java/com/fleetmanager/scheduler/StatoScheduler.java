package com.fleetmanager.scheduler;

import com.fleetmanager.model.Manutenzione;
import com.fleetmanager.repository.ManutenzioneRepository;
import com.fleetmanager.repository.VeicoloRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Component
public class StatoScheduler {
    private final VeicoloRepository veicoloRepository;
    private final ManutenzioneRepository manutenzioneRepository;

    public StatoScheduler(VeicoloRepository veicoloRepository, ManutenzioneRepository manutenzioneRepository) {
        this.veicoloRepository = veicoloRepository;
        this.manutenzioneRepository = manutenzioneRepository;
    }

    /**
     * Esegue l'aggiornamento dello stato dei veicoli ogni giorno alle 02:00:00 (ora del server).
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void dailyVehicleStatusUpdate() {
        System.out.println("--- Avvio aggiornamento stato veicoli schedulato ---");

        // 1. Calcola le date chiave
        LocalDate oggi = LocalDate.now(ZoneId.systemDefault());
        LocalDate ieri = oggi.minusDays(1);

        // Converti a java.util.Date (00:00:00 del giorno specificato)
        Date dataOggi = Date.from(oggi.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date dataIeri = Date.from(ieri.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // A. FASE RIPRISTINO: Riporta a 'Disponibile' i veicoli che avevano la manutenzione IERI
        List<Manutenzione> manutenzioniIeri = manutenzioneRepository.findManutenzioneByDataInterventoBetween(dataIeri, dataIeri);

        manutenzioniIeri.stream()
                .map(Manutenzione::getVeicolo)
                .distinct()
                .filter(veicolo -> "In manutenzione".equals(veicolo.getStato())) // Solo se è in manutenzione
                .forEach(veicolo -> {
                    veicolo.setStato("Disponibile");
                    veicoloRepository.save(veicolo);
                    System.out.println("  -> Veicolo Targa " + veicolo.getTarga() + " è ora Disponibile.");
                });

        // B. FASE AGGIORNAMENTO: Imposta a 'In manutenzione' i veicoli che hanno la manutenzione OGGI
        List<Manutenzione> manutenzioniOggi = manutenzioneRepository.findManutenzioneByDataInterventoBetween(dataOggi, dataOggi);

        manutenzioniOggi.stream()
                .map(Manutenzione::getVeicolo)
                .distinct()
                .forEach(veicolo -> {
                    veicolo.setStato("In manutenzione");
                    veicoloRepository.save(veicolo);
                    System.out.println("  -> Veicolo Targa " + veicolo.getTarga() + " è ora In manutenzione.");
                });

        System.out.println("--- Task schedulato completato. ---");
    }
}
