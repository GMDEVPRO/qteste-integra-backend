package com.qtesteintegra.agendamento.service;

import com.qtesteintegra.agendamento.dto.ServicoRequest;
import com.qtesteintegra.agendamento.dto.ServicoResponse;
import com.qtesteintegra.agendamento.entity.ServicoEntity;
import com.qtesteintegra.agendamento.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoService {

    private final ServicoRepository repository;

    public ServicoResponse criar(ServicoRequest req) {
        var s = new ServicoEntity();
        s.setNome(req.nome());
        s.setDescricao(req.descricao());
        s.setDuracaoMinutos(req.duracaoMinutos());
        s.setPreco(req.preco());
        return ServicoResponse.from(repository.save(s));
    }

    public List<ServicoResponse> listarAtivos() {
        return repository.findByAtivoTrue().stream().map(ServicoResponse::from).toList();
    }
}
