package com.qtesteintegra.agendamento.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Garante no proprio banco que dois agendamentos ativos nunca se sobreponham, mesmo com
 * requisicoes simultaneas e servicos de duracoes diferentes (agenda unica).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RestricaoAgendaInicializador implements ApplicationRunner {

    private static final String NOME = "ex_agendamentos_sem_sobreposicao";

    private final DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) {
        try (Connection c = dataSource.getConnection(); Statement st = c.createStatement()) {
            try (ResultSet rs = st.executeQuery("select count(*) from pg_constraint where conname = '" + NOME + "'")) {
                rs.next();
                if (rs.getInt(1) > 0) {
                    return;
                }
            }
            st.execute("alter table agendamentos add constraint " + NOME
                    + " exclude using gist (tsrange(inicio, fim) with &&) where (chave_slot is not null)");
            log.info("Restrição de agenda única criada: {}", NOME);
        } catch (Exception e) {
            log.warn("Não foi possível criar a restrição de agenda única. Se houver agendamentos de teste "
                    + "sobrepostos, apague-os e reinicie. Motivo: {}", e.getMessage());
        }
    }
}
