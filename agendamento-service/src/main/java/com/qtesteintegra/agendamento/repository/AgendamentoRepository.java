package com.qtesteintegra.agendamento.repository;

import com.qtesteintegra.agendamento.entity.AgendamentoEntity;
import com.qtesteintegra.agendamento.entity.StatusAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AgendamentoRepository extends JpaRepository<AgendamentoEntity, Long> {

    Optional<AgendamentoEntity> findByCodigo(String codigo);

    @Query("""
            select a from AgendamentoEntity a
            where a.servico.id = :servicoId
              and a.status in :status
              and a.inicio < :ate
              and a.fim > :de
            """)
    List<AgendamentoEntity> findAtivosNoPeriodo(@Param("servicoId") Long servicoId,
                                                @Param("status") Collection<StatusAgendamento> status,
                                                @Param("de") LocalDateTime de,
                                                @Param("ate") LocalDateTime ate);

    List<AgendamentoEntity> findByUsuarioIdOrderByInicioDesc(Long usuarioId);

    List<AgendamentoEntity> findByStatusAndCriadoEmBefore(StatusAgendamento status, LocalDateTime limite);
}
