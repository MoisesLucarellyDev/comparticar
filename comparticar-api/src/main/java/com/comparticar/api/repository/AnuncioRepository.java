package com.comparticar.api.repository;

import com.comparticar.api.model.Anuncio;
import com.comparticar.api.model.enums.StatusAnuncio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {
    List<Anuncio> findByStatus(StatusAnuncio status);
    List<Anuncio> findByStatusAndCidadeIgnoreCaseContaining(StatusAnuncio status, String cidade);
    boolean existsByVeiculoIdAndStatus(Long veiculoId, StatusAnuncio status);
}
