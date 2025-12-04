package com.fleetmanager.scheduler;

import com.fleetmanager.model.Booking;
import com.fleetmanager.model.Manutenzione;
import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.repository.BookingRepository;
import com.fleetmanager.repository.ManutenzioneRepository;
import com.fleetmanager.repository.PrenotazioneRepository;
import com.fleetmanager.repository.VeicoloRepository;
import jakarta.annotation.PostConstruct;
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
    private final PrenotazioneRepository prenotazioneRepository;
    private final BookingRepository bookingRepository;

    public StatoScheduler(VeicoloRepository veicoloRepository,
                          ManutenzioneRepository manutenzioneRepository,
                          PrenotazioneRepository prenotazioneRepository,
                          BookingRepository bookingRepository) {
        this.veicoloRepository = veicoloRepository;
        this.manutenzioneRepository = manutenzioneRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.bookingRepository = bookingRepository;
    }

    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void dailyVehicleStatusUpdate() {
        System.out.println("--- Avvio aggiornamento stato veicoli schedulato ---");

        LocalDate oggi = LocalDate.now(ZoneId.systemDefault());
        LocalDate ieri = oggi.minusDays(1);

        Date dataOggi = Date.from(oggi.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date dataIeri = Date.from(ieri.atStartOfDay(ZoneId.systemDefault()).toInstant());

        // A. RIPRISTINO manutenzioni di ieri -> Disponibile
        List<Manutenzione> manutenzioniIeri =
                manutenzioneRepository.findManutenzioneByDataInterventoBetween(dataIeri, dataIeri);

        manutenzioniIeri.stream()
                .map(Manutenzione::getVeicolo)
                .distinct()
                .filter(veicolo -> "In manutenzione".equals(veicolo.getStato()))
                .forEach(veicolo -> {
                    veicolo.setStato("Disponibile");
                    veicoloRepository.save(veicolo);
                    System.out.println("  -> Veicolo " + veicolo.getTarga() + " è ora Disponibile (fine manutenzione).");
                });

        // B. Imposta a 'In manutenzione' veicoli con manutenzione oggi
        List<Manutenzione> manutenzioniOggi =
                manutenzioneRepository.findManutenzioneByDataInterventoBetween(dataOggi, dataOggi);

        manutenzioniOggi.stream()
                .map(Manutenzione::getVeicolo)
                .distinct()
                .forEach(veicolo -> {
                    veicolo.setStato("In manutenzione");
                    veicoloRepository.save(veicolo);
                    System.out.println("  -> Veicolo " + veicolo.getTarga() + " è ora In manutenzione.");
                });

        // C. Imposta a 'Prenotata' i veicoli con prenotazione attiva OGGI
        List<Prenotazione> prenotazioniAttiveOggi =
                prenotazioneRepository.findByDataInizioLessThanEqualAndDataFineGreaterThanEqual(dataOggi, dataOggi);

        prenotazioniAttiveOggi.stream()
                .map(this::veicoloDaPrenotazione)
                .filter(v -> v != null)
                .distinct()
                .filter(v -> !"In manutenzione".equals(v.getStato())) // non sovrascrivere la manutenzione
                .forEach(veicolo -> {
                    veicolo.setStato("Prenotata");
                    veicoloRepository.save(veicolo);
                    System.out.println("  -> Veicolo " + veicolo.getTarga() + " è ora Prenotata.");
                });

        // D. Riporta a 'Disponibile' i veicoli che NON hanno manutenzioni oggi e NON hanno prenotazioni attive oggi
        veicoloRepository.findAll().forEach(veicolo -> {
            boolean haManutenzioneOggi = manutenzioniOggi.stream()
                    .anyMatch(m -> m.getVeicolo().equals(veicolo));

            boolean haPrenotazioneOggi = prenotazioniAttiveOggi.stream()
                    .map(this::veicoloDaPrenotazione)
                    .filter(v -> v != null)
                    .anyMatch(v -> v.equals(veicolo));

            if (!haManutenzioneOggi && !haPrenotazioneOggi && !"Disponibile".equals(veicolo.getStato())) {
                veicolo.setStato("Disponibile");
                veicoloRepository.save(veicolo);
                System.out.println("  -> Veicolo " + veicolo.getTarga() + " è ora Disponibile (nessuna prenotazione/manutenzione).");
            }
        });

        System.out.println("--- Task schedulato completato. ---");
    }

    /**
     * Ricava il veicolo associato a una prenotazione, passando per Booking.
     * Se non esiste un booking per quella prenotazione, ritorna null.
     */
    private Veicolo veicoloDaPrenotazione(Prenotazione prenotazione) {
        // si assume che ci sia esattamente un booking per prenotazione
        return bookingRepository.findByPrenotazione(prenotazione)
                .map(Booking::getVeicolo)
                .orElse(null);
    }
}

