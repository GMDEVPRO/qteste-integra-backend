package com.qtesteintegra.pagamento.dto;

import com.qtesteintegra.pagamento.entity.StatusPagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Corpo que o provedor envia. Aceita apenas APROVADO ou RECUSADO. */
public record WebhookRequest(
        @NotBlank String referenciaExterna,
        @NotNull StatusPagamento status) {
}
