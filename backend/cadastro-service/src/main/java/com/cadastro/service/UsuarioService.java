package com.cadastro.service;

import com.cadastro.dto.UsuarioRequest;
import com.cadastro.dto.UsuarioResponse;
import com.cadastro.entity.Usuario;
import com.cadastro.exception.UsuarioException;
import com.cadastro.integration.EmailClient;
import com.cadastro.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmailClient emailClient;
    private final String emailDestino;

    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    public UsuarioService(UsuarioRepository usuarioRepository,
                          EmailClient emailClient,
                          @Value("${lembra.email-destino}") String emailDestino) {
        this.usuarioRepository = usuarioRepository;
        this.emailClient = emailClient;
        this.emailDestino = emailDestino;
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

    public void notificarAniversariantesDeHoje() {
        List<Usuario> aniversariantes = listaAniversariantes(null, null); // null = hoje

        if (aniversariantes.isEmpty()) {
            log.info("Nenhum aniversariante hoje, e-mail não enviado.");
            return;
        }

        String lista = aniversariantes.stream()
                .map(Usuario::getNome)
                .collect(Collectors.joining("\n- ", "- ", ""));

        String assunto = "Aniversariantes de hoje (" + aniversariantes.size() + ")";
        String texto = "Hoje fazem aniversário:\n" + lista;

        try {
            emailClient.enviar(emailDestino, assunto, texto);
        } catch (RestClientException e) {
            log.error("Não foi possível enviar o e-mail de aniversariantes: {}", e.getMessage());
        }
    }


}
