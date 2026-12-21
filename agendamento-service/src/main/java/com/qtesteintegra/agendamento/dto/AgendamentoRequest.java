package com.qtesteintegra.agendamento.dto;

import com.qtesteintegra.agendamento.entity.CanalReuniao;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AgendamentoRequest(
        @NotNull Long usuarioId,
        @NotNull Long servicoId,
        @NotNull @Future LocalDateTime inicio,
        /** Opcional: TEAMS (padrao) ou WHATSAPP. */
        CanalReuniao canal) {
}
