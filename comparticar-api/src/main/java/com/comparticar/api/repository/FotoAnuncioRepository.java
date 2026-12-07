package com.comparticar.api.repository;

import com.comparticar.api.model.FotoAnuncio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FotoAnuncioRepository extends JpaRepository<FotoAnuncio, Long> {
    List<FotoAnuncio> findByAnuncioIdOrderByOrdemAsc(Long anuncioId);
}
