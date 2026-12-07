package com.universidade.matriculas.repository;

import com.universidade.matriculas.model.*;
import java.util.*;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    List<Usuario> findByIdIn(Collection<String> ids);
}
