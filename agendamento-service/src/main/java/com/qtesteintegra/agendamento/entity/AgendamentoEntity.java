package com.qtesteintegra.agendamento.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "agendamentos")
@Getter
@Setter
@NoArgsConstructor
public class AgendamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Codigo publico e impossivel de adivinhar, usado pelo visitante para consultar e cancelar. */
    @Column(unique = true, updatable = false, length = 36)
    private String codigo;

    /** Id do usuario no usuario-service (sem FK: cada servico tem seu banco). */
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "servico_id")
    private ServicoEntity servico;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    /** Preco no momento da reserva. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusAgendamento status;

    /**
     * "servicoId|inicio" enquanto o horario esta ocupado; nulo quando cancelado ou expirado.
     * A restricao unica impede duas reservas no mesmo horario, mesmo com requisicoes simultaneas.
     */
    @Column(name = "chave_slot", unique = true)
    private String chaveSlot;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private CanalReuniao canal;

    @Column(name = "link_reuniao")
    private String linkReuniao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void aoCriar() {
        this.criadoEm = LocalDateTime.now();
        if (this.codigo == null) {
            this.codigo = UUID.randomUUID().toString();
        }
    }
}
