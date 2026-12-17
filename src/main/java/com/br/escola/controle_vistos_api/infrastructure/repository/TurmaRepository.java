package com.br.escola.controle_vistos_api.infrastructure.repository;

import com.br.escola.controle_vistos_api.infrastructure.entity.Turma;
import com.br.escola.controle_vistos_api.infrastructure.enums.SegmentoEnsino;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TurmaRepository extends JpaRepository<Turma, Long> {
    Optional<Turma> findByNomeAndAnoLetivo(String nome, Integer anoLetivo);
    List<Turma> findByAnoLetivoOrderBySegmentoAscSerieNumeroAscNomeAsc(Integer anoLetivo);
    List<Turma> findByAnoLetivoAndSegmentoOrderBySerieNumeroAscNomeAsc(Integer anoLetivo, SegmentoEnsino segmento);
}