package com.qtesteintegra.agendamento.controller;

import com.qtesteintegra.agendamento.service.HorarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/horarios")
@RequiredArgsConstructor
public class HorarioController {

    private final HorarioService service;

    /** Publico. Ex.: GET /horarios?servicoId=1&data=2026-12-22 devolve ["14:00","15:10"]. */
    @GetMapping
    public List<String> listar(@RequestParam Long servicoId,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return service.listar(servicoId, data);
    }
}
