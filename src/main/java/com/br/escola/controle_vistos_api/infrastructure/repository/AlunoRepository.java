package com.br.escola.controle_vistos_api.infrastructure.repository;

import com.br.escola.controle_vistos_api.infrastructure.entity.Aluno;
import com.br.escola.controle_vistos_api.infrastructure.enums.SegmentoEnsino;
import com.br.escola.controle_vistos_api.infrastructure.enums.StatusAluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AlunoRepository extends JpaRepository<Aluno, String> {
    List<Aluno> findByTurmaIdAndStatusOrderByNomeCompletoAsc(Long turmaId, StatusAluno status);
    List<Aluno> findByTurmaIdOrderByNomeCompletoAsc(Long turmaId);
    List<Aluno> findByStatus(StatusAluno status);

    @Query("""
            SELECT a FROM Aluno a
            JOIN a.turma t
            WHERE t.anoLetivo = :anoLetivo
              AND t.segmento = :segmento
              AND t.serieNumero = :serieNumero
              AND a.status = :status
            """)
    List<Aluno> buscarPorTurmaNoAno(
            @Param("anoLetivo") Integer anoLetivo,
            @Param("segmento") SegmentoEnsino segmento,
            @Param("serieNumero") Integer serieNumero,
            @Param("status") StatusAluno status
    );
}