package com.qtesteintegra.pagamento.service;

import com.qtesteintegra.pagamento.client.AgendamentoClient;
import com.qtesteintegra.pagamento.dto.CriarPagamentoRequest;
import com.qtesteintegra.pagamento.dto.PagamentoResponse;
import com.qtesteintegra.pagamento.dto.WebhookRequest;
import com.qtesteintegra.pagamento.entity.PagamentoEntity;
import com.qtesteintegra.pagamento.entity.StatusPagamento;
import com.qtesteintegra.pagamento.repository.PagamentoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static com.qtesteintegra.pagamento.entity.StatusPagamento.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class PagamentoService {

    private final PagamentoRepository repository;
    private final AgendamentoClient agendamentoClient;

    /** Idempotente: o mesmo agendamento sempre devolve a mesma cobranca. */
    public PagamentoResponse criar(CriarPagamentoRequest req) {
        return repository.findByAgendamentoId(req.agendamentoId())
                .map(PagamentoResponse::from)
                .orElseGet(() -> {
                    var p = new PagamentoEntity();
                    p.setAgendamentoId(req.agendamentoId());
                    p.setUsuarioId(req.usuarioId());
                    p.setValor(req.valor());
                    p.setStatus(PENDENTE);
                    // TODO: trocar pela chamada ao provedor real (Pix/cartao/mobile money).
                    p.setReferenciaExterna(UUID.randomUUID().toString());
                    return PagamentoResponse.from(repository.save(p));
                });
    }

    public PagamentoResponse buscar(Long id) {
        return PagamentoResponse.from(repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pagamento não encontrado")));
    }

    public PagamentoResponse buscarPorAgendamento(Long agendamentoId) {
        return PagamentoResponse.from(repository.findByAgendamentoId(agendamentoId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pagamento não encontrado")));
    }

    /** Processa o aviso do provedor. Pode chegar repetido: o resultado e sempre o mesmo. */
    public PagamentoResponse processarWebhook(WebhookRequest req) {
        if (req.status() != APROVADO && req.status() != RECUSADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status deve ser APROVADO ou RECUSADO");
        }

        var p = repository.findByReferenciaExterna(req.referenciaExterna())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Referência desconhecida"));

        if (p.getStatus() == PENDENTE) {
            p.setStatus(req.status());
            p = repository.save(p);
        } else if (!statusEquivalente(p.getStatus(), req.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Pagamento já finalizado como " + p.getStatus());
        }

        if (p.getStatus() == APROVADO && !p.isAgendamentoNotificado()) {
            p = notificarAgendamento(p);
        }
        return PagamentoResponse.from(p);
    }

    private PagamentoEntity notificarAgendamento(PagamentoEntity p) {
        try {
            agendamentoClient.pagamentoAprovado(p.getAgendamentoId());
        } catch (FeignException.Conflict e) {
            // Agendamento expirado ou cancelado: o cliente pagou e nao tem horario.
            log.warn("Pagamento {} aprovado para agendamento {} indisponível: reembolso pendente",
                    p.getId(), p.getAgendamentoId());
            p.setStatus(REEMBOLSO_PENDENTE);
        } catch (FeignException e) {
            // Falha temporaria: o provedor reenvia o webhook e tentamos de novo.
            log.error("Falha ao avisar agendamento {}: {}", p.getAgendamentoId(), e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha ao notificar o agendamento");
        }
        p.setAgendamentoNotificado(true);
        return repository.save(p);
    }

    private boolean statusEquivalente(StatusPagamento atual, StatusPagamento recebido) {
        return atual == recebido || (atual == REEMBOLSO_PENDENTE && recebido == APROVADO);
    }
}
