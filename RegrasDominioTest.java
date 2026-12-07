package com.universidade.matriculas;

import static org.junit.jupiter.api.Assertions.*;

import com.universidade.matriculas.model.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RegrasDominioTest {
    @Test
    void disciplinaPrecisaDeTresAlunosEAceitaNoMaximoSessenta() {
        Disciplina d = new Disciplina();
        assertFalse(d.atingiuMinimo(2));
        assertTrue(d.atingiuMinimo(3));
        assertFalse(d.atingiuMaximo(59));
        assertTrue(d.atingiuMaximo(60));
    }

    @Test
    void periodoDeMatriculaRespeitaDatasEEncerramento() {
        Semestre s = new Semestre();
        s.setInicioMatricula(LocalDate.of(2027, 1, 10));
        s.setFimMatricula(LocalDate.of(2027, 1, 20));
        assertTrue(s.periodoAberto(LocalDate.of(2027, 1, 15)));
        assertFalse(s.periodoAberto(LocalDate.of(2027, 1, 21)));
        s.setMatriculasEncerradas(true);
        assertFalse(s.periodoAberto(LocalDate.of(2027, 1, 15)));
    }
}
