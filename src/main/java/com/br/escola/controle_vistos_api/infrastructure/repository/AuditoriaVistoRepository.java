package com.br.escola.controle_vistos_api.infrastructure.repository;

import com.br.escola.controle_vistos_api.infrastructure.entity.AuditoriaVisto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditoriaVistoRepository extends JpaRepository<AuditoriaVisto, Long> {
    List<AuditoriaVisto> findByAlunoRaOrderByDataHoraDesc(String alunoRa);
    List<AuditoriaVisto> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId);
    List<AuditoriaVisto> findByAulaVistoIdOrderByDataHoraDesc(Long aulaVistoId);
}