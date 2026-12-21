package com.qtesteintegra.agendamento.controller;

import com.qtesteintegra.agendamento.dto.AgendamentoRequest;
import com.qtesteintegra.agendamento.dto.AgendamentoResponse;
import com.qtesteintegra.agendamento.security.AdminGuard;
import com.qtesteintegra.agendamento.service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService service;
    private final AdminGuard adminGuard;

    // ---------- Publicos (usados pelo site) ----------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoResponse criar(@RequestBody @Valid AgendamentoRequest req) {
        return service.criar(req);
    }

    @GetMapping("/codigo/{codigo}")
    public AgendamentoResponse buscarPorCodigo(@PathVariable String codigo) {
        return service.buscarPorCodigo(codigo);
    }

    @PostMapping("/codigo/{codigo}/cancelar")
    public AgendamentoResponse cancelarPorCodigo(@PathVariable String codigo) {
        return service.cancelarPorCodigo(codigo);
    }

    // ---------- Administracao (header X-Admin-Key) ----------

    @GetMapping("/{id}")
    public AgendamentoResponse buscar(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                                      @PathVariable Long id) {
        adminGuard.exigir(chave);
        return service.buscar(id);
    }

    @GetMapping
    public List<AgendamentoResponse> listarPorUsuario(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                                                      @RequestParam Long usuarioId) {
        adminGuard.exigir(chave);
        return service.listarPorUsuario(usuarioId);
    }

    // ---------- Interno ----------

    /**
     * Chamado pelo pagamento-service. NAO deve ficar acessivel pela internet:
     * no gateway/proxy publico, bloqueie /agendamentos/*&#47;pagamento-aprovado.
     */
    @PostMapping("/{id}/pagamento-aprovado")
    public AgendamentoResponse pagamentoAprovado(@PathVariable Long id) {
        return service.confirmarPagamento(id);
    }
}
