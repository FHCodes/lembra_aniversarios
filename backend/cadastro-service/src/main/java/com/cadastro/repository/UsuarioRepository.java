package com.cadastro.repository;

import com.cadastro.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findByDiaAniversarioAndMesAniversario(Integer diaAniversario, Integer mesAniversario);
}
