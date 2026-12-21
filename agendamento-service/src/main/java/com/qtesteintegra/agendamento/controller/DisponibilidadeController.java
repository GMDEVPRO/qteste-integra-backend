package com.qtesteintegra.agendamento.controller;

import com.qtesteintegra.agendamento.dto.BloqueioRequest;
import com.qtesteintegra.agendamento.dto.BloqueioResponse;
import com.qtesteintegra.agendamento.dto.DisponibilidadeRequest;
import com.qtesteintegra.agendamento.dto.DisponibilidadeResponse;
import com.qtesteintegra.agendamento.security.AdminGuard;
import com.qtesteintegra.agendamento.service.DisponibilidadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Administracao da agenda. Todos os endpoints exigem o header X-Admin-Key. */
@RestController
@RequiredArgsConstructor
public class DisponibilidadeController {

    private final DisponibilidadeService service;
    private final AdminGuard adminGuard;

    @PostMapping("/disponibilidades")
    @ResponseStatus(HttpStatus.CREATED)
    public DisponibilidadeResponse criar(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                                         @RequestBody @Valid DisponibilidadeRequest req) {
        adminGuard.exigir(chave);
        return service.criar(req);
    }

    @GetMapping("/disponibilidades")
    public List<DisponibilidadeResponse> listar(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                                                @RequestParam Long servicoId) {
        adminGuard.exigir(chave);
        return service.listar(servicoId);
    }

    @DeleteMapping("/disponibilidades/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                        @PathVariable Long id) {
        adminGuard.exigir(chave);
        service.remover(id);
    }

    @PostMapping("/bloqueios")
    @ResponseStatus(HttpStatus.CREATED)
    public BloqueioResponse bloquear(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                                     @RequestBody @Valid BloqueioRequest req) {
        adminGuard.exigir(chave);
        return service.bloquear(req);
    }

    @GetMapping("/bloqueios")
    public List<BloqueioResponse> listarBloqueios(@RequestHeader(value = "X-Admin-Key", required = false) String chave) {
        adminGuard.exigir(chave);
        return service.listarBloqueios();
    }

    @DeleteMapping("/bloqueios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerBloqueio(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                                @PathVariable Long id) {
        adminGuard.exigir(chave);
        service.removerBloqueio(id);
    }
}
