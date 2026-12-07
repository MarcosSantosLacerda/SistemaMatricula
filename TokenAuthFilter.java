package com.universidade.matriculas.config;

import com.universidade.matriculas.repository.SessaoRepository;
import com.universidade.matriculas.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/** Lê "Authorization: Bearer <token>", valida a sessão no MongoDB e autentica o usuário. */
public class TokenAuthFilter extends OncePerRequestFilter {
    private final SessaoRepository sessoes;
    private final UsuarioRepository usuarios;

    public TokenAuthFilter(SessaoRepository sessoes, UsuarioRepository usuarios) {
        this.sessoes = sessoes;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            sessoes.findById(header.substring(7))
                    .filter(s -> !s.expirada())
                    .flatMap(s -> usuarios.findById(s.getUsuarioId()))
                    .ifPresent(u -> SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(u, null,
                                    List.of(new SimpleGrantedAuthority("ROLE_" + u.getPapel())))));
        }
        chain.doFilter(req, res);
    }
}
