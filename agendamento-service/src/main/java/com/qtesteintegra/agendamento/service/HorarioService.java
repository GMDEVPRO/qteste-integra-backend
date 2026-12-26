package com.qtesteintegra.agendamento.service;

import com.qtesteintegra.agendamento.entity.AgendamentoEntity;
import com.qtesteintegra.agendamento.entity.ServicoEntity;
import com.qtesteintegra.agendamento.entity.StatusAgendamento;
import com.qtesteintegra.agendamento.repository.AgendamentoRepository;
import com.qtesteintegra.agendamento.repository.BloqueioRepository;
import com.qtesteintegra.agendamento.repository.DisponibilidadeRepository;
import com.qtesteintegra.agendamento.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.TreeSet;

import static com.qtesteintegra.agendamento.entity.StatusAgendamento.CONFIRMADO;
import static com.qtesteintegra.agendamento.entity.StatusAgendamento.PENDENTE_PAGAMENTO;

/**
 * Calcula os horarios livres: janelas semanais do servico, em grade fixa (ex.: de 30 em 30 minutos),
 * descontando bloqueios e os agendamentos de qualquer servico (voce atende uma pessoa por vez).
 */
@Service
@RequiredArgsConstructor
public class HorarioService {

    private static final List<StatusAgendamento> OCUPAM_HORARIO = List.of(PENDENTE_PAGAMENTO, CONFIRMADO);

    private final ServicoRepository servicoRepository;
    private final DisponibilidadeRepository disponibilidadeRepository;
    private final BloqueioRepository bloqueioRepository;
    private final AgendamentoRepository agendamentoRepository;

    @Value("${agendamento.antecedencia-minima-horas:2}")
    private long antecedenciaHoras;

    @Value("${agendamento.horizonte-dias:30}")
    private long horizonteDias;

    @Value("${agendamento.grade-minutos:30}")
    private long gradeMinutos;

    /** Versao publica: horarios no formato HH:mm. */
    public List<String> listar(Long servicoId, LocalDate data) {
        ServicoEntity servico = servicoRepository.findById(servicoId)
                .filter(ServicoEntity::isAtivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado ou inativo"));
        return horariosLivres(servico, data).stream().map(LocalTime::toString).toList();
    }

    public List<LocalTime> horariosLivres(ServicoEntity servico, LocalDate data) {
        LocalDateTime agora = LocalDateTime.now();
        if (data.isBefore(agora.toLocalDate()) || data.isAfter(agora.toLocalDate().plusDays(horizonteDias))) {
            return List.of();
        }
        if (bloqueioRepository.existsByData(data)) {
            return List.of();
        }
        var janelas = disponibilidadeRepository.findByServicoIdAndDiaSemana(servico.getId(), data.getDayOfWeek());
        if (janelas.isEmpty()) {
            return List.of();
        }

        List<AgendamentoEntity> ocupados = agendamentoRepository.findAtivosNoPeriodo(
                OCUPAM_HORARIO, data.atStartOfDay(), data.plusDays(1).atStartOfDay());

        LocalDateTime primeiroPermitido = agora.plusHours(antecedenciaHoras);
        long duracao = servico.getDuracaoMinutos();
        long passo = Math.max(gradeMinutos, 5);

        var livres = new TreeSet<LocalTime>();
        for (var janela : janelas) {
            LocalDateTime fimJanela = data.atTime(janela.getHoraFim());
            for (LocalDateTime ini = data.atTime(janela.getHoraInicio());
                 !ini.plusMinutes(duracao).isAfter(fimJanela);
                 ini = ini.plusMinutes(passo)) {
                if (ini.isBefore(primeiroPermitido)) {
                    continue;
                }
                if (!conflita(ocupados, ini, ini.plusMinutes(duracao))) {
                    livres.add(ini.toLocalTime());
                }
            }
        }
        return List.copyOf(livres);
    }

    private boolean conflita(List<AgendamentoEntity> ocupados, LocalDateTime ini, LocalDateTime fim) {
        return ocupados.stream().anyMatch(a -> a.getInicio().isBefore(fim) && a.getFim().isAfter(ini));
    }
}
