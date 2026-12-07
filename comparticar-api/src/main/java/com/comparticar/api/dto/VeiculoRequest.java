package com.comparticar.api.dto;

import com.comparticar.api.model.enums.Cambio;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VeiculoRequest(
        @NotNull Long proprietarioId,
        @NotBlank String placa,
        @NotBlank String marca,
        @NotBlank String modelo,
        @Min(1950) int ano,
        @NotBlank String cor,
        @NotNull Cambio cambio,
        @NotBlank String combustivel,
        @Min(1) int lugares,
        @Min(0) int quilometragem
) {}
