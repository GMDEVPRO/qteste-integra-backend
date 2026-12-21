package com.qtesteintegra.agendamento.repository;

import com.qtesteintegra.agendamento.entity.ServicoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicoRepository extends JpaRepository<ServicoEntity, Long> {
    List<ServicoEntity> findByAtivoTrue();
}
