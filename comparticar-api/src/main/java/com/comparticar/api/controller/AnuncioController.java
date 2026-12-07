package com.comparticar.api.controller;

import com.comparticar.api.dto.AnuncioRequest;
import com.comparticar.api.model.Anuncio;
import com.comparticar.api.service.AnuncioService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/anuncios")
public class AnuncioController {

    private final AnuncioService anuncioService;

    public AnuncioController(AnuncioService anuncioService) {
        this.anuncioService = anuncioService;
    }

    @PostMapping
    public ResponseEntity<Anuncio> criar(@Valid @RequestBody AnuncioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(anuncioService.criar(req));
    }

    @GetMapping
    public ResponseEntity<List<Anuncio>> buscar(
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim
    ) {
        return ResponseEntity.ok(anuncioService.buscar(cidade, inicio, fim));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Anuncio> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(anuncioService.buscarPorId(id));
    }
}
