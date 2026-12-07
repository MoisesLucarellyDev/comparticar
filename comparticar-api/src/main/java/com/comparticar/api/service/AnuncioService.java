package com.comparticar.api.service;

import com.comparticar.api.dto.AnuncioRequest;
import com.comparticar.api.model.Anuncio;
import com.comparticar.api.model.FotoAnuncio;
import com.comparticar.api.model.Veiculo;
import com.comparticar.api.model.enums.StatusAnuncio;
import com.comparticar.api.model.enums.StatusReserva;
import com.comparticar.api.repository.AnuncioRepository;
import com.comparticar.api.repository.FotoAnuncioRepository;
import com.comparticar.api.repository.PeriodoIndisponivelRepository;
import com.comparticar.api.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnuncioService {

    private final AnuncioRepository anuncioRepository;
    private final FotoAnuncioRepository fotoAnuncioRepository;
    private final VeiculoService veiculoService;
    private final ReservaRepository reservaRepository;
    private final PeriodoIndisponivelRepository periodoIndisponivelRepository;

    public AnuncioService(
            AnuncioRepository anuncioRepository,
            FotoAnuncioRepository fotoAnuncioRepository,
            VeiculoService veiculoService,
            ReservaRepository reservaRepository,
            PeriodoIndisponivelRepository periodoIndisponivelRepository
    ) {
        this.anuncioRepository = anuncioRepository;
        this.fotoAnuncioRepository = fotoAnuncioRepository;
        this.veiculoService = veiculoService;
        this.reservaRepository = reservaRepository;
        this.periodoIndisponivelRepository = periodoIndisponivelRepository;
    }

    @Transactional
    public Anuncio criar(AnuncioRequest req) {
        Veiculo v = veiculoService.buscarPorId(req.veiculoId());
        if (!v.isAtivo()) {
            throw new IllegalArgumentException("O veículo precisa estar ativo para criar anúncio.");
        }
        if (anuncioRepository.existsByVeiculoIdAndStatus(v.getId(), StatusAnuncio.ATIVO)) {
            throw new IllegalArgumentException("Este veículo já possui um anúncio ativo.");
        }
        if (req.valorDiaria() == null || req.valorDiaria().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor da diária deve ser maior que zero.");
        }

        Anuncio a = new Anuncio();
        a.setVeiculo(v);
        a.setTitulo(req.titulo());
        a.setDescricao(req.descricao());
        a.setValorDiaria(req.valorDiaria());
        a.setCidade(req.cidade());
        a.setBairro(req.bairro());
        a.setRegras(req.regras());
        a.setStatus(StatusAnuncio.ATIVO);
        a.setDataPublicacao(LocalDate.now());

        Anuncio salvo = anuncioRepository.save(a);

        if (req.fotos() != null && !req.fotos().isEmpty()) {
            for (int i = 0; i < req.fotos().size(); i++) {
                FotoAnuncio foto = new FotoAnuncio();
                foto.setAnuncio(salvo);
                foto.setCaminho(req.fotos().get(i));
                foto.setOrdem(i + 1);
                fotoAnuncioRepository.save(foto);
            }
        }

        return salvo;
    }

    public List<Anuncio> buscar(String cidade, LocalDateTime inicio, LocalDateTime fim) {
        List<Anuncio> base = (cidade != null && !cidade.isBlank())
                ? anuncioRepository.findByStatusAndCidadeIgnoreCaseContaining(StatusAnuncio.ATIVO, cidade.trim())
                : anuncioRepository.findByStatus(StatusAnuncio.ATIVO);

        if (inicio == null || fim == null) {
            return base;
        }
        if (!fim.isAfter(inicio)) {
            throw new IllegalArgumentException("Data de devolução deve ser posterior à data de retirada.");
        }

        List<StatusReserva> bloqueantes = List.of(
                StatusReserva.APROVADA,
                StatusReserva.EM_ANDAMENTO
        );

        return base.stream().filter(anuncio -> {
            Long veiculoId = anuncio.getVeiculo().getId();
            boolean temReserva = reservaRepository.existeReservaSobreposta(veiculoId, bloqueantes, inicio, fim);
            boolean temBloqueio = periodoIndisponivelRepository.existeBloqueioSobreposto(veiculoId, inicio, fim);
            return !temReserva && !temBloqueio;
        }).toList();
    }

    public Anuncio buscarPorId(Long id) {
        return anuncioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Anúncio não encontrado com id: " + id));
    }
}
