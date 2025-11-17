package com.fleetmanager.controller;

import com.fleetmanager.dto.BookingRequestDTO;
import com.fleetmanager.dto.BookingResponseDTO;
import com.fleetmanager.mapper.BookingMapper;
import com.fleetmanager.model.Booking;
import com.fleetmanager.services.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("api/bookings")
public class BookingController {
    private final BookingService bookingService;

    @Autowired
    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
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
        try{
            List<Booking> bookings = bookingService.findBookingByVeicolo(BookingMapper.toEntity(bookingRequestDTO).getVeicolo());
            List<BookingResponseDTO> responseList = new ArrayList<>();
            for (Booking booking : bookings) {
                responseList.add(BookingMapper.toResponseDTO(booking));
            }
            return ResponseEntity.ok(responseList);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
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
