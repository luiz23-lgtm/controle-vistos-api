package com.br.escola.controle_vistos_api.infrastructure.repository;

import com.br.escola.controle_vistos_api.infrastructure.entity.VistoAluno;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VistoAlunoRepository extends JpaRepository<VistoAluno, Long> {
    Optional<VistoAluno> findByAulaVistoIdAndAlunoRa(Long aulaVistoId, String alunoRa);
    List<VistoAluno> findByAulaVistoId(Long aulaVistoId);
    List<VistoAluno> findByAlunoRaAndAulaVistoAnoLetivo(String alunoRa, Integer anoLetivo);
}