package com.comparticar.api.controller;

import com.comparticar.api.dto.VeiculoRequest;
import com.comparticar.api.model.Veiculo;
import com.comparticar.api.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/veiculos")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @PostMapping
    public ResponseEntity<Veiculo> cadastrar(@Valid @RequestBody VeiculoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(veiculoService.cadastrar(req));
    }

    @GetMapping
    public ResponseEntity<List<Veiculo>> listar(@RequestParam(required = false) Long proprietarioId) {
        if (proprietarioId != null) {
            return ResponseEntity.ok(veiculoService.listarPorProprietario(proprietarioId));
        }
        return ResponseEntity.ok(veiculoService.listarTodos());
    }
}
