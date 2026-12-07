package com.universidade.matriculas.service;

import com.universidade.matriculas.dto.Dtos.*;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.*;
import com.universidade.matriculas.repository.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class MatriculaService {
    public static final int MAX_OBRIGATORIAS = 4;
    public static final int MAX_OPTATIVAS = 2;

    private final MatriculaRepository matriculas;
    private final DisciplinaRepository disciplinas;
    private final SemestreRepository semestres;
    private final UsuarioRepository usuarios;
    private final CobrancaClient cobranca;

    public MatriculaService(MatriculaRepository matriculas, DisciplinaRepository disciplinas, SemestreRepository semestres,
                            UsuarioRepository usuarios, CobrancaClient cobranca) {
        this.matriculas = matriculas; this.disciplinas = disciplinas; this.semestres = semestres;
        this.usuarios = usuarios; this.cobranca = cobranca;
    }

    /** Matricula o aluno numa disciplina, validando todas as regras de negócio. */
    public MatriculaResponse matricular(Aluno aluno, MatriculaRequest req) {
        Disciplina d = disciplinas.findById(req.disciplinaId())
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        Semestre s = semestre(d.getSemestreId());
        exigirPeriodoAberto(s);

        if (d.getStatus() == StatusDisciplina.CANCELADA) throw new RegraNegocioException("Disciplina cancelada");
        if (d.getStatus() == StatusDisciplina.LOTADA) throw new RegraNegocioException("Disciplina lotada (60 inscritos)");
        if (matriculas.existsByAlunoIdAndDisciplinaIdAndStatus(aluno.getId(), d.getId(), StatusMatricula.ATIVA))
            throw new RegraNegocioException("Você já está matriculado nesta disciplina");
        if (req.tipo() == TipoMatricula.OBRIGATORIA && aluno.getCursoId() != null
                && !aluno.getCursoId().equals(d.getCursoId()))
            throw new RegraNegocioException("Disciplinas obrigatórias devem ser do seu curso");

        int limite = req.tipo() == TipoMatricula.OBRIGATORIA ? MAX_OBRIGATORIAS : MAX_OPTATIVAS;
        long atuais = matriculas.countByAlunoIdAndSemestreIdAndTipoAndStatus(
                aluno.getId(), s.getId(), req.tipo(), StatusMatricula.ATIVA);
        if (atuais >= limite)
            throw new RegraNegocioException("Limite de " + limite + " disciplinas "
                    + (req.tipo() == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas") + " atingido");

        long inscritos = matriculas.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
        if (d.atingiuMaximo(inscritos)) throw new RegraNegocioException("Disciplina lotada (60 inscritos)");

        Matricula m = new Matricula();
        m.setAlunoId(aluno.getId());
        m.setDisciplinaId(d.getId());
        m.setSemestreId(s.getId());
        m.setTipo(req.tipo());
        matriculas.save(m);

        if (d.atingiuMaximo(inscritos + 1)) {          // encerra as inscrições ao chegar em 60
            d.setStatus(StatusDisciplina.LOTADA);
            disciplinas.save(d);
        }
        return toResponse(m, d);
    }

    public void cancelar(Aluno aluno, String matriculaId) {
        Matricula m = matriculas.findById(matriculaId)
                .orElseThrow(() -> new NoSuchElementException("Matrícula não encontrada"));
        if (!m.getAlunoId().equals(aluno.getId())) throw new AccessDeniedException("Matrícula de outro aluno");
        if (m.getStatus() != StatusMatricula.ATIVA) throw new RegraNegocioException("Matrícula já cancelada");
        exigirPeriodoAberto(semestre(m.getSemestreId()));

        m.setStatus(StatusMatricula.CANCELADA);
        matriculas.save(m);

        disciplinas.findById(m.getDisciplinaId()).ifPresent(d -> {
            if (d.getStatus() == StatusDisciplina.LOTADA) {   // reabre vaga
                d.setStatus(StatusDisciplina.ABERTA);
                disciplinas.save(d);
            }
        });
    }

    public List<MatriculaResponse> minhas(Aluno aluno, String semestreId) {
        Map<String, Disciplina> porId = disciplinas.findBySemestreId(semestreId).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity()));
        return matriculas.findByAlunoIdAndSemestreIdAndStatus(aluno.getId(), semestreId, StatusMatricula.ATIVA).stream()
                .filter(m -> porId.containsKey(m.getDisciplinaId()))
                .map(m -> toResponse(m, porId.get(m.getDisciplinaId()))).toList();
    }

    /** Finaliza a inscrição do semestre e notifica o sistema de cobranças. */
    public ConfirmacaoResponse confirmar(Aluno aluno, String semestreId) {
        Semestre s = semestre(semestreId);
        exigirPeriodoAberto(s);
        List<Disciplina> inscritas = matriculas.findByAlunoIdAndSemestreIdAndStatus(aluno.getId(), semestreId, StatusMatricula.ATIVA)
                .stream().map(m -> disciplinas.findById(m.getDisciplinaId()).orElse(null))
                .filter(Objects::nonNull).toList();
        if (inscritas.isEmpty()) throw new RegraNegocioException("Matricule-se em ao menos uma disciplina");
        cobranca.notificarInscricao(aluno, s, inscritas);
        return new ConfirmacaoResponse(inscritas.size(), "Inscrição confirmada e enviada ao sistema de cobranças.");
    }

    /** Lista de alunos matriculados numa disciplina (professor responsável ou secretaria). */
    public List<AlunoMatriculadoResponse> alunosDaDisciplina(Usuario solicitante, String disciplinaId) {
        Disciplina d = disciplinas.findById(disciplinaId)
                .orElseThrow(() -> new NoSuchElementException("Disciplina não encontrada"));
        if (solicitante.getPapel() == Papel.PROFESSOR && !solicitante.getId().equals(d.getProfessorId()))
            throw new AccessDeniedException("Você não leciona esta disciplina");
        List<Matricula> lista = matriculas.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
        Map<String, Usuario> alunos = usuarios.findByIdIn(lista.stream().map(Matricula::getAlunoId).toList()).stream()
                .collect(Collectors.toMap(Usuario::getId, Function.identity()));
        return lista.stream().map(m -> alunos.get(m.getAlunoId())).filter(a -> a instanceof Aluno)
                .map(a -> (Aluno) a)
                .map(a -> new AlunoMatriculadoResponse(a.getId(), a.getNome(), a.getMatricula(),
                        lista.stream().filter(m -> m.getAlunoId().equals(a.getId())).findFirst().get().getTipo()))
                .sorted(Comparator.comparing(AlunoMatriculadoResponse::nome)).toList();
    }

    private Semestre semestre(String id) {
        return semestres.findById(id).orElseThrow(() -> new NoSuchElementException("Semestre não encontrado"));
    }

    private void exigirPeriodoAberto(Semestre s) {
        if (!s.periodoAberto(LocalDate.now()))
            throw new RegraNegocioException("Fora do período de matrículas do semestre " + s.getRotulo());
    }

    private MatriculaResponse toResponse(Matricula m, Disciplina d) {
        return new MatriculaResponse(m.getId(), d.getId(), d.getCodigo(), d.getNome(), m.getTipo(),
                m.getStatus(), m.getSemestreId(), d.getStatus());
    }
}
