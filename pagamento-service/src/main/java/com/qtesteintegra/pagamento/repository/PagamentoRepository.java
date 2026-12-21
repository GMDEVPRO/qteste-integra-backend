package com.qtesteintegra.pagamento.repository;

import com.qtesteintegra.pagamento.entity.PagamentoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PagamentoRepository extends JpaRepository<PagamentoEntity, Long> {
    Optional<PagamentoEntity> findByAgendamentoId(Long agendamentoId);
    Optional<PagamentoEntity> findByReferenciaExterna(String referenciaExterna);
}
