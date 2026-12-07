package com.comparticar.api.dto;

import com.comparticar.api.model.enums.PerfilUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CadastroUsuarioRequest(
        @NotBlank @Size(min = 3, max = 100) String nome,
        @NotBlank String cpf,
        @NotNull LocalDate dataNascimento,
        @NotBlank @Email String email,
        @NotBlank String telefone,
        @NotBlank @Size(min = 8) String senha,
        @NotNull PerfilUsuario perfil,
        String cnhNumero,
        LocalDate cnhValidade,
        String dadosRecebimento
) {}
