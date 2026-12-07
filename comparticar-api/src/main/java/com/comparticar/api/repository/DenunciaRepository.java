package com.comparticar.api.repository;

import com.comparticar.api.model.Denuncia;
import com.comparticar.api.model.enums.StatusDenuncia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DenunciaRepository extends JpaRepository<Denuncia, Long> {
    List<Denuncia> findByStatus(StatusDenuncia status);
}
