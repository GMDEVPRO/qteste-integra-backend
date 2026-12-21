package com.qtesteintegra.pagamento.entity;

public enum StatusPagamento {
    PENDENTE,
    APROVADO,
    RECUSADO,
    /** Pagamento aprovado depois de o agendamento expirar ou ser cancelado. */
    REEMBOLSO_PENDENTE
}
