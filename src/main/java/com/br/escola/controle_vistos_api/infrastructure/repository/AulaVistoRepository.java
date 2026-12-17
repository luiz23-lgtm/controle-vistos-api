package com.br.escola.controle_vistos_api.infrastructure.repository;

import com.br.escola.controle_vistos_api.infrastructure.entity.AulaVisto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AulaVistoRepository extends JpaRepository<AulaVisto, Long> {
    List<AulaVisto> findByAtribuicaoIdOrderByDataAulaDesc(Long atribuicaoId);
    List<AulaVisto> findByAtribuicaoIdAndDataAulaBetweenOrderByDataAulaAsc(
            Long atribuicaoId, LocalDate inicio, LocalDate fim
    );
    List<AulaVisto> findByAnoLetivo(Integer anoLetivo);
    List<AulaVisto> findByAnoLetivoAndDataAulaBetween(Integer anoLetivo, LocalDate inicio, LocalDate fim);
}