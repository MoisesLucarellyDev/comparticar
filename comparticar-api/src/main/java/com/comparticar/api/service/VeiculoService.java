package com.comparticar.api.service;

import com.comparticar.api.dto.VeiculoRequest;
import com.comparticar.api.model.Usuario;
import com.comparticar.api.model.Veiculo;
import com.comparticar.api.model.enums.PerfilUsuario;
import com.comparticar.api.repository.VeiculoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final UsuarioService usuarioService;

    public VeiculoService(VeiculoRepository veiculoRepository, UsuarioService usuarioService) {
        this.veiculoRepository = veiculoRepository;
        this.usuarioService = usuarioService;
    }

    public Veiculo cadastrar(VeiculoRequest req) {
        Usuario prop = usuarioService.buscarEntidadePorId(req.proprietarioId());
        if (prop.getPerfil() != PerfilUsuario.PROPRIETARIO) {
            throw new IllegalArgumentException("Apenas usuários com perfil PROPRIETARIO podem cadastrar veículos.");
        }
        if (veiculoRepository.existsByPlaca(req.placa().trim().toUpperCase())) {
            throw new IllegalArgumentException("Já existe um veículo cadastrado com esta placa.");
        }
        if (req.ano() > LocalDate.now().getYear() + 1) {
            throw new IllegalArgumentException("Ano do veículo inválido.");
        }

        Veiculo v = new Veiculo();
        v.setProprietario(prop);
        v.setPlaca(req.placa().trim().toUpperCase());
        v.setMarca(req.marca());
        v.setModelo(req.modelo());
        v.setAno(req.ano());
        v.setCor(req.cor());
        v.setCambio(req.cambio());
        v.setCombustivel(req.combustivel());
        v.setLugares(req.lugares());
        v.setQuilometragem(req.quilometragem());
        v.setAtivo(true);

        return veiculoRepository.save(v);
    }

    public List<Veiculo> listarTodos() {
        return veiculoRepository.findAll();
    }

    public List<Veiculo> listarPorProprietario(Long proprietarioId) {
        return veiculoRepository.findByProprietarioId(proprietarioId);
    }

    public Veiculo buscarPorId(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado com id: " + id));
    }
}
