package com.fleetmanager.services;

import com.fleetmanager.model.Pagamento;
import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.repository.PagamentoRepository;
import com.fleetmanager.repository.PrenotazioneRepository;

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

@Service
public class PagamentoService {
    private final PagamentoRepository pagamentoRepository;
    private final PrenotazioneRepository prenotazioneRepository;

    private final Set<String> statiAmmessi = Set.of("IN_ATTESA", "COMPLETATO", "FALLITO");
    private final Set<String> metodiAmmessi = Set.of("CARTA", "BONIFICO");

    @Autowired
    public PagamentoService(PagamentoRepository pagamentoRepository, PrenotazioneRepository prenotazioneRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.prenotazioneRepository = prenotazioneRepository;
    }

    public List<Pagamento> findByPrenotazione(Prenotazione prenotazione){
        if (prenotazione == null)
            throw new IllegalArgumentException("La prenotazione non può essere nulla");
        if (prenotazioneRepository.findById(prenotazione.getIdPrenotazione()).isEmpty()){
            throw new IllegalArgumentException("La prenotazione inserita non esiste");
        }
        return pagamentoRepository.findByPrenotazione(prenotazione);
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
        if (prenotazioneRepository.findById(pagamento.getPrenotazione().getIdPrenotazione()).isEmpty()){
            throw new IllegalArgumentException("La prenotazione cui si riferisce il pagamento non esiste");
        }
        if (pagamento.getTotale() != pagamento.getPrenotazione().getTotalePrenotazione())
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

        if (stato.equals("COMPLETATO") && !isAdmin()) {
            throw new SecurityException("Solo un amministratore può impostare lo stato COMPLETATO");
        }

        Pagamento pagamento = pagamentoRepository.findById(idPagamento)
                .orElseThrow(() -> new IllegalArgumentException("Pagamento non trovato con id " + idPagamento));

        pagamento.setStatoPagamento(stato);
        return pagamentoRepository.save(pagamento);
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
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
