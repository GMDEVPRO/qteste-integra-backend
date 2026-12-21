package com.qtesteintegra.pagamento.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CriarPagamentoRequest(
        @NotNull Long agendamentoId,
        @NotNull Long usuarioId,
        @NotNull @Positive BigDecimal valor) {
}
