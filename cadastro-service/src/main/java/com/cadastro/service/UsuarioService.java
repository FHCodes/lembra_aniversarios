package com.cadastro.service;

import com.cadastro.dto.UsuarioRequest;
import com.cadastro.dto.UsuarioResponse;
import com.cadastro.entity.Usuario;
import com.cadastro.exception.UsuarioException;
import com.cadastro.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario cadastrar(UsuarioRequest request) {
        Usuario usuario = new Usuario(request.nome(), request.diaAniversario(), request.mesAniversario());
        return usuarioRepository.save(usuario);
    }

    public Usuario atualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscarPorId(id);
        usuario.setNome(request.nome());
        usuario.setDiaAniversario(request.diaAniversario());
        usuario.setMesAniversario(request.mesAniversario());
        return usuarioRepository.save(usuario);
    }

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponse::from)
                .toList();
    }

    public void deletar(Long id) {
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }

    // Sem parâmetros, lista os aniversariantes de hoje
    public List<Usuario> listaAniversariantes(Integer dia, Integer mes) {
        LocalDate hoje = LocalDate.now();
        int diaBusca = (dia != null) ? dia : hoje.getDayOfMonth();
        int mesBusca = (mes != null) ? mes : hoje.getMonthValue();
        return usuarioRepository.findByDiaAniversarioAndMesAniversario(diaBusca, mesBusca);
    }

    private Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new UsuarioException("Usuário não encontrado: " + id));
    }
}
