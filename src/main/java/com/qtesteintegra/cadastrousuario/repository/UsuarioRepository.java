package com.qtesteintegra.cadastrousuario.repository;

import com.qtesteintegra.cadastrousuario.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {
    UsuarioEntity findByEmail(String email);

    void deleteByEmail(String email);
}
