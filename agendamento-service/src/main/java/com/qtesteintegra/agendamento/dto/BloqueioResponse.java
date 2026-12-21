package com.qtesteintegra.agendamento.dto;

import com.qtesteintegra.agendamento.entity.BloqueioEntity;

import java.time.LocalDate;

public record BloqueioResponse(Long id, LocalDate data, String motivo) {

    public static BloqueioResponse from(BloqueioEntity b) {
        return new BloqueioResponse(b.getId(), b.getData(), b.getMotivo());
    }
}
