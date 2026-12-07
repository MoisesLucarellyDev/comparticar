package com.comparticar.api.repository;

import com.comparticar.api.model.Reserva;
import com.comparticar.api.model.enums.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByLocatarioIdOrderByDataSolicitacaoDesc(Long locatarioId);

    List<Reserva> findByAnuncioVeiculoProprietarioIdOrderByDataSolicitacaoDesc(Long proprietarioId);

    @Query("""
        SELECT COUNT(r) > 0 FROM Reserva r
        WHERE r.anuncio.veiculo.id = :veiculoId
          AND r.status IN :statuses
          AND r.dataRetirada < :fim
          AND r.dataDevolucao > :inicio
    """)
    boolean existeReservaSobreposta(
            @Param("veiculoId") Long veiculoId,
            @Param("statuses") List<StatusReserva> statuses,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

    @Query("""
        SELECT r FROM Reserva r
        WHERE r.anuncio.veiculo.id = :veiculoId
          AND r.status = com.comparticar.api.model.enums.StatusReserva.PENDENTE
          AND r.id <> :reservaAprovadaId
          AND r.dataRetirada < :fim
          AND r.dataDevolucao > :inicio
    """)
    List<Reserva> buscarPendentesSobrepostas(
            @Param("veiculoId") Long veiculoId,
            @Param("reservaAprovadaId") Long reservaAprovadaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}
