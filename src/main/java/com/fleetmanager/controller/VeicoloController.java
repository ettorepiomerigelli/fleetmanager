package com.fleetmanager.controller;

import com.fleetmanager.dto.VeicoloListDTO;
import com.fleetmanager.dto.VeicoloRequestDTO;
import com.fleetmanager.dto.VeicoloResponseDTO;
import com.fleetmanager.mapper.VeicoloMapper;
import com.fleetmanager.model.Veicolo;
import com.fleetmanager.services.BookingService;
import com.fleetmanager.services.VeicoloService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class VeicoloController {
    private final VeicoloService veicoloService;
    private final BookingService bookingService;
    private final ObjectMapper objectMapper;

    @Autowired
    public VeicoloController(VeicoloService veicoloService, BookingService bookingService, ObjectMapper objectMapper) {
        this.veicoloService = veicoloService;
        this.bookingService = bookingService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/admin/vehicles")
    public ResponseEntity<List<VeicoloListDTO>> findAllAdminManaged() {
        try {
            // Chiama il metodo di service che esegue il filtro di sicurezza basato sull'email
            List<Veicolo> veicoloList = veicoloService.findAll();

            // Mappatura da Entity a VeicoloResponseDTO
            List<VeicoloListDTO> veicoloResponseDTOS = veicoloList.stream()
                    .map(veicolo -> VeicoloMapper.toListDTO(veicolo, bookingService))
                    .toList();

            return ResponseEntity.ok(veicoloResponseDTOS);
        } catch (SecurityException e) {
            // Risposta 403 Forbidden se l'utente non è un Admin o non è autorizzato
            return ResponseEntity.status(403).build();
        } catch (Exception e) {
            System.err.println("Errore nel recupero della lista veicoli gestiti dall'admin: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }


    /**
     * Endpoint specifico per l'Amministratore per recuperare un singolo veicolo.
     * Risponde a GET /api/admin/vehicles/{targa}
     */
    @GetMapping("/admin/vehicles/{targa}") // 🆕 NUOVO ENDPOINT
    public ResponseEntity<VeicoloResponseDTO> findByIdAdmin(@PathVariable String targa) {
        try{
            Optional<Veicolo> veicolo = veicoloService.findById(targa);
            if (veicolo.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            // Usa VeicoloResponseDTO che contiene tutti i dati di gestione (scadenze, ecc.)
            return ResponseEntity.ok(VeicoloMapper.toResponseDTO(veicolo.get()));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            // Se veicoloService applica un filtro di sicurezza a livello di business logic
            return ResponseEntity.status(403).build();
        }
    }


    @GetMapping("/vehicles")
    public ResponseEntity<List<VeicoloListDTO>> findAllPublic() {
        try {
            List<Veicolo> veicoloList = veicoloService.findAllPublic();

            // Mappatura da Entity a VeicoloListDTO per il frontend
            List<VeicoloListDTO> dtos = veicoloList.stream()
                    .map(veicolo -> VeicoloMapper.toListDTO(veicolo, bookingService))
                    .toList();

            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            System.err.println("Errore nel recupero della lista pubblica dei veicoli: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }


    @GetMapping("by-categoria")
    public ResponseEntity<List<VeicoloResponseDTO>> findByCategoria(@RequestParam String categoria) {
        try{
            List<Veicolo> veicoloList = veicoloService.findVeicoloByCategoria(categoria);
            List<VeicoloResponseDTO> veicoloResponseDTOS = new ArrayList<>();
            for (Veicolo veicolo : veicoloList) {
                veicoloResponseDTOS.add(VeicoloMapper.toResponseDTO(veicolo));
            }
            return ResponseEntity.ok(veicoloResponseDTOS);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @GetMapping("/{targa}")
    public ResponseEntity<VeicoloResponseDTO> findById(@PathVariable String targa) {
        try{
            Optional<Veicolo> veicolo = veicoloService.findById(targa);
            if (veicolo.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(VeicoloMapper.toResponseDTO(veicolo.get()));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @GetMapping("by-assicurazioneScaduta")
    public ResponseEntity<List<VeicoloResponseDTO>>  findByAssicurazioneScaduta(@RequestParam("data")@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date data) {
        try{
            List<Veicolo> veicoloList = veicoloService.veicoliAssicurazioneScaduta(data);
            List<VeicoloResponseDTO> veicoloResponseDTOS = new ArrayList<>();
            for (Veicolo veicolo : veicoloList) {
                veicoloResponseDTOS.add(VeicoloMapper.toResponseDTO(veicolo));
            }
            return ResponseEntity.ok(veicoloResponseDTOS);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("by-revisioneScaduta")
    public ResponseEntity<List<VeicoloResponseDTO>>  findByRevisioneScaduta(@RequestParam("data")@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date data) {
        try{
            List<Veicolo> veicoloList = veicoloService.veicoliRevisioneScaduta(data);
            List<VeicoloResponseDTO> veicoloResponseDTOS = new ArrayList<>();
            for (Veicolo veicolo : veicoloList) {
                veicoloResponseDTOS.add(VeicoloMapper.toResponseDTO(veicolo));
            }
            return ResponseEntity.ok(veicoloResponseDTOS);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/save")
    public ResponseEntity<VeicoloResponseDTO> saveVeicoloWithImage(
            @RequestParam("veicolo") String veicoloJson,
            @RequestParam("file") MultipartFile file
    ) {
        VeicoloRequestDTO veicoloRequestDTO;
        try {
            // 1. Deserializza la stringa JSON in VeicoloRequestDTO
            veicoloRequestDTO = objectMapper.readValue(veicoloJson, VeicoloRequestDTO.class);
        } catch (IOException e) {
            System.err.println("Errore durante la deserializzazione del DTO: " + e.getMessage());
            return ResponseEntity.badRequest().build(); // Errore JSON
        }

        try{

            Veicolo savedEntity = veicoloService.saveWithImage(veicoloRequestDTO, file);

            return ResponseEntity.ok(VeicoloMapper.toResponseDTO(savedEntity));

        } catch (IllegalArgumentException e){
            // Errori di validazione o logica
            return ResponseEntity.badRequest().build();
        } catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        } catch (Exception e) {
            System.err.println("Errore nel salvataggio veicolo con immagine: " + e.getMessage());
            return ResponseEntity.internalServerError().build();
        }
    }

    @DeleteMapping("/{targa}")
    public ResponseEntity<Void> delete(@PathVariable String targa) {
        try{
            Optional<Veicolo> veicolo = veicoloService.findById(targa);
            if (veicolo.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            veicoloService.deleteByTarga(targa);
            return ResponseEntity.noContent().build();
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @DeleteMapping("/vehicles/{targa}/full-delete")
    public ResponseEntity<Void> deleteFull(@PathVariable String targa) {
        try {
            veicoloService.deleteVeicoloConTutto(targa);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            e.printStackTrace(); // <--- aggiungi questo
            return ResponseEntity.badRequest().build();
        } catch (SecurityException e) {
            e.printStackTrace(); // <--- aggiungi questo
            return ResponseEntity.status(403).build();
        } catch (Exception e) {
            e.printStackTrace(); // <--- e questo
            return ResponseEntity.internalServerError().build();
        }
    }

}