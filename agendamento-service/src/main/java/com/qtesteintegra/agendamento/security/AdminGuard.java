package com.qtesteintegra.agendamento.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Protecao simples dos endpoints de administracao por chave no header X-Admin-Key. */
@Component
public class AdminGuard {

    @Value("${agendamento.admin-key}")
    private String chave;

    public void exigir(String recebida) {
        if (recebida == null || !MessageDigest.isEqual(
                recebida.getBytes(StandardCharsets.UTF_8),
                chave.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Chave de administração inválida");
        }
    }
}
