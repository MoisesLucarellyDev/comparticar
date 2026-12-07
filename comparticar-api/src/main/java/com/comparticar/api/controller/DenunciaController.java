package com.comparticar.api.controller;

import com.comparticar.api.dto.DenunciaRequest;
import com.comparticar.api.model.Denuncia;
import com.comparticar.api.model.enums.StatusDenuncia;
import com.comparticar.api.service.DenunciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/denuncias")
public class DenunciaController {

    private final DenunciaService denunciaService;

    public DenunciaController(DenunciaService denunciaService) {
        this.denunciaService = denunciaService;
    }

    @PostMapping
    public ResponseEntity<Denuncia> criar(@Valid @RequestBody DenunciaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(denunciaService.criar(req));
    }

    @GetMapping
    public ResponseEntity<List<Denuncia>> listar(@RequestParam(required = false) StatusDenuncia status) {
        return ResponseEntity.ok(denunciaService.listar(status));
    }
}
