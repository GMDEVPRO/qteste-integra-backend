package com.qtesteintegra.usuario.lead;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository repository;

    public LeadCriadoResponse criar(LeadRequest req) {
        var l = new LeadEntity();
        l.setNome(req.nome().trim());
        l.setEmail(req.email() == null ? "" : req.email().trim().toLowerCase());
        l.setWhatsapp(normalizarWhatsapp(req.whatsapp()));
        l.setEmpresa(limpar(req.empresa()));
        l.setProvedor(limpar(req.provedor()));
        l.setInteresse(limpar(req.interesse()));
        l.setMensagem(limpar(req.mensagem()));
        l.setConsentimentoLgpdEm(LocalDateTime.now());
        return new LeadCriadoResponse(repository.save(l).getId());
    }

    public List<LeadResponse> listar() {
        return repository.findAllByOrderByCriadoEmDesc().stream().map(LeadResponse::from).toList();
    }

    public LeadResponse buscar(Long id) {
        return repository.findById(id).map(LeadResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lead não encontrado"));
    }

    /** Fica so com digitos e garante o DDI do Brasil (55) quando o visitante nao digitou. */
    private String normalizarWhatsapp(String bruto) {
        String digitos = bruto.replaceAll("\\D", "");
        if (digitos.length() == 10 || digitos.length() == 11) {
            digitos = "55" + digitos;
        }
        if (digitos.length() < 12 || digitos.length() > 13) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "WhatsApp inválido. Use DDD + número.");
        }
        return digitos;
    }

    private String limpar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
