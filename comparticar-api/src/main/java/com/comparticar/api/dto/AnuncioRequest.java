package com.comparticar.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record AnuncioRequest(
        @NotNull Long veiculoId,
        @NotBlank String titulo,
        @NotBlank String descricao,
        @NotNull @DecimalMin("0.01") BigDecimal valorDiaria,
        @NotBlank String cidade,
        @NotBlank String bairro,
        String regras,
        List<String> fotos
) {}
