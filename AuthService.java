package com.universidade.matriculas.service;

import com.universidade.matriculas.dto.Dtos.*;
import com.universidade.matriculas.exception.AuthException;
import com.universidade.matriculas.model.*;
import com.universidade.matriculas.repository.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final SessaoRepository sessoes;
    private final PasswordEncoder encoder;
    private final long horas;

    public AuthService(UsuarioRepository usuarios, SessaoRepository sessoes, PasswordEncoder encoder,
                       @Value("${app.token.horas}") long horas) {
        this.usuarios = usuarios; this.sessoes = sessoes; this.encoder = encoder; this.horas = horas;
    }

    public LoginResponse login(LoginRequest req) {
        Usuario u = usuarios.findByLogin(req.login())
                .filter(x -> encoder.matches(req.senha(), x.getSenhaHash()))
                .orElseThrow(() -> new AuthException("Usuário ou senha inválidos"));
        Sessao s = sessoes.save(new Sessao(UUID.randomUUID().toString(), u.getId(),
                Instant.now().plus(horas, ChronoUnit.HOURS)));
        return new LoginResponse(s.getToken(), u.getId(), u.getNome(), u.getPapel());
    }

    public void logout(String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            sessoes.deleteById(authorization.substring(7));
        }
    }
}
