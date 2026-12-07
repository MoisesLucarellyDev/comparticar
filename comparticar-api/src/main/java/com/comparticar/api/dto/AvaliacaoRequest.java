package com.comparticar.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AvaliacaoRequest(
        @NotNull Long reservaId,
        @NotNull Long autorId,
        @NotNull Long avaliadoId,
        @Min(1) @Max(5) int nota,
        String comentario
) {}
