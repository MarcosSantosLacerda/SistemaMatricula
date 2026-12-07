package com.universidade.matriculas.service;

import com.universidade.matriculas.dto.Dtos.*;
import com.universidade.matriculas.exception.RegraNegocioException;
import com.universidade.matriculas.model.*;
import com.universidade.matriculas.repository.*;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios; this.encoder = encoder;
    }

    public UsuarioResponse criarAluno(UsuarioRequest r) {
        Aluno a = new Aluno();
        a.setMatricula(r.matricula());
        a.setCursoId(r.cursoId());
        return salvar(a, r);
    }

    public UsuarioResponse criarProfessor(UsuarioRequest r) {
        Professor p = new Professor();
        p.setDepartamento(r.departamento());
        return salvar(p, r);
    }

    private UsuarioResponse salvar(Usuario u, UsuarioRequest r) {
        if (usuarios.existsByLogin(r.login())) throw new RegraNegocioException("Login já utilizado");
        u.setNome(r.nome());
        u.setLogin(r.login());
        u.setSenhaHash(encoder.encode(r.senha()));
        return toResponse(usuarios.save(u));
    }

    public List<UsuarioResponse> listar(Papel papel) {
        return usuarios.findAll().stream().filter(u -> u.getPapel() == papel).map(this::toResponse).toList();
    }

    public void remover(String id, Papel papel) {
        Usuario u = usuarios.findById(id).filter(x -> x.getPapel() == papel)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado"));
        usuarios.delete(u);
    }

    public UsuarioResponse toResponse(Usuario u) {
        String matricula = null, cursoId = null, depto = null;
        if (u instanceof Aluno a) { matricula = a.getMatricula(); cursoId = a.getCursoId(); }
        if (u instanceof Professor p) { depto = p.getDepartamento(); }
        return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getPapel(), matricula, cursoId, depto);
    }
}
