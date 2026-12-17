package com.br.escola.controle_vistos_api.infrastructure.entity;

import com.br.escola.controle_vistos_api.infrastructure.enums.StatusAluno;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alunos")
public class Aluno {

    @Id
    @Column(name = "ra", nullable = false, length = 30)
    private String ra;

    @Column(name = "nome_completo", nullable = false, length = 150)
    private String nomeCompleto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turma_id")
    private Turma turma;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusAluno status = StatusAluno.ATIVO;

    @Column(name = "ano_conclusao_em")
    private Integer anoConclusaoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    protected Aluno() {
    }

    public Aluno(String ra, String nomeCompleto, Turma turma) {
        this.ra = ra;
        this.nomeCompleto = nomeCompleto;
        this.turma = turma;
        this.status = StatusAluno.ATIVO;
    }

    @PrePersist
    @PreUpdate
    void atualizarTimestamp() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public String getRa() { return ra; }
    public String getNomeCompleto() { return nomeCompleto; }
    public void setNomeCompleto(String nomeCompleto) { this.nomeCompleto = nomeCompleto; }
    public Turma getTurma() { return turma; }
    public void setTurma(Turma turma) { this.turma = turma; }
    public StatusAluno getStatus() { return status; }
    public void setStatus(StatusAluno status) { this.status = status; }
    public Integer getAnoConclusaoEm() { return anoConclusaoEm; }
    public void setAnoConclusaoEm(Integer anoConclusaoEm) { this.anoConclusaoEm = anoConclusaoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}