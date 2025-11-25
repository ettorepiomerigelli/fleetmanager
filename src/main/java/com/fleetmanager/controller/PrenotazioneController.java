package com.fleetmanager.controller;

import com.fleetmanager.dto.PrenotazioneRequestDTO;
import com.fleetmanager.dto.PrenotazioneResponseDTO;
import com.fleetmanager.mapper.PrenotazioneMapper;
import com.fleetmanager.model.Prenotazione;
import com.fleetmanager.model.Utente;
import com.fleetmanager.services.BookingService;
import com.fleetmanager.services.PrenotazioneService;
import com.fleetmanager.services.UtenteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("api/Prenotazioni")
public class PrenotazioneController {
    private final PrenotazioneService prenotazioneService;
    private final UtenteService utenteService;
    private final BookingService  bookingService;

    @Autowired
    public PrenotazioneController(PrenotazioneService prenotazioneService,  UtenteService utenteService, BookingService bookingService) {
        this.prenotazioneService = prenotazioneService;
        this.utenteService = utenteService;
        this.bookingService = bookingService;
    }

    @GetMapping("by-userUtente/{userUtente}")
    public ResponseEntity<List<PrenotazioneResponseDTO>> getByIDUtente(@PathVariable String userUtente) {
        try{
            Optional<Utente> utenteOptional = utenteService.findByUsername(userUtente);
            if (utenteOptional.isEmpty())
                return ResponseEntity.notFound().build();
            List<Prenotazione> prenotazioniUtente = prenotazioneService.findByUsername(userUtente);
            List<PrenotazioneResponseDTO> prenotazioniResponse = new ArrayList<>();
            for (Prenotazione prenotazione : prenotazioniUtente){
                prenotazioniResponse.add(PrenotazioneMapper.toResponseDTO(prenotazione));
            }
            return ResponseEntity.ok(prenotazioniResponse);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @GetMapping("by-durataGreaterThan/{durata}")
    public ResponseEntity<List<PrenotazioneResponseDTO>>  getByDurataGreaterThan(@PathVariable Integer durata) {
        try{
            List<Prenotazione> prenotazioni =  prenotazioneService.findByDurataGreaterThan(durata);
            List<PrenotazioneResponseDTO> prenotazioniResponse = new ArrayList<>();
            for (Prenotazione prenotazione :  prenotazioni){
                prenotazioniResponse.add(PrenotazioneMapper.toResponseDTO(prenotazione));
            }
            return ResponseEntity.ok(prenotazioniResponse);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("by-dataInizioAfter")
    public ResponseEntity<List<PrenotazioneResponseDTO>>  getByDataInizioAfter(@RequestParam("start")@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date start) {
        try{
            List<Prenotazione> prenotazioni =  prenotazioneService.findByDataInizioAfter(start);
            List<PrenotazioneResponseDTO> prenotazioniResponse = new ArrayList<>();
            for (Prenotazione prenotazione :  prenotazioni){
                prenotazioniResponse.add(PrenotazioneMapper.toResponseDTO(prenotazione));
            }
            return ResponseEntity.ok(prenotazioniResponse);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("by-dataFineBefore")
    public ResponseEntity<List<PrenotazioneResponseDTO>>  getByDataFineBefore(@RequestParam("start")@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date start) {
        try{
            List<Prenotazione> prenotazioni =  prenotazioneService.findByDataFineBefore(start);
            List<PrenotazioneResponseDTO> prenotazioniResponse = new ArrayList<>();
            for (Prenotazione prenotazione :  prenotazioni){
                prenotazioniResponse.add(PrenotazioneMapper.toResponseDTO(prenotazione));
            }
            return ResponseEntity.ok(prenotazioniResponse);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/calcola-totale")
    public ResponseEntity<Double> calcolaTotale(
            @RequestParam String targa,
            @RequestParam String dataInizio,
            @RequestParam String dataFine) {

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
            LocalDate inizio = LocalDate.parse(dataInizio, formatter);
            LocalDate fine = LocalDate.parse(dataFine, formatter);

            double totale = bookingService.calcolaTotalePrenotazione(targa, inizio, fine);
            return ResponseEntity.ok(totale);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    public ResponseEntity<PrenotazioneResponseDTO> create(@Valid @RequestBody PrenotazioneRequestDTO prenotazioneRequestDTO) {
        try{
            Prenotazione entity =  PrenotazioneMapper.toEntity(prenotazioneRequestDTO);
            Prenotazione save =   prenotazioneService.save(entity);
            return ResponseEntity.ok(PrenotazioneMapper.toResponseDTO(save));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        try{
            Optional<Prenotazione> prenotazioneOptional = prenotazioneService.findById(id);
            if (prenotazioneOptional.isEmpty()){
                return ResponseEntity.notFound().build();
            }
            prenotazioneService.delete(prenotazioneOptional.get());
            return ResponseEntity.noContent().build();
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }
}
