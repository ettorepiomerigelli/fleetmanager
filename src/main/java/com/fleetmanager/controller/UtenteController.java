package com.fleetmanager.controller;

import com.fleetmanager.dto.UtenteRequestDTO;
import com.fleetmanager.dto.UtenteResponseDTO;
import com.fleetmanager.mapper.UtenteMapper;
import com.fleetmanager.model.Utente;
import com.fleetmanager.services.UtenteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("api/utenti")
public class UtenteController {
    private final UtenteService utenteService;

    @Autowired
    public UtenteController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    @GetMapping("by-username/{username}")
    public ResponseEntity<UtenteResponseDTO>  getByUsername(@PathVariable("username") String username){
        try{
            Optional<Utente> utente = utenteService.findByUsername(username);
            if (utente.isEmpty())
                return ResponseEntity.notFound().build();
            UtenteResponseDTO utenteResponseDTO = UtenteMapper.toResponseDTO(utente.get());
            return ResponseEntity.ok(utenteResponseDTO);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<UtenteResponseDTO> create(@Valid @RequestBody UtenteRequestDTO utenteRequestDTO){
        try{
            Utente entity =  UtenteMapper.toEntity(utenteRequestDTO);
            Utente save =   utenteService.save(entity);
            return ResponseEntity.ok(UtenteMapper.toResponseDTO(save));
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("{username}")
    public ResponseEntity<Void> delete(@PathVariable("username") String username){
        try{
            Optional<Utente> utente = utenteService.findByUsername(username);
            if (utente.isEmpty())
                return ResponseEntity.notFound().build();
            utenteService.deleteByUsername(username);
            return ResponseEntity.noContent().build();
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }
}
