package com.qtesteintegra.agendamento.service;

import com.qtesteintegra.agendamento.client.PagamentoClient;
import com.qtesteintegra.agendamento.dto.AgendamentoRequest;
import com.qtesteintegra.agendamento.dto.AgendamentoResponse;
import com.qtesteintegra.agendamento.dto.CriarPagamentoRequest;
import com.qtesteintegra.agendamento.entity.AgendamentoEntity;
import com.qtesteintegra.agendamento.entity.CanalReuniao;
import com.qtesteintegra.agendamento.entity.ServicoEntity;
import com.qtesteintegra.agendamento.repository.AgendamentoRepository;
import com.qtesteintegra.agendamento.repository.ServicoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static com.qtesteintegra.agendamento.entity.StatusAgendamento.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ServicoRepository servicoRepository;
    private final HorarioService horarioService;
    private final PagamentoClient pagamentoClient;

    @Value("${agendamento.expiracao-minutos:15}")
    private long expiracaoMinutos;

    @Value("${agendamento.reuniao-link}")
    private String reuniaoLink;

    public AgendamentoResponse criar(AgendamentoRequest req) {
        ServicoEntity servico = servicoRepository.findById(req.servicoId())
                .filter(ServicoEntity::isAtivo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado ou inativo"));

        LocalDateTime inicio = req.inicio().withSecond(0).withNano(0);

        // O horario precisa estar na agenda: dentro da janela, sem bloqueio, com antecedencia e livre.
        if (!horarioService.horariosLivres(servico, inicio.toLocalDate()).contains(inicio.toLocalTime())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário indisponível");
        }

        boolean gratuito = servico.getPreco().signum() == 0;
        CanalReuniao canal = req.canal() != null ? req.canal() : CanalReuniao.TEAMS;

        var ag = new AgendamentoEntity();
        ag.setUsuarioId(req.usuarioId());
        ag.setServico(servico);
        ag.setInicio(inicio);
        ag.setFim(inicio.plusMinutes(servico.getDuracaoMinutos()));
        ag.setValor(servico.getPreco());
        ag.setChaveSlot(servico.getId() + "|" + inicio);
        ag.setCanal(canal);
        if (gratuito) {
            ag.setStatus(CONFIRMADO);
            ag.setLinkReuniao(linkPara(canal));
        } else {
            ag.setStatus(PENDENTE_PAGAMENTO);
        }

        try {
            ag = agendamentoRepository.saveAndFlush(ag);
        } catch (DataIntegrityViolationException e) {
            // Outra pessoa reservou o mesmo horario no mesmo instante.
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Horário indisponível");
        }

        if (gratuito) {
            return AgendamentoResponse.from(ag);
        }

        try {
            pagamentoClient.criar(new CriarPagamentoRequest(ag.getId(), ag.getUsuarioId(), ag.getValor()));
        } catch (FeignException e) {
            log.error("Falha ao criar cobrança do agendamento {}: {}", ag.getId(), e.getMessage());
            ag.setStatus(CANCELADO);
            ag.setChaveSlot(null);
            agendamentoRepository.save(ag);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Não foi possível criar a cobrança");
        }
        return AgendamentoResponse.from(ag);
    }

    public AgendamentoResponse buscar(Long id) {
        return AgendamentoResponse.from(obter(id));
    }

    public AgendamentoResponse buscarPorCodigo(String codigo) {
        return AgendamentoResponse.from(obterPorCodigo(codigo));
    }

    public List<AgendamentoResponse> listarPorUsuario(Long usuarioId) {
        return agendamentoRepository.findByUsuarioIdOrderByInicioDesc(usuarioId)
                .stream().map(AgendamentoResponse::from).toList();
    }

    /** Chamado pelo pagamento-service. Idempotente. */
    public AgendamentoResponse confirmarPagamento(Long id) {
        var ag = obter(id);
        if (ag.getStatus() == CONFIRMADO) {
            return AgendamentoResponse.from(ag);
        }
        if (ag.getStatus() != PENDENTE_PAGAMENTO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Agendamento " + ag.getStatus() + " não pode ser confirmado");
        }
        ag.setStatus(CONFIRMADO);
        ag.setLinkReuniao(linkPara(ag.getCanal()));
        return AgendamentoResponse.from(agendamentoRepository.save(ag));
    }

    public AgendamentoResponse cancelarPorCodigo(String codigo) {
        var ag = obterPorCodigo(codigo);
        if (ag.getStatus() == CANCELADO) {
            return AgendamentoResponse.from(ag);
        }
        if (ag.getStatus() == EXPIRADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Agendamento já expirado");
        }
        // TODO: se tinha pagamento aprovado, solicitar reembolso ao pagamento-service.
        ag.setStatus(CANCELADO);
        ag.setChaveSlot(null);
        return AgendamentoResponse.from(agendamentoRepository.save(ag));
    }

    @Scheduled(fixedDelay = 60_000)
    public void expirarPendentes() {
        var limite = LocalDateTime.now().minusMinutes(expiracaoMinutos);
        agendamentoRepository.findByStatusAndCriadoEmBefore(PENDENTE_PAGAMENTO, limite).forEach(a -> {
            a.setStatus(EXPIRADO);
            a.setChaveSlot(null);
            agendamentoRepository.save(a);
            log.info("Agendamento {} expirado por falta de pagamento", a.getId());
        });
    }

    /** Teams (ou canal nao informado) leva o link fixo; no WhatsApp o consultor liga, entao nao ha link. */
    private String linkPara(CanalReuniao canal) {
        return canal == CanalReuniao.WHATSAPP ? null : reuniaoLink;
    }

    private AgendamentoEntity obter(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
    }

    private AgendamentoEntity obterPorCodigo(String codigo) {
        return agendamentoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Agendamento não encontrado"));
    }
}
