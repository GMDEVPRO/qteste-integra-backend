package com.qtesteintegra.agendamento.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BloqueioRequest(@NotNull LocalDate data, String motivo) {
}
