package com.comparticar.api.controller;

import com.comparticar.api.dto.PagamentoRequest;
import com.comparticar.api.dto.ReservaRequest;
import com.comparticar.api.dto.VistoriaRequest;
import com.comparticar.api.model.Pagamento;
import com.comparticar.api.model.Reserva;
import com.comparticar.api.model.Vistoria;
import com.comparticar.api.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @PostMapping
    public ResponseEntity<Reserva> solicitar(@Valid @RequestBody ReservaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.solicitar(req));
    }

    @PatchMapping("/{id}/aprovar")
    public ResponseEntity<Reserva> aprovar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.aprovar(id));
    }

    @PatchMapping("/{id}/recusar")
    public ResponseEntity<Reserva> recusar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.recusar(id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Reserva> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(reservaService.cancelar(id));
    }

    @PostMapping("/{id}/retirada")
    public ResponseEntity<Vistoria> registrarRetirada(@PathVariable Long id, @Valid @RequestBody VistoriaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.registrarRetirada(id, req));
    }

    @PostMapping("/{id}/devolucao")
    public ResponseEntity<Vistoria> registrarDevolucao(@PathVariable Long id, @Valid @RequestBody VistoriaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.registrarDevolucao(id, req));
    }

    @PostMapping("/{id}/pagamentos")
    public ResponseEntity<Pagamento> registrarPagamento(@PathVariable Long id, @Valid @RequestBody PagamentoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.registrarPagamento(id, req));
    }

    @GetMapping("/locatario/{locatarioId}")
    public ResponseEntity<List<Reserva>> listarPorLocatario(@PathVariable Long locatarioId) {
        return ResponseEntity.ok(reservaService.listarPorLocatario(locatarioId));
    }

    @GetMapping("/proprietario/{proprietarioId}")
    public ResponseEntity<List<Reserva>> listarPorProprietario(@PathVariable Long proprietarioId) {
        return ResponseEntity.ok(reservaService.listarPorProprietario(proprietarioId));
    }
}
