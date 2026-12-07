package com.comparticar.api.service;

import com.comparticar.api.dto.CadastroUsuarioRequest;
import com.comparticar.api.dto.LoginRequest;
import com.comparticar.api.dto.UsuarioResponse;
import com.comparticar.api.model.Usuario;
import com.comparticar.api.model.enums.PerfilUsuario;
import com.comparticar.api.model.enums.StatusUsuario;
import com.comparticar.api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse cadastrar(CadastroUsuarioRequest req) {
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }
        if (usuarioRepository.existsByCpf(req.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado.");
        }

        int idade = Period.between(req.dataNascimento(), LocalDate.now()).getYears();
        if (idade < 18) {
            throw new IllegalArgumentException("É necessário ter pelo menos 18 anos para se cadastrar.");
        }

        if (req.perfil() == PerfilUsuario.LOCATARIO) {
            if (req.cnhNumero() == null || req.cnhNumero().isBlank() || req.cnhValidade() == null) {
                throw new IllegalArgumentException("Locatário deve informar número e validade da CNH.");
            }
            if (req.cnhValidade().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("A CNH informada está vencida.");
            }
        }

        Usuario u = new Usuario();
        u.setNome(req.nome());
        u.setCpf(req.cpf());
        u.setDataNascimento(req.dataNascimento());
        u.setEmail(req.email());
        u.setTelefone(req.telefone());
        u.setSenhaHash(passwordEncoder.encode(req.senha()));
        u.setPerfil(req.perfil());
        u.setStatus(StatusUsuario.ATIVO);
        u.setDataCadastro(LocalDate.now());
        u.setCnhNumero(req.cnhNumero());
        u.setCnhValidade(req.cnhValidade());
        u.setDadosRecebimento(req.dadosRecebimento());

        return UsuarioResponse.fromEntity(usuarioRepository.save(u));
    }

    public UsuarioResponse autenticar(LoginRequest req) {
        Usuario u = usuarioRepository.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(req.senha(), u.getSenhaHash())) {
            throw new IllegalArgumentException("E-mail ou senha inválidos.");
        }

        if (u.getStatus() == StatusUsuario.SUSPENSO) {
            throw new IllegalStateException("Usuário suspenso. Entre em contato com a administração.");
        }

        return UsuarioResponse.fromEntity(u);
    }

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream().map(UsuarioResponse::fromEntity).toList();
    }

    public Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado com id: " + id));
    }
}
