package com.qtesteintegra.agendamento.client;

import com.qtesteintegra.agendamento.dto.CriarPagamentoRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "pagamento", url = "${pagamento.url}")
public interface PagamentoClient {

    @PostMapping("/pagamentos")
    void criar(@RequestBody CriarPagamentoRequest request);
}
