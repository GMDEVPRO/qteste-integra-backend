package com.qtesteintegra.pagamento.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "agendamento", url = "${agendamento.url}")
public interface AgendamentoClient {

    @PostMapping("/agendamentos/{id}/pagamento-aprovado")
    void pagamentoAprovado(@PathVariable("id") Long agendamentoId);
}
