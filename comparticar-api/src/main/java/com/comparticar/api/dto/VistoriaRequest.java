package com.comparticar.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record VistoriaRequest(
        @Min(0) int quilometragem,
        @NotBlank String nivelCombustivel,
        String observacoes
) {}
