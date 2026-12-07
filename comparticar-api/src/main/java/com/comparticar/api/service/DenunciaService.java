package com.comparticar.api.service;

import com.comparticar.api.dto.DenunciaRequest;
import com.comparticar.api.model.Anuncio;
import com.comparticar.api.model.Denuncia;
import com.comparticar.api.model.Usuario;
import com.comparticar.api.model.enums.StatusDenuncia;
import com.comparticar.api.repository.DenunciaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DenunciaService {

    private final DenunciaRepository denunciaRepository;
    private final UsuarioService usuarioService;
    private final AnuncioService anuncioService;

    public DenunciaService(DenunciaRepository denunciaRepository, UsuarioService usuarioService, AnuncioService anuncioService) {
        this.denunciaRepository = denunciaRepository;
        this.usuarioService = usuarioService;
        this.anuncioService = anuncioService;
    }

    public Denuncia criar(DenunciaRequest req) {
        Usuario autor = usuarioService.buscarEntidadePorId(req.autorId());
        Anuncio anuncio = (req.anuncioId() != null) ? anuncioService.buscarPorId(req.anuncioId()) : null;
        Usuario denunciado = (req.denunciadoId() != null) ? usuarioService.buscarEntidadePorId(req.denunciadoId()) : null;

        Denuncia d = new Denuncia();
        d.setAutor(autor);
        d.setAnuncio(anuncio);
        d.setDenunciado(denunciado);
        d.setMotivo(req.motivo());
        d.setDescricao(req.descricao());
        d.setStatus(StatusDenuncia.ABERTA);
        d.setData(LocalDate.now());

        return denunciaRepository.save(d);
    }

    public List<Denuncia> listar(StatusDenuncia status) {
        if (status != null) {
            return denunciaRepository.findByStatus(status);
        }
        return denunciaRepository.findAll();
    }
}
