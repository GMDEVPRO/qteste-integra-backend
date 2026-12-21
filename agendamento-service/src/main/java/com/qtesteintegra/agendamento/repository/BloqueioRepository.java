package com.qtesteintegra.agendamento.repository;

import com.qtesteintegra.agendamento.entity.BloqueioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BloqueioRepository extends JpaRepository<BloqueioEntity, Long> {
    boolean existsByData(LocalDate data);
    List<BloqueioEntity> findAllByOrderByData();
}
