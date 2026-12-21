package com.qtesteintegra.pagamento.controller;

import com.qtesteintegra.pagamento.dto.CriarPagamentoRequest;
import com.qtesteintegra.pagamento.dto.PagamentoResponse;
import com.qtesteintegra.pagamento.service.PagamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService service;

    /** Uso interno: chamado pelo agendamento-service. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResponse criar(@RequestBody @Valid CriarPagamentoRequest req) {
        return service.criar(req);
    }

    @GetMapping("/{id}")
    public PagamentoResponse buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @GetMapping
    public PagamentoResponse buscarPorAgendamento(@RequestParam Long agendamentoId) {
        return service.buscarPorAgendamento(agendamentoId);
    }
}
