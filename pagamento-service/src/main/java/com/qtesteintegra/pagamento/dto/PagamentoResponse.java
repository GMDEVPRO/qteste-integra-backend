package com.qtesteintegra.pagamento.dto;

import com.qtesteintegra.pagamento.entity.PagamentoEntity;
import com.qtesteintegra.pagamento.entity.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponse(
        Long id,
        Long agendamentoId,
        Long usuarioId,
        BigDecimal valor,
        StatusPagamento status,
        String referenciaExterna,
        LocalDateTime criadoEm) {

    public static PagamentoResponse from(PagamentoEntity p) {
        return new PagamentoResponse(p.getId(), p.getAgendamentoId(), p.getUsuarioId(),
                p.getValor(), p.getStatus(), p.getReferenciaExterna(), p.getCriadoEm());
    }
}
