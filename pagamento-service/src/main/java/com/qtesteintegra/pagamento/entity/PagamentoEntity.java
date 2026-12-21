package com.qtesteintegra.pagamento.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pagamentos", uniqueConstraints = {
        @UniqueConstraint(name = "uk_pagamento_agendamento", columnNames = "agendamento_id"),
        @UniqueConstraint(name = "uk_pagamento_referencia", columnNames = "referencia_externa")
})
@Getter
@Setter
@NoArgsConstructor
public class PagamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agendamento_id", nullable = false)
    private Long agendamentoId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPagamento status;

    /** Id da cobranca no provedor de pagamento (por ora gerado localmente). */
    @Column(name = "referencia_externa", nullable = false, updatable = false)
    private String referenciaExterna;

    @Column(name = "agendamento_notificado", nullable = false)
    private boolean agendamentoNotificado;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist
    void aoCriar() {
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = this.criadoEm;
    }

    @PreUpdate
    void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }
}
