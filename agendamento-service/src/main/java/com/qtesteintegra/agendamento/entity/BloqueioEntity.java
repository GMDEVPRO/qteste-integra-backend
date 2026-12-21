package com.qtesteintegra.agendamento.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Dia inteiro sem atendimento (feriado, folga, viagem). */
@Entity
@Table(name = "bloqueios")
@Getter
@Setter
@NoArgsConstructor
public class BloqueioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate data;

    private String motivo;
}
