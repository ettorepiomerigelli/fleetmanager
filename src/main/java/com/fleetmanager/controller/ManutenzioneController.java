package com.fleetmanager.controller;

import com.fleetmanager.dto.ManutenzioneRequestDTO;
import com.fleetmanager.dto.ManutenzioneResponseDTO;
import com.fleetmanager.mapper.ManutenzioneMapper;
import com.fleetmanager.model.Manutenzione;
import com.fleetmanager.services.ManutenzioneService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/manutenzioni")
public class ManutenzioneController {
    private final ManutenzioneService manutenzioneService;
    private final ManutenzioneMapper manutenzioneMapper;

    @Autowired
    public ManutenzioneController(ManutenzioneService manutenzioneService, ManutenzioneMapper manutenzioneMapper) {
        this.manutenzioneService = manutenzioneService;
        this.manutenzioneMapper = manutenzioneMapper;
    }

    @GetMapping("by-veicolo/{targa}")
    public ResponseEntity<List<ManutenzioneResponseDTO>> getByVeicolo(@PathVariable String targa){
        try {
            List<Manutenzione> manutenzioniVeicolo = manutenzioneService.findManutenzioneByVeicolo(targa);
            List<ManutenzioneResponseDTO>  manutenzioniResponseDTO = new ArrayList<>();
            for (Manutenzione manutenzioneV :  manutenzioniVeicolo) {
                manutenzioniResponseDTO.add(manutenzioneMapper.toResponseDTO(manutenzioneV));
            }
            return ResponseEntity.ok(manutenzioniResponseDTO);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @GetMapping("by-data")
    public ResponseEntity<List<ManutenzioneResponseDTO>> getManutenzioniByDateRange(
            @RequestParam("start")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date start,
            @RequestParam("end")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date end){
        try{
            List<Manutenzione> manutenzioni = manutenzioneService.findManutenzioneByDataInterventoBetween(start, end);
            List<ManutenzioneResponseDTO> manutenzioniResponseDTO = new ArrayList<>();
            for (Manutenzione manutenzioneV :  manutenzioni){
                manutenzioniResponseDTO.add(manutenzioneMapper.toResponseDTO(manutenzioneV));
            }
            return ResponseEntity.ok(manutenzioniResponseDTO);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/salva")
    public ResponseEntity<ManutenzioneResponseDTO> create(@Valid @RequestBody ManutenzioneRequestDTO manutenzioneRequestDTO){
        try{
            Manutenzione entity = manutenzioneMapper.toEntity(manutenzioneRequestDTO);
            Manutenzione saved =  manutenzioneService.save(entity);
            return ResponseEntity.ok(manutenzioneMapper.toResponseDTO(saved));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteByID(@PathVariable long id){
        try{
            Optional<Manutenzione> manutenzioneOptional = manutenzioneService.findById(id);
            if (manutenzioneOptional.isEmpty()){
                return ResponseEntity.notFound().build();
            }
            manutenzioneService.delete(manutenzioneOptional.get());
            return ResponseEntity.noContent().build();
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @DeleteMapping("by-veicolo/{targa}")
    @PreAuthorize("hasAuthority('ROLE_AMMINISTRATORE')")
    public ResponseEntity<Void> deleteManutenzioniByVeicolo(@PathVariable String targa) {
        try {
            // Chiamata al Service per la logica di eliminazione massiva
            manutenzioneService.deleteManutenzioniByTarga(targa);
            return ResponseEntity.noContent().build(); // 204 No Content
        } catch (Exception e) {
            // Gestione di eventuali errori durante l'eliminazione
            return ResponseEntity.internalServerError().build();
        }
    }
}
