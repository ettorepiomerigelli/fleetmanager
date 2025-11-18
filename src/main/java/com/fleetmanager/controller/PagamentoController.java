package com.fleetmanager.controller;


import com.fleetmanager.dto.PagamentoRequestDTO;
import com.fleetmanager.dto.PagamentoResponseDTO;

import com.fleetmanager.mapper.PagamentoMapper;

import com.fleetmanager.model.Pagamento;
import com.fleetmanager.model.Prenotazione;

import com.fleetmanager.services.PagamentoService;
import com.fleetmanager.services.PrenotazioneService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/pagamenti")
public class PagamentoController {
    private final PagamentoService pagamentoService;
    private final PrenotazioneService prenotazioneService;

    @Autowired
    public PagamentoController(PagamentoService pagamentoService,  PrenotazioneService prenotazioneService) {
        this.pagamentoService = pagamentoService;
        this.prenotazioneService = prenotazioneService;
    }

    @PostMapping("by-prenotazione/{idPrenotazione}")
    public ResponseEntity<PagamentoResponseDTO> getByPrenotazione(@PathVariable Long idPrenotazione) {
        try{
            Optional<Prenotazione> prenotazioneOptional = prenotazioneService.findById(idPrenotazione);
            if (prenotazioneOptional.isEmpty()) return ResponseEntity.notFound().build();
            Pagamento pagamento = pagamentoService.findByPrenotazione(prenotazioneOptional.get());
            PagamentoResponseDTO pagamentoResponseDTO = PagamentoMapper.toResponseDTO(pagamento);
            return ResponseEntity.ok(pagamentoResponseDTO);
        }catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("by-statoPagamento")
    public ResponseEntity<List<PagamentoResponseDTO>> getByStatoPagamento(@RequestParam("Stato") String statoPagamento) {
        try{
            List<Pagamento> pagamenti = pagamentoService.findByStatoPagamento(statoPagamento);
            List<PagamentoResponseDTO> pagamentoResponseDTOS = new ArrayList<>();
            for (Pagamento pagamento : pagamenti) {
                pagamentoResponseDTOS.add(PagamentoMapper.toResponseDTO(pagamento));
            }
            return ResponseEntity.ok(pagamentoResponseDTOS);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("by-metodoPagamento")
    public ResponseEntity<List<PagamentoResponseDTO>> getByMetodoPagamento(@RequestParam("Metodo") String metodoPagamento) {
        try{
            List<Pagamento> pagamenti = pagamentoService.findByMetodoPagamento(metodoPagamento);
            List<PagamentoResponseDTO> pagamentoResponseDTOS = new ArrayList<>();
            for (Pagamento pagamento : pagamenti) {
                pagamentoResponseDTOS.add(PagamentoMapper.toResponseDTO(pagamento));
            }
            return ResponseEntity.ok(pagamentoResponseDTOS);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("by-dataBetween")
    public ResponseEntity<List<PagamentoResponseDTO>> getPagamentiBetweenDate(
            @RequestParam("start")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date start,
            @RequestParam("end")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date end){
        try{
            List<Pagamento> pagamenti = pagamentoService.findByDataPagamentoBetween(start, end);
            List<PagamentoResponseDTO> pagamentoResponseDTOS = new ArrayList<>();
            for (Pagamento pagamento : pagamenti) {
                pagamentoResponseDTOS.add(PagamentoMapper.toResponseDTO(pagamento));
            }
            return ResponseEntity.ok(pagamentoResponseDTOS);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("by-dataBefore")
    public ResponseEntity<List<PagamentoResponseDTO>> getPagamentiDataBefore(
            @RequestParam("start")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date start
           ){
        try{
            List<Pagamento> pagamenti = pagamentoService.findByDataPagamentoBefore(start);
            List<PagamentoResponseDTO> pagamentoResponseDTOS = new ArrayList<>();
            for (Pagamento pagamento : pagamenti) {
                pagamentoResponseDTOS.add(PagamentoMapper.toResponseDTO(pagamento));
            }
            return ResponseEntity.ok(pagamentoResponseDTOS);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("by-dataAfter")
    public ResponseEntity<List<PagamentoResponseDTO>> getPagamentiDataAfter(
            @RequestParam("start")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date start
    ){
        try{
            List<Pagamento> pagamenti = pagamentoService.findByDataPagamentoAfter(start);
            List<PagamentoResponseDTO> pagamentoResponseDTOS = new ArrayList<>();
            for (Pagamento pagamento : pagamenti) {
                pagamentoResponseDTOS.add(PagamentoMapper.toResponseDTO(pagamento));
            }
            return ResponseEntity.ok(pagamentoResponseDTOS);
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }


    @PostMapping
    public ResponseEntity<PagamentoResponseDTO> save(@RequestBody PagamentoRequestDTO pagamentoRequestDTO){
        try {
            Pagamento entity = PagamentoMapper.toEntity(pagamentoRequestDTO);
            Pagamento saved =  pagamentoService.save(entity);
            return ResponseEntity.ok(PagamentoMapper.toResponseDTO(saved));
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @PutMapping("{id}/stato")
    public ResponseEntity<PagamentoResponseDTO> update(@PathVariable Long id, @RequestParam String nuovoStato){
        try{
            Pagamento update = pagamentoService.aggiornaStatoPagamento(id,nuovoStato);
            return ResponseEntity.ok(PagamentoMapper.toResponseDTO(update));
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteByID(@PathVariable Long id){
        try{
            Optional<Pagamento> pagamento = pagamentoService.findById(id);
            if (pagamento.isEmpty()) return ResponseEntity.notFound().build();
            pagamentoService.delete(pagamento.get());
            return ResponseEntity.noContent().build();
        }catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }catch (SecurityException e){
            return ResponseEntity.unprocessableEntity().build();
        }
    }




}
