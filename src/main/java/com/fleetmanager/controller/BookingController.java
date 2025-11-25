package com.fleetmanager.controller;

import com.fleetmanager.dto.BookingRequestDTO;
import com.fleetmanager.dto.BookingResponseDTO;
import com.fleetmanager.dto.PaymentStatusUpdateRequest;
import com.fleetmanager.mapper.BookingMapper;
import com.fleetmanager.model.Booking;
import com.fleetmanager.model.Pagamento;
import com.fleetmanager.services.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import  com.fleetmanager.services.PagamentoService;

@RestController
@RequestMapping("api/bookings")
public class BookingController {
    private final BookingService bookingService;
    private final PagamentoService pagamentoService;

    @Autowired
    public BookingController(BookingService bookingService,  PagamentoService pagamentoService) {
        this.bookingService = bookingService;
        this.pagamentoService = pagamentoService;
    }

    @GetMapping("by-prenotazione/{idPrenotazione}")
    public ResponseEntity<BookingResponseDTO> getByPrenotazioneID(@PathVariable("idPrenotazione") long idPrenotazione){
        try{
            Booking booking = bookingService.findByPrenotazioneId(idPrenotazione);
            return ResponseEntity.ok(BookingMapper.toResponseDTO(booking));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @PostMapping("by-veicolo")
    public ResponseEntity<List<BookingResponseDTO>> getBookingsByVeicolo(@RequestBody BookingRequestDTO bookingRequestDTO){
        System.out.println("Ricevuto BookingRequestDTO con targa: " + bookingRequestDTO.getTarga());
        try{
            List<Booking> bookings = bookingService.findBookingByVeicolo(BookingMapper.toEntity(bookingRequestDTO).getVeicolo());
            System.out.println("Numero prenotazioni trovate: " + bookings.size());
            List<BookingResponseDTO> responseList = new ArrayList<>();
            for (Booking booking : bookings) {
                responseList.add(BookingMapper.toResponseDTO(booking));
            }
            return ResponseEntity.ok(responseList);
        }catch (IllegalArgumentException e){
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            e.printStackTrace();
            return ResponseEntity.status(403).build();
        }
    }

    @PutMapping("{idPrenotazione}/payment-status")
    public ResponseEntity<BookingResponseDTO> updatePaymentStatus(
            @PathVariable Long idPrenotazione,
            @RequestBody PaymentStatusUpdateRequest request) {

        try {
            // 1. Delega la logica di aggiornamento al PagamentoService.
            // Questa riga trova il Pagamento tramite idPrenotazione e aggiorna lo stato nel DB.
            Pagamento updatedPagamento = pagamentoService.aggiornaStatoPagamento(idPrenotazione, request.getNuovoStato());

            // 2. Recupera l'entità Booking completa associata per la risposta.
            // Usiamo findByPrenotazioneId che fa la verifica di sicurezza necessaria.
            Booking booking = bookingService.findByPrenotazioneId(idPrenotazione);

            // 3. Ritorna il DTO del Booking, che ora include lo stato del pagamento aggiornato.
            return ResponseEntity.ok(BookingMapper.toResponseDTO(booking));

        } catch (IllegalArgumentException e) {
            // Cattura errori come "Prenotazione non trovata" o "Pagamento non trovato"
            return ResponseEntity.badRequest().build();
        } catch (SecurityException e) {
            // Cattura errori di sicurezza se l'utente non ha accesso a quella prenotazione
            return ResponseEntity.status(403).build();
        } catch (Exception e) {
            // Errore generico
            return ResponseEntity.internalServerError().build();
        }
    }



    @PostMapping
    public ResponseEntity<BookingResponseDTO> create(@Valid @RequestBody BookingRequestDTO bookingRequestDTO){
        try {
            Booking booking = BookingMapper.toEntity(bookingRequestDTO);
            Booking bookingSaved = bookingService.save(booking);
            return ResponseEntity.ok(BookingMapper.toResponseDTO(bookingSaved));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @DeleteMapping("by-prenotazione/{idPrenotazione}")
    public ResponseEntity<Void> deleteByPrenotazioneID(@PathVariable Long idPrenotazione){
        try{
            bookingService.deleteByPrenotazioneId(idPrenotazione);
            return ResponseEntity.noContent().build();
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }
}
