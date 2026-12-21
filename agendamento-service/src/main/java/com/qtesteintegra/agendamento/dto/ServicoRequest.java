package com.qtesteintegra.agendamento.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/** Preco zero = servico gratuito (confirmado na hora, sem pagamento). */
public record ServicoRequest(
        @NotBlank String nome,
        String descricao,
        @NotNull @Positive Integer duracaoMinutos,
        @NotNull @PositiveOrZero BigDecimal preco) {
}
