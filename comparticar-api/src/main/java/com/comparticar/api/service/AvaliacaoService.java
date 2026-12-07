package com.comparticar.api.service;

import com.comparticar.api.dto.AvaliacaoRequest;
import com.comparticar.api.model.Avaliacao;
import com.comparticar.api.model.Reserva;
import com.comparticar.api.model.Usuario;
import com.comparticar.api.model.enums.StatusReserva;
import com.comparticar.api.repository.AvaliacaoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final ReservaService reservaService;
    private final UsuarioService usuarioService;

    public AvaliacaoService(AvaliacaoRepository avaliacaoRepository, ReservaService reservaService, UsuarioService usuarioService) {
        this.avaliacaoRepository = avaliacaoRepository;
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
    }

    public Avaliacao criar(AvaliacaoRequest req) {
        Reserva r = reservaService.buscarPorId(req.reservaId());
        if (r.getStatus() != StatusReserva.CONCLUIDA) {
            throw new IllegalStateException("A avaliação só pode ser feita após a conclusão da reserva.");
        }
        if (avaliacaoRepository.existsByReservaIdAndAutorId(req.reservaId(), req.autorId())) {
            throw new IllegalArgumentException("Você já avaliou esta reserva.");
        }

        Usuario autor = usuarioService.buscarEntidadePorId(req.autorId());
        Usuario avaliado = usuarioService.buscarEntidadePorId(req.avaliadoId());

        Avaliacao av = new Avaliacao();
        av.setReserva(r);
        av.setAutor(autor);
        av.setAvaliado(avaliado);
        av.setNota(req.nota());
        av.setComentario(req.comentario());
        av.setData(LocalDate.now());

        return avaliacaoRepository.save(av);
    }

    public List<Avaliacao> listarPorAvaliado(Long usuarioId) {
        return avaliacaoRepository.findByAvaliadoId(usuarioId);
    }
}
