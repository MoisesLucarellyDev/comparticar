package com.comparticar.api.dto;

import com.comparticar.api.model.Usuario;
import com.comparticar.api.model.enums.PerfilUsuario;
import com.comparticar.api.model.enums.StatusUsuario;

import java.time.LocalDate;

public record UsuarioResponse(
        Long id,
        String nome,
        String cpf,
        String email,
        String telefone,
        LocalDate dataNascimento,
        PerfilUsuario perfil,
        StatusUsuario status,
        LocalDate dataCadastro,
        String cnhNumero,
        LocalDate cnhValidade,
        String dadosRecebimento
) {
    public static UsuarioResponse fromEntity(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNome(),
                u.getCpf(),
                u.getEmail(),
                u.getTelefone(),
                u.getDataNascimento(),
                u.getPerfil(),
                u.getStatus(),
                u.getDataCadastro(),
                u.getCnhNumero(),
                u.getCnhValidade(),
                u.getDadosRecebimento()
        );
    }
}
