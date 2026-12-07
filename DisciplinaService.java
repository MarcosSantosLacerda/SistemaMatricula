package com.universidade.matriculas.service;

import com.universidade.matriculas.dto.Dtos.DisciplinaResponse;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.*;
import com.universidade.matriculas.repository.*;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class DisciplinaService {
    private final DisciplinaRepository disciplinas;
    private final CursoRepository cursos;
    private final SemestreRepository semestres;
    private final UsuarioRepository usuarios;
    private final MatriculaRepository matriculas;

    public DisciplinaService(DisciplinaRepository disciplinas, CursoRepository cursos, SemestreRepository semestres,
                             UsuarioRepository usuarios, MatriculaRepository matriculas) {
        this.disciplinas = disciplinas; this.cursos = cursos; this.semestres = semestres;
        this.usuarios = usuarios; this.matriculas = matriculas;
    }

    public List<DisciplinaResponse> listar(String semestreId) {
        List<Disciplina> lista = semestreId == null ? disciplinas.findAll() : disciplinas.findBySemestreId(semestreId);
        return lista.stream().map(this::toResponse).toList();
    }

    public List<DisciplinaResponse> doProfessor(String professorId) {
        return disciplinas.findByProfessorId(professorId).stream().map(this::toResponse).toList();
    }

    public DisciplinaResponse criar(Disciplina d) {
        d.setId(null);
        d.setStatus(StatusDisciplina.ABERTA);
        return toResponse(disciplinas.save(validar(d)));
    }

    public DisciplinaResponse atualizar(String id, Disciplina novo) {
        Disciplina d = buscar(id);
        d.setCodigo(novo.getCodigo());
        d.setNome(novo.getNome());
        d.setCreditos(novo.getCreditos());
        d.setCursoId(novo.getCursoId());
        d.setProfessorId(novo.getProfessorId());
        d.setSemestreId(novo.getSemestreId());
        return toResponse(disciplinas.save(validar(d)));
    }

    public void remover(String id) {
        if (matriculas.countByDisciplinaIdAndStatus(id, StatusMatricula.ATIVA) > 0)
            throw new RegraNegocioException("Há alunos matriculados nesta disciplina");
        disciplinas.deleteById(id);
    }

    public Disciplina buscar(String id) {
        return disciplinas.findById(id).orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
    }

    private Disciplina validar(Disciplina d) {
        if (!cursos.existsById(d.getCursoId())) throw new RegraNegocioException("Curso inexistente");
        if (!semestres.existsById(d.getSemestreId())) throw new RegraNegocioException("Semestre inexistente");
        if (d.getProfessorId() != null && !d.getProfessorId().isBlank()) {
            boolean ok = usuarios.findById(d.getProfessorId()).filter(u -> u.getPapel() == Papel.PROFESSOR).isPresent();
            if (!ok) throw new RegraNegocioException("Professor inexistente");
        } else {
            d.setProfessorId(null);
        }
        return d;
    }

    public DisciplinaResponse toResponse(Disciplina d) {
        String prof = d.getProfessorId() == null ? null
                : usuarios.findById(d.getProfessorId()).map(Usuario::getNome).orElse(null);
        long inscritos = matriculas.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
        return new DisciplinaResponse(d.getId(), d.getCodigo(), d.getNome(), d.getCreditos(), d.getCursoId(),
                d.getProfessorId(), prof, d.getSemestreId(), d.getStatus(), inscritos,
                Disciplina.MINIMO_ALUNOS, Disciplina.MAXIMO_ALUNOS);
    }
}
