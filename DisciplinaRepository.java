package com.universidade.matriculas.repository;

import com.universidade.matriculas.model.*;
import java.util.*;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    List<Disciplina> findBySemestreId(String semestreId);
    List<Disciplina> findByProfessorId(String professorId);
}
