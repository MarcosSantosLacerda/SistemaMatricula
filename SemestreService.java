package com.universidade.matriculas.service;

import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.*;
import com.universidade.matriculas.repository.*;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class SemestreService {
    private final SemestreRepository semestres;
    private final DisciplinaRepository disciplinas;
    private final MatriculaRepository matriculas;

    public SemestreService(SemestreRepository semestres, DisciplinaRepository disciplinas, MatriculaRepository matriculas) {
        this.semestres = semestres; this.disciplinas = disciplinas; this.matriculas = matriculas;
    }

    public List<Semestre> listar() { return semestres.findAll(); }

    public Semestre criar(Semestre s) {
        if (s.getFimMatricula().isBefore(s.getInicioMatricula()))
            throw new RegraNegocioException("O fim do período deve ser posterior ao início");
        s.setId(null);
        s.setMatriculasEncerradas(false);
        return semestres.save(s);
    }

    /**
     * Fecha o período de matrículas. Disciplinas com pelo menos 3 inscritos ficam ATIVAS;
     * as demais são CANCELADAS (e suas matrículas também).
     */
    public Semestre encerrarPeriodo(String id) {
        Semestre s = semestres.findById(id).orElseThrow(() -> new NoSuchElementException("Semestre não encontrado"));
        if (s.isMatriculasEncerradas()) throw new RegraNegocioException("Período já encerrado");
        for (Disciplina d : disciplinas.findBySemestreId(id)) {
            List<Matricula> ativas = matriculas.findByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
            if (d.atingiuMinimo(ativas.size())) {
                d.setStatus(StatusDisciplina.ATIVA);
            } else {
                d.setStatus(StatusDisciplina.CANCELADA);
                ativas.forEach(m -> m.setStatus(StatusMatricula.CANCELADA));
                matriculas.saveAll(ativas);
            }
            disciplinas.save(d);
        }
        s.setMatriculasEncerradas(true);
        return semestres.save(s);
    }
}
