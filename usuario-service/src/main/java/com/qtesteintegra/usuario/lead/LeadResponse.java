package com.qtesteintegra.usuario.lead;

import java.time.LocalDateTime;

public record LeadResponse(
        Long id,
        String nome,
        String email,
        String whatsapp,
        String empresa,
        String provedor,
        String interesse,
        String mensagem,
        LocalDateTime consentimentoLgpdEm,
        LocalDateTime criadoEm) {

    public static LeadResponse from(LeadEntity l) {
        return new LeadResponse(l.getId(), l.getNome(), l.getEmail(), l.getWhatsapp(), l.getEmpresa(),
                l.getProvedor(), l.getInteresse(), l.getMensagem(), l.getConsentimentoLgpdEm(), l.getCriadoEm());
    }
}
