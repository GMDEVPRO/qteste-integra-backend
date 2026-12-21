package com.qtesteintegra.agendamento.dto;

import com.qtesteintegra.agendamento.entity.AgendamentoEntity;
import com.qtesteintegra.agendamento.entity.CanalReuniao;
import com.qtesteintegra.agendamento.entity.StatusAgendamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AgendamentoResponse(
        Long id,
        String codigo,
        Long usuarioId,
        Long servicoId,
        LocalDateTime inicio,
        LocalDateTime fim,
        BigDecimal valor,
        StatusAgendamento status,
        CanalReuniao canal,
        String linkReuniao,
        LocalDateTime criadoEm) {

    public static AgendamentoResponse from(AgendamentoEntity a) {
        return new AgendamentoResponse(a.getId(), a.getCodigo(), a.getUsuarioId(), a.getServico().getId(),
                a.getInicio(), a.getFim(), a.getValor(), a.getStatus(), a.getCanal(), a.getLinkReuniao(), a.getCriadoEm());
    }
}
