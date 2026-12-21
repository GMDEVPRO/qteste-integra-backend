package com.qtesteintegra.agendamento.repository;

import com.qtesteintegra.agendamento.entity.DisponibilidadeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;

public interface DisponibilidadeRepository extends JpaRepository<DisponibilidadeEntity, Long> {
    List<DisponibilidadeEntity> findByServicoIdAndDiaSemana(Long servicoId, DayOfWeek diaSemana);
    List<DisponibilidadeEntity> findByServicoIdOrderByDiaSemanaAscHoraInicioAsc(Long servicoId);
}
