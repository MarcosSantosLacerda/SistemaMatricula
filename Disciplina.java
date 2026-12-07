package com.universidade.matriculas.model;

import jakarta.validation.constraints.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("disciplinas")
public class Disciplina {
    public static final int MINIMO_ALUNOS = 3;
    public static final int MAXIMO_ALUNOS = 60;

    @Id private String id;
    @NotBlank private String codigo;
    @NotBlank private String nome;
    @Min(1) private int creditos;
    @NotBlank private String cursoId;
    private String professorId;
    @NotBlank private String semestreId;
    private StatusDisciplina status = StatusDisciplina.ABERTA;

    public boolean atingiuMinimo(long inscritos) { return inscritos >= MINIMO_ALUNOS; }
    public boolean atingiuMaximo(long inscritos) { return inscritos >= MAXIMO_ALUNOS; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }
    public String getCursoId() { return cursoId; }
    public void setCursoId(String cursoId) { this.cursoId = cursoId; }
    public String getProfessorId() { return professorId; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public String getSemestreId() { return semestreId; }
    public void setSemestreId(String semestreId) { this.semestreId = semestreId; }
    public StatusDisciplina getStatus() { return status; }
    public void setStatus(StatusDisciplina status) { this.status = status; }
}
