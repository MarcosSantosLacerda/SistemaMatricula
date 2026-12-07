package com.universidade.matriculas.controller;

import com.universidade.matriculas.dto.Dtos.*;
import com.universidade.matriculas.model.Papel;
import com.universidade.matriculas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Cadastro de alunos e professores — exclusivo da secretaria. */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('SECRETARIA')")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) { this.service = service; }

    @GetMapping("/alunos") public List<UsuarioResponse> alunos() { return service.listar(Papel.ALUNO); }
    @PostMapping("/alunos") public UsuarioResponse criarAluno(@Valid @RequestBody UsuarioRequest r) { return service.criarAluno(r); }
    @DeleteMapping("/alunos/{id}")
    public ResponseEntity<Void> removerAluno(@PathVariable String id) { service.remover(id, Papel.ALUNO); return ResponseEntity.noContent().build(); }

    @GetMapping("/professores") public List<UsuarioResponse> professores() { return service.listar(Papel.PROFESSOR); }
    @PostMapping("/professores") public UsuarioResponse criarProfessor(@Valid @RequestBody UsuarioRequest r) { return service.criarProfessor(r); }
    @DeleteMapping("/professores/{id}")
    public ResponseEntity<Void> removerProfessor(@PathVariable String id) { service.remover(id, Papel.PROFESSOR); return ResponseEntity.noContent().build(); }
}
