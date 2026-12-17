package com.br.escola.controle_vistos_api.infrastructure.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "vistos_alunos",
        uniqueConstraints = @UniqueConstraint(name = "uk_aula_aluno", columnNames = {"aula_visto_id", "aluno_ra"})
)
public class VistoAluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aula_visto_id", nullable = false)
    private AulaVisto aulaVisto;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aluno_ra", nullable = false)
    private Aluno aluno;

    @Column(name = "recebeu_visto", nullable = false)
    private boolean recebeuVisto = true;

    @Column(name = "registrado_em", nullable = false, updatable = false)
    private LocalDateTime registradoEm;

    protected VistoAluno() {
    }

    public VistoAluno(AulaVisto aulaVisto, Aluno aluno, boolean recebeuVisto) {
        this.aulaVisto = aulaVisto;
        this.aluno = aluno;
        this.recebeuVisto = recebeuVisto;
    }

    @PrePersist
    void prePersist() {
        if (this.registradoEm == null) {
            this.registradoEm = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public AulaVisto getAulaVisto() { return aulaVisto; }
    public void setAulaVisto(AulaVisto aulaVisto) { this.aulaVisto = aulaVisto; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public boolean isRecebeuVisto() { return recebeuVisto; }
    public void setRecebeuVisto(boolean recebeuVisto) { this.recebeuVisto = recebeuVisto; }
    public LocalDateTime getRegistradoEm() { return registradoEm; }
}