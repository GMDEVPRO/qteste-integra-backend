package com.qtesteintegra.pagamento.controller;

import com.qtesteintegra.pagamento.dto.PagamentoResponse;
import com.qtesteintegra.pagamento.dto.WebhookRequest;
import com.qtesteintegra.pagamento.service.PagamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@RestController
@RequestMapping("/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final PagamentoService service;

    @Value("${pagamento.webhook-secret}")
    private String segredo;

    @PostMapping("/pagamento")
    public PagamentoResponse receber(
            @RequestHeader(value = "X-Webhook-Secret", required = false) String recebido,
            @RequestBody @Valid WebhookRequest req) {
        if (recebido == null || !MessageDigest.isEqual(
                recebido.getBytes(StandardCharsets.UTF_8),
                segredo.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Assinatura inválida");
        }
        return service.processarWebhook(req);
    }
}
