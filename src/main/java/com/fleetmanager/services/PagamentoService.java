package com.fleetmanager.services;

import com.fleetmanager.model.*;
import com.fleetmanager.repository.PagamentoRepository;
import com.fleetmanager.repository.PrenotazioneRepository;
import com.fleetmanager.repository.VeicoloRepository;
import com.fleetmanager.repository.BookingRepository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.Optional;

@Service
public class PagamentoService {
    private final PagamentoRepository pagamentoRepository;
    private final PrenotazioneRepository prenotazioneRepository;
    private final VeicoloRepository veicoloRepository;
    private final BookingRepository bookingRepository;
    private final UtenteService utenteService;

    private final Set<String> statiAmmessi = Set.of("IN_ATTESA", "COMPLETATO", "FALLITO");
    private final Set<String> metodiAmmessi = Set.of("CARTA_DI_CREDITO", "BONIFICO");

    @Autowired
    public PagamentoService(PagamentoRepository pagamentoRepository,
                            PrenotazioneRepository prenotazioneRepository,
                            VeicoloRepository veicoloRepository,
                            BookingRepository bookingRepository,
                            UtenteService utenteService) {
        this.pagamentoRepository = pagamentoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
        this.veicoloRepository = veicoloRepository;
        this.bookingRepository = bookingRepository;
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
        return utenteService.findByUsername(username)
                .map(Utente::getIdUtente)
                .orElse(null);
    }

    private Veicolo getVeicoloFromPrenotazione(Prenotazione prenotazione) {
        Optional<Booking> bookingOpt = bookingRepository.findByPrenotazione(prenotazione);
        if (bookingOpt.isEmpty()) {
            throw new IllegalArgumentException("Nessun booking associato alla prenotazione");
        }
        return bookingOpt.get().getVeicolo();
    }

    public Optional<Pagamento> findById(Long id) {
        if (id == null) return Optional.empty();
        return pagamentoRepository.findById(id);
    }

    public Pagamento findByPrenotazione(Prenotazione prenotazione){
        if (prenotazione == null)
            throw new IllegalArgumentException("La prenotazione non può essere nulla");

        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(prenotazione.getIdPrenotazione());
        if (prenotazioneOpt.isEmpty()){
            throw new IllegalArgumentException("La prenotazione inserita non esiste");
        }
        Prenotazione prenot = prenotazioneOpt.get();

        String username = getAuthenticatedUsername();
        if (isAdmin()) {
            Veicolo veicolo = getVeicoloFromPrenotazione(prenot);
            if (veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)) {
                throw new SecurityException("Non puoi vedere i pagamenti di veicoli non di tua competenza");
            }
        } else {
            if (!prenot.getUtente().getUser().equals(username)) {
                throw new SecurityException("Non puoi vedere i pagamenti di altri utenti");
            }
        }

        return pagamentoRepository.findByPrenotazione(prenot);
    }

    public List<Pagamento> findByStatoPagamento(String statoPagamento){
        if (statoPagamento == null || statoPagamento.isEmpty())
            throw new IllegalArgumentException("Lo stato del pagamento non può essere nullo");
        if (!(statiAmmessi.contains(statoPagamento.toUpperCase().trim())))
            throw new IllegalArgumentException("Stato del pagamento non ammesso, può essere: " + statiAmmessi);
        return pagamentoRepository.findByStatoPagamento(statoPagamento.toUpperCase().trim());
    }

    public List<Pagamento> findByMetodoPagamento(String metodoPagamento){
        if (metodoPagamento == null || metodoPagamento.isEmpty())
            throw new IllegalArgumentException("Il metodo di pagamento non può essere nullo o vuoto");
        if (!(metodiAmmessi.contains(metodoPagamento.toUpperCase().trim())))
            throw new IllegalArgumentException("Il metodo inserito non è ammesso, i metodi possono essere: "+metodiAmmessi);
        return pagamentoRepository.findByMetodoPagamento(metodoPagamento.toUpperCase().trim());
    }

    public List<Pagamento> findByDataPagamentoBetween(Date start, Date end){
        if (start == null || end == null)
            throw new IllegalArgumentException("Le date non possono essere nulle");
        return pagamentoRepository.findByDataPagamentoBetween(start, end);
    }

    public List<Pagamento> findByDataPagamentoAfter(Date data){
        if (data == null)
            throw new IllegalArgumentException("La data non può essere nulla");
        return pagamentoRepository.findByDataPagamentoAfter(data);
    }

    public List<Pagamento> findByDataPagamentoBefore(Date data){
        if (data == null)
            throw new IllegalArgumentException("La data non può essere nulla");
        return pagamentoRepository.findByDataPagamentoBefore(data);
    }

    @Transactional
    public Pagamento save(Pagamento pagamento){
        if (pagamento == null)
            throw new IllegalArgumentException("Il pagamento non può essere nullo");
        if (pagamento.getDataPagamento() == null)
            throw new IllegalArgumentException("La data di pagamento non può essere nulla");

        LocalDate dataPagamento = pagamento.getDataPagamento().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (!(dataPagamento.equals(LocalDate.now())))
            throw new IllegalArgumentException("Il pagamento deve essere effettuato in giornata");

        if (!(metodiAmmessi.contains(pagamento.getMetodoPagamento().toUpperCase().trim())))
            throw new IllegalArgumentException("Il metodo di pagamento inserito non è ammesso, quelli ammessi sono: "+metodiAmmessi);

        Optional<Prenotazione> prenotazioneOpt = prenotazioneRepository.findById(pagamento.getPrenotazione().getIdPrenotazione());
        if (prenotazioneOpt.isEmpty()){
            throw new IllegalArgumentException("La prenotazione cui si riferisce il pagamento non esiste");
        }
        Prenotazione prenotazione = prenotazioneOpt.get();

        String username = getAuthenticatedUsername();
        Long authUserId = getAuthenticatedUserId();
        Veicolo veicolo = getVeicoloFromPrenotazione(prenotazione);

        if (isAdmin()) {
            if (veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)){
                throw new SecurityException("Non puoi aggiungere pagamenti per veicoli non di tua competenza");
            }
        } else {
            if (authUserId == null ||
                    prenotazione.getUtente() == null ||
                    prenotazione.getUtente().getIdUtente() == null ||
                    !prenotazione.getUtente().getIdUtente().equals(authUserId)) {
                throw new SecurityException("Non puoi aggiungere pagamenti per prenotazioni di altri utenti");
            }
        }

        if (pagamento.getTotale() != prenotazione.getTotalePrenotazione())
            throw new IllegalArgumentException("Le cifre del pagamento e del totale della prenotazione non corrispondono");

        pagamento.setStatoPagamento("IN_ATTESA");
        return pagamentoRepository.save(pagamento);
    }

    @Transactional
    public Pagamento aggiornaStatoPagamento(Long idPagamento, String nuovoStato) {
        String stato = nuovoStato.toUpperCase().trim();

        if (!statiAmmessi.contains(stato)) {
            throw new IllegalArgumentException("Stato non ammesso: " + nuovoStato);
        }

        Pagamento pagamento = pagamentoRepository.findById(idPagamento)
                .orElseThrow(() -> new IllegalArgumentException("Pagamento non trovato con id " + idPagamento));

        String username = getAuthenticatedUsername();
        Veicolo veicolo = getVeicoloFromPrenotazione(pagamento.getPrenotazione());

        if (stato.equals("COMPLETATO")) {
            if (!isAdmin()) {
                throw new SecurityException("Solo un amministratore può impostare lo stato COMPLETATO");
            }
            if (veicolo.getAmministratore() == null || !veicolo.getAmministratore().getEmail().equals(username)){
                throw new SecurityException("Non puoi aggiornare pagamenti per veicoli non di tua competenza");
            }
        }

        pagamento.setStatoPagamento(stato);
        return pagamentoRepository.save(pagamento);
    }

    @Scheduled(fixedRate = 60 * 60 * 1000) // Esegui ogni ora
    @Transactional
    public void verificaPagamentiScaduti() {
        Date ora = new Date();
        List<Pagamento> pagamentiInAttesa = pagamentoRepository.findByStatoPagamento("IN_ATTESA");

        for (Pagamento pagamento : pagamentiInAttesa) {
            long diffMillis = ora.getTime() - pagamento.getDataPagamento().getTime();
            if (diffMillis > 24 * 60 * 60 * 1000) { // oltre 24 ore
                pagamento.setStatoPagamento("FALLITO");
                pagamentoRepository.save(pagamento);
            }
        }
    }

    @Transactional
    public void delete(Pagamento pagamento){
        if (pagamento == null)
            throw new IllegalArgumentException("Il pagamento non può essere nullo");
        pagamentoRepository.delete(pagamento);
    }
}
