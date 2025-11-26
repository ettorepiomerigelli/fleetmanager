package com.fleetmanager.mapper;

import com.fleetmanager.dto.BookingRequestDTO;
import com.fleetmanager.dto.BookingResponseDTO;
import com.fleetmanager.model.Booking;
import com.fleetmanager.model.Pagamento;
import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.services.PagamentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component; // Importante!

@Component
public class BookingMapper {

    private static PagamentoService pagamentoService;

    @Autowired
    public void setPagamentoService(PagamentoService pagamentoService) {
        BookingMapper.pagamentoService = pagamentoService;
    }

    // Da entità a DTO di risposta
    public static BookingResponseDTO toResponseDTO(Booking booking) {
        if (booking == null) {
            return null;
        }

        // --- Logica per risalire allo Stato Pagamento ---
        String statoPagamento = "SCONOSCIUTO"; // Default in caso di dati mancanti

        Prenotazione prenotazione = booking.getPrenotazione();
        if (prenotazione != null) {
            // Usa il service per trovare il pagamento associato alla prenotazione
            Pagamento pagamento = pagamentoService.findByPrenotazione(prenotazione);

            if (pagamento != null && pagamento.getStatoPagamento() != null) {
                statoPagamento = pagamento.getStatoPagamento();
            }
        }

        return new BookingResponseDTO(
                booking.getId(),
                booking.getVeicolo().getTarga(),
                booking.getPrenotazione().getIdPrenotazione(),
                booking.getVeicolo().getStato(),
                booking.getPrenotazione().getDataInizio(),
                booking.getPrenotazione().getDataFine(),
                statoPagamento
        );
    }

    // Da DTO di richiesta a entità
    public static Booking toEntity(BookingRequestDTO request) {
        if (request == null) {
            return null;
        }
        Booking booking = new Booking();

        // Crea un veicolo con solo la targa valorizzata
        Veicolo veicolo = new Veicolo();
        veicolo.setTarga(request.getTarga());
        booking.setVeicolo(veicolo);

        // Crea prenotazione con solo l'id valorizzato
        Prenotazione prenotazione = new Prenotazione();
        prenotazione.setIdPrenotazione(request.getIdPrenotazione());
        booking.setPrenotazione(prenotazione);

        return booking;
    }
}