package com.br.escola.controle_vistos_api.infrastructure.repository;

import com.br.escola.controle_vistos_api.infrastructure.entity.AtribuicaoAula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface AtribuicaoAulaRepository extends JpaRepository<AtribuicaoAula, Long> {
    List<AtribuicaoAula> findByProfessorIdAndAtivaTrue(Long professorId);
    List<AtribuicaoAula> findByProfessorIdAndAnoLetivoAndAtivaTrue(Long professorId, Integer anoLetivo);
    Optional<AtribuicaoAula> findByProfessorIdAndTurmaIdAndDisciplinaAndAnoLetivo(
            Long professorId, Long turmaId, String disciplina, Integer anoLetivo
    );
    boolean existsByIdAndProfessorIdAndAtivaTrue(Long id, Long professorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE AtribuicaoAula a SET a.ativa = false WHERE a.ativa = true AND a.anoLetivo <= :anoLimite")
    int encerrarAtribuicoesAtivasAteAno(@Param("anoLimite") Integer anoLimite);
}