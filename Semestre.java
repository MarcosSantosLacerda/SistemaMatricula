package com.universidade.matriculas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

/** Semestre letivo: agrupa o currículo (disciplinas) e define o período de matrículas. */
@Document("semestres")
public class Semestre {
    @Id private String id;
    @NotBlank private String rotulo;            // ex.: "2026/1"
    @NotNull private LocalDate inicioMatricula;
    @NotNull private LocalDate fimMatricula;
    private boolean matriculasEncerradas;

    public boolean periodoAberto(LocalDate hoje) {
        return !matriculasEncerradas && !hoje.isBefore(inicioMatricula) && !hoje.isAfter(fimMatricula);
    }

    @Transient
    public boolean isPeriodoAberto() { return periodoAberto(LocalDate.now()); }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getRotulo() { return rotulo; }
    public void setRotulo(String rotulo) { this.rotulo = rotulo; }
    public LocalDate getInicioMatricula() { return inicioMatricula; }
    public void setInicioMatricula(LocalDate d) { this.inicioMatricula = d; }
    public LocalDate getFimMatricula() { return fimMatricula; }
    public void setFimMatricula(LocalDate d) { this.fimMatricula = d; }
    public boolean isMatriculasEncerradas() { return matriculasEncerradas; }
    public void setMatriculasEncerradas(boolean v) { this.matriculasEncerradas = v; }
}
