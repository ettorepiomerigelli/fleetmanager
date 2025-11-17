package com.fleetmanager.controller;

import com.fleetmanager.dto.AmministratoreRequestDTO;
import com.fleetmanager.dto.AmministratoreResponseDTO;
import com.fleetmanager.mapper.AmministratoreMapper;
import com.fleetmanager.model.Amministratore;
import com.fleetmanager.services.AmministratoreService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("api/amministratori")
public class AmministratoreController {
    private final AmministratoreService amministratoreService;

    @Autowired
    public AmministratoreController(AmministratoreService amministratoreService) {
        this.amministratoreService = amministratoreService;
    }

    @GetMapping("/by-email")
    public ResponseEntity<AmministratoreResponseDTO> getByEmail (@RequestParam("email") String email) {
        Optional<Amministratore> trovato = amministratoreService.findByEmail(email);
        if (trovato.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(AmministratoreMapper.toResponseDTO(trovato.get()));
    }

    @PostMapping
    public ResponseEntity<AmministratoreResponseDTO> create (@Valid @RequestBody AmministratoreRequestDTO amministratoreRequestDTO) {
        Amministratore entity = AmministratoreMapper.toEntity(amministratoreRequestDTO);
        Amministratore saved = amministratoreService.save(entity);
        return ResponseEntity.ok(AmministratoreMapper.toResponseDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AmministratoreResponseDTO> update (@PathVariable Long id, @Valid @RequestBody AmministratoreRequestDTO amministratoreRequestDTO) {
        Optional<Amministratore> amministratoreOptional = amministratoreService.findByIdAmministratore(id);
        if (amministratoreOptional.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        Amministratore daAggiornare = amministratoreOptional.get();
        daAggiornare = AmministratoreMapper.toEntity(amministratoreRequestDTO);
        Amministratore aggiornato = amministratoreService.save(daAggiornare);
        return ResponseEntity.ok(AmministratoreMapper.toResponseDTO(aggiornato));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<AmministratoreResponseDTO> delete (@PathVariable Long id) {
        Optional<Amministratore> amministratoreOptional = amministratoreService.findByIdAmministratore(id);
        if (amministratoreOptional.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        amministratoreService.deleteByID(amministratoreOptional.get());
        return ResponseEntity.noContent().build();
    }
}
