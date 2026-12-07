package com.universidade.matriculas.controller;

import com.universidade.matriculas.dto.Dtos.*;
import com.universidade.matriculas.model.Aluno;
import com.universidade.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matriculas")
@PreAuthorize("hasRole('ALUNO')")
public class MatriculaController {
    private final MatriculaService service;

    public MatriculaController(MatriculaService service) { this.service = service; }

    @GetMapping("/minhas")
    public List<MatriculaResponse> minhas(@AuthenticationPrincipal Aluno aluno, @RequestParam String semestreId) {
        return service.minhas(aluno, semestreId);
    }

    @PostMapping
    public MatriculaResponse matricular(@AuthenticationPrincipal Aluno aluno, @Valid @RequestBody MatriculaRequest req) {
        return service.matricular(aluno, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@AuthenticationPrincipal Aluno aluno, @PathVariable String id) {
        service.cancelar(aluno, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/confirmar")
    public ConfirmacaoResponse confirmar(@AuthenticationPrincipal Aluno aluno, @RequestParam String semestreId) {
        return service.confirmar(aluno, semestreId);
    }
}
