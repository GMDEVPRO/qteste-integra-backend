package com.qtesteintegra.agendamento.service;

import com.qtesteintegra.agendamento.dto.BloqueioRequest;
import com.qtesteintegra.agendamento.dto.BloqueioResponse;
import com.qtesteintegra.agendamento.dto.DisponibilidadeRequest;
import com.qtesteintegra.agendamento.dto.DisponibilidadeResponse;
import com.qtesteintegra.agendamento.entity.BloqueioEntity;
import com.qtesteintegra.agendamento.entity.DisponibilidadeEntity;
import com.qtesteintegra.agendamento.repository.BloqueioRepository;
import com.qtesteintegra.agendamento.repository.DisponibilidadeRepository;
import com.qtesteintegra.agendamento.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Administracao da agenda: janelas semanais e dias bloqueados. */
@Service
@RequiredArgsConstructor
public class DisponibilidadeService {

    private final DisponibilidadeRepository disponibilidadeRepository;
    private final BloqueioRepository bloqueioRepository;
    private final ServicoRepository servicoRepository;

    public DisponibilidadeResponse criar(DisponibilidadeRequest req) {
        var servico = servicoRepository.findById(req.servicoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));
        if (!req.horaFim().isAfter(req.horaInicio())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "horaFim deve ser depois de horaInicio");
        }
        var d = new DisponibilidadeEntity();
        d.setServico(servico);
        d.setDiaSemana(req.diaSemana());
        d.setHoraInicio(req.horaInicio());
        d.setHoraFim(req.horaFim());
        return DisponibilidadeResponse.from(disponibilidadeRepository.save(d));
    }

    public List<DisponibilidadeResponse> listar(Long servicoId) {
        return disponibilidadeRepository.findByServicoIdOrderByDiaSemanaAscHoraInicioAsc(servicoId)
                .stream().map(DisponibilidadeResponse::from).toList();
    }

    public void remover(Long id) {
        if (!disponibilidadeRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Disponibilidade não encontrada");
        }
        disponibilidadeRepository.deleteById(id);
    }

    public BloqueioResponse bloquear(BloqueioRequest req) {
        if (bloqueioRepository.existsByData(req.data())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dia já bloqueado");
        }
        var b = new BloqueioEntity();
        b.setData(req.data());
        b.setMotivo(req.motivo());
        return BloqueioResponse.from(bloqueioRepository.save(b));
    }

    public List<BloqueioResponse> listarBloqueios() {
        return bloqueioRepository.findAllByOrderByData().stream().map(BloqueioResponse::from).toList();
    }

    public void removerBloqueio(Long id) {
        if (!bloqueioRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloqueio não encontrado");
        }
        bloqueioRepository.deleteById(id);
    }
}
