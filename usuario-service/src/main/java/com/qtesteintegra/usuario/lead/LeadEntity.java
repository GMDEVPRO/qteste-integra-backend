package com.qtesteintegra.usuario.lead;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Contato vindo do formulario do site. Nao e uma conta: nao tem senha nem endereco. */
@Entity
@Table(name = "leads")
@Getter
@Setter
@NoArgsConstructor
public class LeadEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 160)
    private String email;

    /** Somente digitos, com DDI (ex.: 5511999998888), pronto para wa.me. */
    @Column(nullable = false, length = 20)
    private String whatsapp;

    @Column(length = 120)
    private String empresa;

    @Column(length = 60)
    private String provedor;

    @Column(length = 60)
    private String interesse;

    @Column(length = 2000)
    private String mensagem;

    /** Quando o visitante aceitou a politica de privacidade (LGPD). */
    @Column(name = "consentimento_lgpd_em", nullable = false)
    private LocalDateTime consentimentoLgpdEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void aoCriar() {
        this.criadoEm = LocalDateTime.now();
    }
}
