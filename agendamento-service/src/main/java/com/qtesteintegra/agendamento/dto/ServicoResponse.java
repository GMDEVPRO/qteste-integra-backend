package com.qtesteintegra.agendamento.dto;

import com.qtesteintegra.agendamento.entity.ServicoEntity;

import java.math.BigDecimal;

public record ServicoResponse(
        Long id,
        String nome,
        String descricao,
        Integer duracaoMinutos,
        BigDecimal preco,
        boolean ativo) {

    public static ServicoResponse from(ServicoEntity s) {
        return new ServicoResponse(s.getId(), s.getNome(), s.getDescricao(),
                s.getDuracaoMinutos(), s.getPreco(), s.isAtivo());
    }
}
