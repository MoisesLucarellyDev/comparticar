package com.comparticar.api.repository;

import com.comparticar.api.model.PeriodoIndisponivel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PeriodoIndisponivelRepository extends JpaRepository<PeriodoIndisponivel, Long> {

    List<PeriodoIndisponivel> findByVeiculoId(Long veiculoId);

    @Query("""
        SELECT COUNT(p) > 0 FROM PeriodoIndisponivel p
        WHERE p.veiculo.id = :veiculoId
          AND p.dataInicio < :fim
          AND p.dataFim > :inicio
    """)
    boolean existeBloqueioSobreposto(
            @Param("veiculoId") Long veiculoId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );
}
