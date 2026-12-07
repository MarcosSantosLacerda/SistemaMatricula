package com.universidade.matriculas.repository;

import com.universidade.matriculas.model.*;
import java.util.*;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SemestreRepository extends MongoRepository<Semestre, String> {

}
