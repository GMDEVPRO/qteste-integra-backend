package com.qtesteintegra.agendamento.dto;

import java.math.BigDecimal;

public record CriarPagamentoRequest(Long agendamentoId, Long usuarioId, BigDecimal valor) {
}
