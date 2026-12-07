package com.universidade.matriculas.config;

import com.universidade.matriculas.model.*;
import com.universidade.matriculas.repository.*;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Popula o banco na primeira execução (usuários de demonstração, curso, semestre e disciplinas). */
@Component
public class DataSeeder implements CommandLineRunner {
    private final UsuarioRepository usuarios;
    private final CursoRepository cursos;
    private final SemestreRepository semestres;
    private final DisciplinaRepository disciplinas;
    private final PasswordEncoder encoder;

    public DataSeeder(UsuarioRepository usuarios, CursoRepository cursos, SemestreRepository semestres,
                      DisciplinaRepository disciplinas, PasswordEncoder encoder) {
        this.usuarios = usuarios; this.cursos = cursos; this.semestres = semestres;
        this.disciplinas = disciplinas; this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) return;

        Secretaria sec = new Secretaria();
        preencher(sec, "Secretaria Acadêmica", "secretaria");
        usuarios.save(sec);

        Professor prof = new Professor();
        preencher(prof, "Prof. Ana Souza", "professor");
        prof.setDepartamento("Computação");
        prof = (Professor) usuarios.save(prof);

        Curso curso = new Curso();
        curso.setNome("Engenharia de Software");
        curso.setCreditos(240);
        curso = cursos.save(curso);

        Aluno aluno = new Aluno();
        preencher(aluno, "Bruno Lima", "aluno");
        aluno.setMatricula("2026001");
        aluno.setCursoId(curso.getId());
        usuarios.save(aluno);

        Semestre sem = new Semestre();
        sem.setRotulo("2027/1");
        sem.setInicioMatricula(LocalDate.now().minusDays(1));
        sem.setFimMatricula(LocalDate.now().plusDays(30));
        sem = semestres.save(sem);

        String[][] grade = {
            {"DIAW", "Desenvolvimento e Integração de Aplicações Web"}, {"ESW1", "Engenharia de Requisitos"},
            {"ESW2", "Projeto de Software"}, {"BD01", "Banco de Dados"}, {"ALG2", "Algoritmos e Estruturas de Dados"},
            {"RED1", "Redes de Computadores"}, {"IHC1", "Interação Humano-Computador"}, {"SOP1", "Sistemas Operacionais"}};
        for (String[] g : grade) {
            Disciplina d = new Disciplina();
            d.setCodigo(g[0]); d.setNome(g[1]); d.setCreditos(4);
            d.setCursoId(curso.getId()); d.setSemestreId(sem.getId()); d.setProfessorId(prof.getId());
            disciplinas.save(d);
        }
    }

    private void preencher(Usuario u, String nome, String login) {
        u.setNome(nome);
        u.setLogin(login);
        u.setSenhaHash(encoder.encode("123456"));
    }
}
