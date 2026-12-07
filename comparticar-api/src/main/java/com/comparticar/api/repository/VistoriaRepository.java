package com.comparticar.api.repository;

import com.comparticar.api.model.Vistoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VistoriaRepository extends JpaRepository<Vistoria, Long> {
    List<Vistoria> findByReservaId(Long reservaId);
}
