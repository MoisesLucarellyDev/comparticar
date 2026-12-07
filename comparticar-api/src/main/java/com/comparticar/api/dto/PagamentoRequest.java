package com.comparticar.api.dto;

import jakarta.validation.constraints.NotBlank;

public record PagamentoRequest(
        @NotBlank String forma
) {}
