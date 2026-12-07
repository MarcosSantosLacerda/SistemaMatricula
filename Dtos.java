package com.universidade.matriculas.dto;

import com.universidade.matriculas.model.*;
import jakarta.validation.constraints.*;

public final class Dtos {
    private Dtos() {}

    public record LoginRequest(@NotBlank String login, @NotBlank String senha) {}
    public record LoginResponse(String token, String id, String nome, Papel papel) {}

    public record UsuarioRequest(@NotBlank String nome, @NotBlank String login,
                                 @NotBlank @Size(min = 6, message = "mínimo de 6 caracteres") String senha,
                                 String matricula, String cursoId, String departamento) {}
    public record UsuarioResponse(String id, String nome, String login, Papel papel,
                                  String matricula, String cursoId, String departamento) {}

    public record DisciplinaResponse(String id, String codigo, String nome, int creditos, String cursoId,
                                     String professorId, String professorNome, String semestreId,
                                     StatusDisciplina status, long inscritos, int minimo, int maximo) {}

    public record MatriculaRequest(@NotBlank String disciplinaId, @NotNull TipoMatricula tipo) {}
    public record MatriculaResponse(String id, String disciplinaId, String codigo, String disciplinaNome,
                                    TipoMatricula tipo, StatusMatricula status, String semestreId,
                                    StatusDisciplina statusDisciplina) {}

    public record AlunoMatriculadoResponse(String alunoId, String nome, String matricula, TipoMatricula tipo) {}
    public record ConfirmacaoResponse(int disciplinas, String mensagem) {}
}
