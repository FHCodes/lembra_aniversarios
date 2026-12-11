package com.cadastro.controller;

import com.cadastro.dto.UsuarioRequest;
import com.cadastro.dto.UsuarioResponse;
import com.cadastro.entity.Usuario;
import com.cadastro.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class CadastroController {

    private final UsuarioService usuarioService;

    public CadastroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<Usuario> cadastrar(@Valid @RequestBody UsuarioRequest request) {
        Usuario usuario = usuarioService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario); // 201
    }

    @PostMapping("/aniversariantes/notificar")
    public ResponseEntity<Void> notificarAniversariantes() {
        usuarioService.notificarAniversariantesDeHoje();
        return ResponseEntity.noContent().build(); // 204
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos()); // 200
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> update(@PathVariable Long id,
                                          @Valid @RequestBody UsuarioRequest request) {
        Usuario usuario = usuarioService.atualizar(id, request);
        return ResponseEntity.ok(usuario); // 200
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        usuarioService.deletar(id);
        return ResponseEntity.noContent().build(); // 204
    }

    @GetMapping("/aniversariantes")
    public ResponseEntity<List<Usuario>> listaAniversariantes(
            @RequestParam(required = false) Integer dia,
            @RequestParam(required = false) Integer mes) {
        return ResponseEntity.ok(usuarioService.listaAniversariantes(dia, mes)); // 200
    }
}
