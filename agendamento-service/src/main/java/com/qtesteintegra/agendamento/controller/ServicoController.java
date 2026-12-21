package com.qtesteintegra.agendamento.controller;

import com.qtesteintegra.agendamento.dto.ServicoRequest;
import com.qtesteintegra.agendamento.dto.ServicoResponse;
import com.qtesteintegra.agendamento.security.AdminGuard;
import com.qtesteintegra.agendamento.service.ServicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoService service;
    private final AdminGuard adminGuard;

    /** Administracao: exige o header X-Admin-Key. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicoResponse criar(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                                 @RequestBody @Valid ServicoRequest req) {
        adminGuard.exigir(chave);
        return service.criar(req);
    }

    @GetMapping
    public List<ServicoResponse> listar() {
        return service.listarAtivos();
    }
}
