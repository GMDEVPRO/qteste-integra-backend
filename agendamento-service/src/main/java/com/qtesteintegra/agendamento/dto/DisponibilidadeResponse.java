package com.qtesteintegra.agendamento.dto;

import com.qtesteintegra.agendamento.entity.DisponibilidadeEntity;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record DisponibilidadeResponse(
        Long id,
        Long servicoId,
        DayOfWeek diaSemana,
        LocalTime horaInicio,
        LocalTime horaFim) {

    public static DisponibilidadeResponse from(DisponibilidadeEntity d) {
        return new DisponibilidadeResponse(d.getId(), d.getServico().getId(),
                d.getDiaSemana(), d.getHoraInicio(), d.getHoraFim());
    }
}
