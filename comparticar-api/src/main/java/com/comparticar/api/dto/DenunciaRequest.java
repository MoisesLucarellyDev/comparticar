package com.comparticar.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DenunciaRequest(
        @NotNull Long autorId,
        Long anuncioId,
        Long denunciadoId,
        @NotBlank String motivo,
        @NotBlank String descricao
) {}
