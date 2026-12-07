package com.comparticar.api.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record ReservaRequest(
        @NotNull Long anuncioId,
        @NotNull Long locatarioId,
        @NotNull LocalDateTime dataRetirada,
        @NotNull LocalDateTime dataDevolucao
) {}
