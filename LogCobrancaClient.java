package com.universidade.matriculas.service;

import com.universidade.matriculas.model.*;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Implementação simulada: registra a notificação em log. Troque por um cliente HTTP/mensageria real. */
@Component
public class LogCobrancaClient implements CobrancaClient {
    private static final Logger log = LoggerFactory.getLogger(LogCobrancaClient.class);

    @Override
    public void notificarInscricao(Aluno aluno, Semestre semestre, List<Disciplina> disciplinas) {
        int creditos = disciplinas.stream().mapToInt(Disciplina::getCreditos).sum();
        log.info("[COBRANÇA] Aluno {} ({}) inscrito no semestre {}: {} disciplina(s), {} créditos",
                aluno.getNome(), aluno.getMatricula(), semestre.getRotulo(), disciplinas.size(), creditos);
    }
}
