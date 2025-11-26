package com.fleetmanager.services;

import com.fleetmanager.model.*;
import com.fleetmanager.repository.BookingRepository;
import com.fleetmanager.repository.ManutenzioneRepository;
import com.fleetmanager.repository.PrenotazioneRepository;
import com.fleetmanager.repository.VeicoloRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final VeicoloRepository veicoloRepository;
    private final PrenotazioneRepository prenotazioneRepository;
    private final ManutenzioneRepository manutenzioneRepository;
    private final UtenteService utenteService;

    private final Map<String, Double> tariffeGiornaliere = Map.of(
            "furgone", 60.0,
            "auto premium", 80.0,
            "auto economy", 30.0,
            "furgone commerciale", 70.0
    );

    public Double getTariffaGiornaliera(String categoria){
        if (categoria == null) return null;
        return tariffeGiornaliere.get(categoria);
    }

    @Autowired
    public BookingService(BookingRepository bookingRepository, VeicoloRepository veicoloRepository, PrenotazioneRepository prenotazioneRepository, ManutenzioneRepository manutenzioneRepository,  UtenteService utenteService) {
        this.bookingRepository = bookingRepository;
        this.veicoloRepository = veicoloRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.manutenzioneRepository = manutenzioneRepository;
        this.utenteService = utenteService;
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

    private Long getAuthenticatedUserId() {
        String username = getAuthenticatedUsername();
        if (username == null) return null;

        Optional<Utente> opt = utenteService.findByUsername(username);
        return opt.map(Utente::getIdUtente).orElse(null);
    }

    public Booking findByPrenotazioneId(Long idPrenotazione){
        if (idPrenotazione == null)
            throw new IllegalArgumentException("L'id non può essere nullo");

        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(idPrenotazione);
        if (prenotazioneOpt.isEmpty()){
            throw new IllegalArgumentException("Non esiste alcuna prenotazione con l'id " + idPrenotazione);
        }
        Prenotazione prenotazione = prenotazioneOpt.get();

        Optional<Booking> bookingOpt = bookingRepository.findByPrenotazione(prenotazione);
        if (bookingOpt.isEmpty()){
            throw new IllegalArgumentException("Non esiste alcun oggetto booking associato alla prenotazione inserita");
        }
        Booking booking = bookingOpt.get();

        String username = getAuthenticatedUsername();

        if (isAdmin()) {
            Veicolo veicolo = booking.getVeicolo();
            if (veicolo == null || veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)) {
                throw new SecurityException("Non puoi accedere a questa prenotazione");
            }
        } else {
            if (!prenotazione.getUtente().getUser().equals(username)) {
                throw new SecurityException("Non puoi accedere a questa prenotazione");
            }
        }

        return booking;
    }

    public void verificaConflittoConManutenzioni(Booking booking) {
        if (booking == null){
            throw new IllegalArgumentException("L'oggetto booking non può essere nullo");
        }
        Optional<Veicolo> veicoloOpt = veicoloRepository.findVeicoloByTarga(booking.getVeicolo().getTarga());
        if (veicoloOpt.isEmpty()) {
            throw new IllegalArgumentException("Il veicolo cui si riferisce la prenotazione non esiste");
        }
        Veicolo veicolo = veicoloOpt.get();
        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(booking.getPrenotazione().getIdPrenotazione());
        if (prenotazioneOpt.isEmpty()){
            throw new IllegalArgumentException("La prenotazione non esiste");
        }
        Prenotazione prenotazione = prenotazioneOpt.get();
        Date dataInizioPrenotazione =  prenotazione.getDataInizio();
        Date dataFinePrenotazione = prenotazione.getDataFine();
        int durata = prenotazione.getDurata();
        if (durata <= 0){
            throw new IllegalArgumentException("La durata deve essere almeno di un giorno");
        }
        double catPre = tariffeGiornaliere.getOrDefault(veicolo.getCategoria(), 0.0);
        if (catPre <= 0) {
            throw new IllegalArgumentException("Categoria del veicolo non valida per la tariffa");
        }
        for (Manutenzione manutenzione : manutenzioneRepository.findManutenzioneByVeicolo(veicolo)) {
            if (!manutenzione.getDataIntervento().before(dataInizioPrenotazione) && !manutenzione.getDataIntervento().after(dataFinePrenotazione)) {
                throw new IllegalArgumentException("L'intervallo di date della prenotazione comprende una manutenzione");
            }
        }
    }

    public List<Booking> findBookingByVeicolo(Veicolo veicolo){
        System.out.println("findBookingByVeicolo: targa ricevuta: " + (veicolo != null ? veicolo.getTarga() : "null"));
        if (veicolo == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }

        Optional<Veicolo> veicoloOpt = veicoloRepository.findVeicoloByTarga(veicolo.getTarga());
        if (veicoloOpt.isEmpty()) {
            throw new IllegalArgumentException("Il veicolo non esiste");
        }

        Veicolo veicoloDb = veicoloOpt.get();
        System.out.println("Veicolo trovato: " + veicoloDb.getTarga());

        String username = getAuthenticatedUsername();
        System.out.println("Utente autenticato: " + username);
        System.out.println("Utente admin: " + isAdmin());

        if (isAdmin()) {
            if (veicoloDb.getAmministratore() == null || !veicoloDb.getAmministratore().getEmail().equals(username)){
                throw new SecurityException("Non puoi visualizzare le prenotazioni di veicoli non di tua competenza");
            }
        } else {
            throw new SecurityException("Accesso non consentito");
        }

        List<Booking> bookings = bookingRepository.findBookingByVeicolo(veicoloDb);
        System.out.println("Bookings trovate: " + bookings.size());

        return bookings;
    }

    public double calcolaTotalePrenotazione(String targa, LocalDate dataInizio, LocalDate dataFine) {
        if (dataFine.isBefore(dataInizio)) {
            throw new IllegalArgumentException("Data fine deve essere dopo data inizio");
        }

        Optional<Veicolo> veicoloOpt = veicoloRepository.findVeicoloByTarga(targa);
        if (veicoloOpt.isEmpty()) {
            throw new IllegalArgumentException("Veicolo non trovato");
        }
        Veicolo veicolo = veicoloOpt.get();

        Double tariffaGiornaliera = getTariffaGiornaliera(veicolo.getCategoria());
        if (tariffaGiornaliera == null) {
            throw new IllegalArgumentException("Categoria del veicolo non valida");
        }

        long giorni = ChronoUnit.DAYS.between(dataInizio, dataFine) + 1;
        return tariffaGiornaliera * giorni;
    }

    @Transactional
    public Booking save(Booking booking){
        if (booking == null){
            throw new IllegalArgumentException("L'oggetto booking non può essere nullo");
        }

        Optional<Veicolo> veicoloOpt = veicoloRepository.findVeicoloByTarga(booking.getVeicolo().getTarga());
        if (veicoloOpt.isEmpty()) {
            throw new IllegalArgumentException("Il veicolo cui si riferisce la prenotazione non esiste");
        }
        Veicolo veicolo = veicoloOpt.get();

        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(booking.getPrenotazione().getIdPrenotazione());
        if (prenotazioneOpt.isEmpty()){
            throw new IllegalArgumentException("La prenotazione non esiste");
        }
        Prenotazione prenotazione = prenotazioneOpt.get();

        String username = getAuthenticatedUsername();
        Long authUserId = getAuthenticatedUserId();

        if (isAdmin()) {
            if (veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)) {
                throw new SecurityException("Non puoi gestire questo veicolo");
            }
        } else {
            if (authUserId == null ||
                    prenotazione.getUtente() == null ||
                    prenotazione.getUtente().getIdUtente() == null ||
                    !prenotazione.getUtente().getIdUtente().equals(authUserId)) {
                throw new SecurityException("Non puoi gestire questa prenotazione");
            }
        }

        int durata = prenotazione.getDurata();
        if (durata <= 0){
            throw new IllegalArgumentException("La durata deve essere almeno di un giorno");
        }

        double catPre = tariffeGiornaliere.getOrDefault(veicolo.getCategoria(), 0.0);
        if (catPre <= 0) {
            throw new IllegalArgumentException("Categoria del veicolo non valida per la tariffa");
        }

        int totPre = (int) (catPre * durata);
        prenotazione.setTotalePrenotazione(totPre);

        verificaConflittoConManutenzioni(booking);

        Long idPrenotazione = prenotazione.getIdPrenotazione();

        List<Prenotazione> overlapping = prenotazioneRepository.findOverlappingForVeicolo(
                veicolo,
                prenotazione.getDataInizio(),
                prenotazione.getDataFine(),
                idPrenotazione
        );
        if (!overlapping.isEmpty()) {
            throw new IllegalArgumentException("Esiste già una prenotazione per questo veicolo che si sovrappone alle date selezionate");
        }

        LocalDate oggi = LocalDate.now(ZoneId.systemDefault());
        LocalDate dataInizioPren = prenotazione.getDataInizio().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        if (dataInizioPren.equals(oggi)) {
            if (!"In manutenzione".equalsIgnoreCase(veicolo.getStato())) {
                veicolo.setStato("Prenotata");
                veicoloRepository.save(veicolo);
            }
        }

        return bookingRepository.save(booking);
    }

    @Transactional
    public void deleteByPrenotazioneId(Long idPrenotazione){
        if (idPrenotazione == null)
            throw new IllegalArgumentException("L'id non può essere nullo");

        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(idPrenotazione);
        if (prenotazioneOpt.isEmpty()){
            throw new IllegalArgumentException("Non esiste la prenotazione con l'id " + idPrenotazione);
        }
        Prenotazione prenotazione = prenotazioneOpt.get();

        Optional<Booking> bookingOpt = bookingRepository.findByPrenotazione(prenotazione);
        if (bookingOpt.isEmpty()){
            throw new IllegalArgumentException("Non esiste alcun oggetto booking associato alla prenotazione inserita");
        }
        Booking booking = bookingOpt.get();

        String username = getAuthenticatedUsername();

        if (isAdmin()) {
            Veicolo veicolo = booking.getVeicolo();
            if (veicolo == null || veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)){
                throw new SecurityException("Non puoi cancellare prenotazioni di veicoli non di tua competenza");
            }
        } else {
            if (!prenotazione.getUtente().getUser().equals(username)){
                throw new SecurityException("Non puoi cancellare prenotazioni di altri utenti");
            }
        }

        bookingRepository.delete(booking);
    }
}
