package com.universidade.matriculas.controller;

import com.universidade.matriculas.dto.Dtos.*;
import com.universidade.matriculas.model.Disciplina;
import com.universidade.matriculas.model.Usuario;
import com.universidade.matriculas.service.DisciplinaService;
import com.universidade.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DisciplinaController {
    private final DisciplinaService service;
    private final MatriculaService matriculas;

    public DisciplinaController(DisciplinaService service, MatriculaService matriculas) {
        this.service = service; this.matriculas = matriculas;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> listar(@RequestParam(required = false) String semestreId) { return service.listar(semestreId); }

    @PostMapping("/disciplinas")
    @PreAuthorize("hasRole('SECRETARIA')")
    public DisciplinaResponse criar(@Valid @RequestBody Disciplina d) { return service.criar(d); }

    @PutMapping("/disciplinas/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public DisciplinaResponse atualizar(@PathVariable String id, @Valid @RequestBody Disciplina d) { return service.atualizar(id, d); }

    @DeleteMapping("/disciplinas/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<Void> remover(@PathVariable String id) { service.remover(id); return ResponseEntity.noContent().build(); }

    /** Alunos matriculados (professor da disciplina ou secretaria). */
    @GetMapping("/disciplinas/{id}/alunos")
    @PreAuthorize("hasAnyRole('PROFESSOR','SECRETARIA')")
    public List<AlunoMatriculadoResponse> alunos(@PathVariable String id, @AuthenticationPrincipal Usuario usuario) {
        return matriculas.alunosDaDisciplina(usuario, id);
    }

    @GetMapping("/professores/me/disciplinas")
    @PreAuthorize("hasRole('PROFESSOR')")
    public List<DisciplinaResponse> minhasDisciplinas(@AuthenticationPrincipal Usuario usuario) {
        return service.doProfessor(usuario.getId());
    }
}
