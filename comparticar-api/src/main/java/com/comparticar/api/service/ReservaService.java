package com.comparticar.api.service;

import com.comparticar.api.dto.PagamentoRequest;
import com.comparticar.api.dto.ReservaRequest;
import com.comparticar.api.dto.VistoriaRequest;
import com.comparticar.api.model.Anuncio;
import com.comparticar.api.model.Pagamento;
import com.comparticar.api.model.Reserva;
import com.comparticar.api.model.Usuario;
import com.comparticar.api.model.Veiculo;
import com.comparticar.api.model.Vistoria;
import com.comparticar.api.model.enums.PerfilUsuario;
import com.comparticar.api.model.enums.StatusAnuncio;
import com.comparticar.api.model.enums.StatusPagamento;
import com.comparticar.api.model.enums.StatusReserva;
import com.comparticar.api.model.enums.StatusUsuario;
import com.comparticar.api.model.enums.TipoVistoria;
import com.comparticar.api.repository.PagamentoRepository;
import com.comparticar.api.repository.PeriodoIndisponivelRepository;
import com.comparticar.api.repository.ReservaRepository;
import com.comparticar.api.repository.VeiculoRepository;
import com.comparticar.api.repository.VistoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;

@Service
public class ReservaService {

    private static final BigDecimal TAXA_SERVICO_PERCENTUAL = new BigDecimal("0.10");

    private final ReservaRepository reservaRepository;
    private final AnuncioService anuncioService;
    private final UsuarioService usuarioService;
    private final PeriodoIndisponivelRepository periodoIndisponivelRepository;
    private final VistoriaRepository vistoriaRepository;
    private final PagamentoRepository pagamentoRepository;
    private final VeiculoRepository veiculoRepository;

    public ReservaService(
            ReservaRepository reservaRepository,
            AnuncioService anuncioService,
            UsuarioService usuarioService,
            PeriodoIndisponivelRepository periodoIndisponivelRepository,
            VistoriaRepository vistoriaRepository,
            PagamentoRepository pagamentoRepository,
            VeiculoRepository veiculoRepository
    ) {
        this.reservaRepository = reservaRepository;
        this.anuncioService = anuncioService;
        this.usuarioService = usuarioService;
        this.periodoIndisponivelRepository = periodoIndisponivelRepository;
        this.vistoriaRepository = vistoriaRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional
    public Reserva solicitar(ReservaRequest req) {
        Anuncio anuncio = anuncioService.buscarPorId(req.anuncioId());
        Usuario locatario = usuarioService.buscarEntidadePorId(req.locatarioId());

        if (anuncio.getStatus() != StatusAnuncio.ATIVO || !anuncio.getVeiculo().isAtivo()) {
            throw new IllegalArgumentException("Anúncio ou veículo não está disponível.");
        }
        if (locatario.getStatus() == StatusUsuario.SUSPENSO) {
            throw new IllegalStateException("Usuário suspenso não pode solicitar reservas.");
        }
        if (locatario.getPerfil() != PerfilUsuario.LOCATARIO) {
            throw new IllegalArgumentException("Apenas usuários com perfil LOCATARIO podem solicitar reservas.");
        }
        if (anuncio.getVeiculo().getProprietario().getId().equals(locatario.getId())) {
            throw new IllegalArgumentException("O proprietário não pode reservar o próprio veículo.");
        }

        int idade = Period.between(locatario.getDataNascimento(), LocalDate.now()).getYears();
        if (idade < 21) {
            throw new IllegalArgumentException("É necessário ter 21 anos ou mais para solicitar reservas.");
        }
        if (locatario.getCnhValidade() == null || locatario.getCnhValidade().isBefore(req.dataDevolucao().toLocalDate())) {
            throw new IllegalArgumentException("CNH ausente ou inválida para o período da reserva.");
        }
        if (!req.dataDevolucao().isAfter(req.dataRetirada())) {
            throw new IllegalArgumentException("Data de devolução deve ser posterior à data de retirada.");
        }

        Long veiculoId = anuncio.getVeiculo().getId();
        List<StatusReserva> bloqueantes = List.of(StatusReserva.APROVADA, StatusReserva.EM_ANDAMENTO);
        boolean temReserva = reservaRepository.existeReservaSobreposta(veiculoId, bloqueantes, req.dataRetirada(), req.dataDevolucao());
        boolean temBloqueio = periodoIndisponivelRepository.existeBloqueioSobreposto(veiculoId, req.dataRetirada(), req.dataDevolucao());
        if (temReserva || temBloqueio) {
            throw new IllegalArgumentException("Veículo indisponível para o período solicitado.");
        }

        long horas = Duration.between(req.dataRetirada(), req.dataDevolucao()).toHours();
        int diarias = (int) Math.max(1, (horas + 23) / 24);

        BigDecimal valorDiaria = anuncio.getValorDiaria().setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = valorDiaria.multiply(BigDecimal.valueOf(diarias)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxa = subtotal.multiply(TAXA_SERVICO_PERCENTUAL).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(taxa).setScale(2, RoundingMode.HALF_UP);

        Reserva r = new Reserva();
        r.setAnuncio(anuncio);
        r.setLocatario(locatario);
        r.setDataRetirada(req.dataRetirada());
        r.setDataDevolucao(req.dataDevolucao());
        r.setNumeroDiarias(diarias);
        r.setValorDiaria(valorDiaria);
        r.setValorTotal(total);
        r.setStatus(StatusReserva.PENDENTE);
        r.setDataSolicitacao(LocalDateTime.now());

        return reservaRepository.save(r);
    }

    @Transactional
    public Reserva aprovar(Long reservaId) {
        Reserva r = buscarPorId(reservaId);
        if (r.getStatus() != StatusReserva.PENDENTE) {
            throw new IllegalStateException("Apenas reservas PENDENTES podem ser aprovadas.");
        }

        Long veiculoId = r.getAnuncio().getVeiculo().getId();
        List<StatusReserva> bloqueantes = List.of(StatusReserva.APROVADA, StatusReserva.EM_ANDAMENTO);
        boolean conflito = reservaRepository.existeReservaSobreposta(veiculoId, bloqueantes, r.getDataRetirada(), r.getDataDevolucao());
        boolean bloqueio = periodoIndisponivelRepository.existeBloqueioSobreposto(veiculoId, r.getDataRetirada(), r.getDataDevolucao());
        if (conflito || bloqueio) {
            throw new IllegalStateException("Existe conflito de datas/bloqueio; não é possível aprovar.");
        }

        r.setStatus(StatusReserva.APROVADA);
        Reserva salva = reservaRepository.save(r);

        List<Reserva> pendentesConflitantes = reservaRepository.buscarPendentesSobrepostas(
                veiculoId, salva.getId(), salva.getDataRetirada(), salva.getDataDevolucao()
        );
        for (Reserva pendente : pendentesConflitantes) {
            pendente.setStatus(StatusReserva.RECUSADA);
            reservaRepository.save(pendente);
        }

        return salva;
    }

    @Transactional
    public Reserva recusar(Long reservaId) {
        Reserva r = buscarPorId(reservaId);
        if (r.getStatus() != StatusReserva.PENDENTE) {
            throw new IllegalStateException("Apenas reservas PENDENTES podem ser recusadas.");
        }
        r.setStatus(StatusReserva.RECUSADA);
        return reservaRepository.save(r);
    }

    @Transactional
    public Reserva cancelar(Long reservaId) {
        Reserva r = buscarPorId(reservaId);
        if (r.getStatus() != StatusReserva.PENDENTE && r.getStatus() != StatusReserva.APROVADA) {
            throw new IllegalStateException("Apenas reservas PENDENTES ou APROVADAS podem ser canceladas.");
        }
        r.setStatus(StatusReserva.CANCELADA);
        return reservaRepository.save(r);
    }

    @Transactional
    public Vistoria registrarRetirada(Long reservaId, VistoriaRequest req) {
        Reserva r = buscarPorId(reservaId);
        if (r.getStatus() != StatusReserva.APROVADA) {
            throw new IllegalStateException("A retirada só pode ser registrada para reserva APROVADA.");
        }

        Veiculo v = r.getAnuncio().getVeiculo();
        v.setQuilometragem(Math.max(v.getQuilometragem(), req.quilometragem()));
        veiculoRepository.save(v);

        Vistoria vistoria = new Vistoria();
        vistoria.setReserva(r);
        vistoria.setTipo(TipoVistoria.RETIRADA);
        vistoria.setDataHora(LocalDateTime.now());
        vistoria.setQuilometragem(req.quilometragem());
        vistoria.setNivelCombustivel(req.nivelCombustivel());
        vistoria.setObservacoes(req.observacoes());

        r.setStatus(StatusReserva.EM_ANDAMENTO);
        reservaRepository.save(r);

        return vistoriaRepository.save(vistoria);
    }

    @Transactional
    public Vistoria registrarDevolucao(Long reservaId, VistoriaRequest req) {
        Reserva r = buscarPorId(reservaId);
        if (r.getStatus() != StatusReserva.EM_ANDAMENTO) {
            throw new IllegalStateException("A devolução só pode ser registrada para reserva EM_ANDAMENTO.");
        }

        Veiculo v = r.getAnuncio().getVeiculo();
        if (req.quilometragem() < v.getQuilometragem()) {
            throw new IllegalArgumentException("Quilometragem na devolução não pode ser menor que a atual do veículo.");
        }
        v.setQuilometragem(req.quilometragem());
        veiculoRepository.save(v);

        LocalDateTime agora = LocalDateTime.now();
        long minutosAtraso = Duration.between(r.getDataDevolucao(), agora).toMinutes();
        if (minutosAtraso > 60) {
            long horasAtraso = minutosAtraso / 60;
            long diariasExtras = Math.max(1, (horasAtraso + 23) / 24);
            BigDecimal multaExtra = r.getValorDiaria().multiply(BigDecimal.valueOf(diariasExtras)).setScale(2, RoundingMode.HALF_UP);
            r.setValorTotal(r.getValorTotal().add(multaExtra).setScale(2, RoundingMode.HALF_UP));
        }

        Vistoria vistoria = new Vistoria();
        vistoria.setReserva(r);
        vistoria.setTipo(TipoVistoria.DEVOLUCAO);
        vistoria.setDataHora(agora);
        vistoria.setQuilometragem(req.quilometragem());
        vistoria.setNivelCombustivel(req.nivelCombustivel());
        vistoria.setObservacoes(req.observacoes());

        r.setStatus(StatusReserva.CONCLUIDA);
        reservaRepository.save(r);

        return vistoriaRepository.save(vistoria);
    }

    @Transactional
    public Pagamento registrarPagamento(Long reservaId, PagamentoRequest req) {
        Reserva r = buscarPorId(reservaId);
        if (r.getStatus() == StatusReserva.CANCELADA || r.getStatus() == StatusReserva.RECUSADA || r.getStatus() == StatusReserva.EXPIRADA) {
            throw new IllegalStateException("Não é possível pagar uma reserva cancelada, recusada ou expirada.");
        }

        Pagamento pg = new Pagamento();
        pg.setReserva(r);
        pg.setValor(r.getValorTotal());
        pg.setForma(req.forma());
        pg.setStatus(StatusPagamento.CONFIRMADO);
        pg.setDataPagamento(LocalDateTime.now());

        if (r.getStatus() == StatusReserva.PENDENTE) {
            aprovar(r.getId());
        }

        return pagamentoRepository.save(pg);
    }

    public List<Reserva> listarPorLocatario(Long locatarioId) {
        return reservaRepository.findByLocatarioIdOrderByDataSolicitacaoDesc(locatarioId);
    }

    public List<Reserva> listarPorProprietario(Long proprietarioId) {
        return reservaRepository.findByAnuncioVeiculoProprietarioIdOrderByDataSolicitacaoDesc(proprietarioId);
    }

    public Reserva buscarPorId(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada com id: " + id));
    }
}
