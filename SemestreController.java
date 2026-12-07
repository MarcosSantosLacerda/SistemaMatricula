package com.universidade.matriculas.controller;

import com.universidade.matriculas.model.Semestre;
import com.universidade.matriculas.service.SemestreService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/semestres")
public class SemestreController {
    private final SemestreService service;

    public SemestreController(SemestreService service) { this.service = service; }

    @GetMapping
    public List<Semestre> listar() { return service.listar(); }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public Semestre criar(@Valid @RequestBody Semestre s) { return service.criar(s); }

    @PostMapping("/{id}/encerrar-matriculas")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Semestre encerrar(@PathVariable String id) { return service.encerrarPeriodo(id); }
}
