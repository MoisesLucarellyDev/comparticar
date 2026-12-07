package com.comparticar.api.repository;

import com.comparticar.api.model.Avaliacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {
    List<Avaliacao> findByAvaliadoId(Long avaliadoId);
    boolean existsByReservaIdAndAutorId(Long reservaId, Long autorId);
}
