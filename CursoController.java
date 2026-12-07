package com.universidade.matriculas.controller;

import com.universidade.matriculas.model.Curso;
import com.universidade.matriculas.repository.CursoRepository;
import jakarta.validation.Valid;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {
    private final CursoRepository cursos;

    public CursoController(CursoRepository cursos) { this.cursos = cursos; }

    @GetMapping
    public List<Curso> listar() { return cursos.findAll(); }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public Curso criar(@Valid @RequestBody Curso c) { c.setId(null); return cursos.save(c); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Curso atualizar(@PathVariable String id, @Valid @RequestBody Curso novo) {
        Curso c = cursos.findById(id).orElseThrow(() -> new NoSuchElementException("Curso não encontrado"));
        c.setNome(novo.getNome());
        c.setCreditos(novo.getCreditos());
        return cursos.save(c);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<Void> remover(@PathVariable String id) { cursos.deleteById(id); return ResponseEntity.noContent().build(); }
}
