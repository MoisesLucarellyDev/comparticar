package com.comparticar.api.repository;

import com.comparticar.api.model.Veiculo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VeiculoRepository extends JpaRepository<Veiculo, Long> {
    boolean existsByPlaca(String placa);
    List<Veiculo> findByProprietarioId(Long proprietarioId);
}
