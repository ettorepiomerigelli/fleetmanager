package com.fleetmanager.services;

import com.fleetmanager.model.Booking;
import com.fleetmanager.model.Manutenzione;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.repository.BookingRepository;
import com.fleetmanager.repository.ManutenzioneRepository;
import com.fleetmanager.repository.VeicoloRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ManutenzioneService {
    private final ManutenzioneRepository manutenzioneRepository;
    private final VeicoloRepository veicoloRepository;
    private final BookingRepository  bookingRepository;

    @Autowired
    public ManutenzioneService(ManutenzioneRepository manutenzioneRepository,  VeicoloRepository veicoloRepository, BookingRepository bookingRepository) {
        this.manutenzioneRepository = manutenzioneRepository;
        this.veicoloRepository = veicoloRepository;
        this.bookingRepository = bookingRepository;
    }

    public Optional<Manutenzione> findById(Long id){
        if (id == null){
            return Optional.empty();
        }
        return manutenzioneRepository.findById(id);
    }

    public List<Manutenzione> findManutenzioneByVeicolo(String targa){
        if (targa == null) {
            throw new IllegalArgumentException("Il veicolo non può essere nullo");
        }
        if (!(targa.matches("^[A-Z]{2}\\d{3}[A-Z]{2}$")))
            throw new IllegalArgumentException("Formato della targa non valido");
        Optional<Veicolo> veicoloOpt = veicoloRepository.findVeicoloByTarga(targa);
        if (veicoloOpt.isEmpty()){
            throw new IllegalArgumentException("Il veicolo inserito non esiste");
        }
        // Controllo che solo admin gestore possa visualizzare (se serve)
        if (isAdmin()) {
            String username = getAuthenticatedUsername();
            if (veicoloOpt.get().getAmministratore() == null || !veicoloOpt.get().getAmministratore().getEmail().equals(username)) {
                throw new SecurityException("Non puoi vedere manutenzioni di veicoli non di tua competenza");
            }
        } else {
            throw new SecurityException("Solo admin possono vedere le manutenzioni");
        }
        return manutenzioneRepository.findManutenzioneByVeicolo(veicoloOpt.get());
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

    public void manutenzioneInIntervalloPrenotazione(Manutenzione manutenzione){
        if (manutenzione == null)
            throw new IllegalArgumentException("La manutenzione non può essere nulla");
        if (manutenzione.getDataIntervento() == null){
            throw new IllegalArgumentException("La data non può essere nulla");
        }
        if (manutenzione.getDescrizione().isBlank()){
            throw new IllegalArgumentException("La descrizione non può essere nulla o vuoto");
        }
        if (manutenzione.getCosto() <= 0){
            throw new IllegalArgumentException("Il costo non può essere minore uguale a 0");
        }
        if (manutenzione.getVeicolo() == null){
            throw new IllegalArgumentException("Il veicolo cui si riferisce la manutenzione non può essere nullo");
        }
        Veicolo veicoloManutenzione = manutenzione.getVeicolo();
        Date dataIntervento = manutenzione.getDataIntervento();
        List<Booking> bookings = bookingRepository.findBookingByVeicolo(veicoloManutenzione);
        for (Booking booking : bookings) {
            Date inizio = booking.getPrenotazione().getDataInizio();
            Date fine = booking.getPrenotazione().getDataFine();
            if (!dataIntervento.before(inizio) && !dataIntervento.after(fine)) {
                throw new IllegalArgumentException("La manutenzione cade all'interno dell'intervallo di una prenotazione esistente");
            }
        }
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

    @Transactional
    public Manutenzione save(Manutenzione manutenzione) {
        if (manutenzione == null) {
            throw new IllegalArgumentException("La manutenzione non può essere nulla");
        }
        if (!isAdmin())
            throw new SecurityException("Solo un amministratore può impostare la manutenzione");

        Optional<Veicolo> veicoloOpt = veicoloRepository.findVeicoloByTarga(manutenzione.getVeicolo().getTarga());
        if (veicoloOpt.isEmpty()){
            throw new IllegalArgumentException("Il veicolo inserito non esiste");
        }
        Veicolo veicolo = veicoloOpt.get();

        String username = getAuthenticatedUsername();
        if (veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)){
            throw new SecurityException("Non puoi impostare manutenzioni su veicoli non di tua competenza");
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

        manutenzione.setVeicolo(veicolo);

        // 1. Esegue la verifica di conflitto con le prenotazioni
        manutenzioneInIntervalloPrenotazione(manutenzione);

        // 2. Salva la nuova manutenzione nel DB
        Manutenzione saved =  manutenzioneRepository.save(manutenzione);

        // Ottiene la data odierna
        LocalDate today = LocalDate.now(ZoneId.systemDefault());

        // Ottiene la data della manutenzione, convertita a LocalDate per il confronto
        LocalDate manutDate = saved.getDataIntervento().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        // Controlla se l'intervento è previsto per oggi
        if (manutDate.isEqual(today)) {
            // Aggiorna lo stato del veicolo solo se non è già 'In manutenzione'
            if (!"In manutenzione".equals(veicolo.getStato())) {
                veicolo.setStato("In manutenzione");
                veicoloRepository.save(veicolo); // Salva l'entità Veicolo aggiornata
                System.out.println("Veicolo Targa " + veicolo.getTarga() + " impostato immediatamente a In manutenzione.");
            }
        }

        return saved;
    }

    @Transactional
    public void delete(Manutenzione manutenzione){
        if (manutenzione == null) {
            throw new IllegalArgumentException("La manutenzione non può essere nulla");
        }
        manutenzioneRepository.delete(manutenzione);
    }

    @Transactional
    public void deleteManutenzioniByTarga(String targa) {
        if (targa == null) {
            throw new IllegalArgumentException("La targa non può essere nulla");
        }
        manutenzioneRepository.deleteByVeicolo_Targa(targa); // Chiama il Repository
    }
}
