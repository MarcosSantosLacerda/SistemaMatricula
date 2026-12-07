package com.universidade.matriculas.service;

import com.universidade.matriculas.model.*;
import java.util.List;

/** Porta de integração com o Sistema de Cobranças (externo à universidade). */
public interface CobrancaClient {
    void notificarInscricao(Aluno aluno, Semestre semestre, List<Disciplina> disciplinas);
}
