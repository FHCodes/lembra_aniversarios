package com.cadastro.dto;

import com.cadastro.entity.Usuario;

public record UsuarioResponse(
        Long id,
        String nome,
        Integer diaAniversario,
        Integer mesAniversario
) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getDiaAniversario(),
                usuario.getMesAniversario()
        );
    }
}
