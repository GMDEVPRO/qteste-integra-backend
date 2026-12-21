package com.qtesteintegra.usuario.lead;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leads")
@RequiredArgsConstructor
public class LeadController {

    private final LeadService service;
    private final LeadAdminGuard adminGuard;

    /** Publico: chamado pelo formulario do site. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeadCriadoResponse criar(@RequestBody @Valid LeadRequest req) {
        return service.criar(req);
    }

    /** Administracao: exige o header X-Admin-Key. */
    @GetMapping
    public List<LeadResponse> listar(@RequestHeader(value = "X-Admin-Key", required = false) String chave) {
        adminGuard.exigir(chave);
        return service.listar();
    }

    @GetMapping("/{id}")
    public LeadResponse buscar(@RequestHeader(value = "X-Admin-Key", required = false) String chave,
                               @PathVariable Long id) {
        adminGuard.exigir(chave);
        return service.buscar(id);
    }
}
