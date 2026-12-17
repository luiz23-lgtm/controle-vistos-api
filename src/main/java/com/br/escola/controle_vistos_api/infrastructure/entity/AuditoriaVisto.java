package com.br.escola.controle_vistos_api.infrastructure.entity;

import com.br.escola.controle_vistos_api.infrastructure.enums.OrigemAuditoria;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_vistos")
public class AuditoriaVisto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aula_visto_id")
    private AulaVisto aulaVisto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_ra")
    private Aluno aluno;

    @Column(name = "valor_anterior")
    private Boolean valorAnterior;

    @Column(name = "valor_novo")
    private Boolean valorNovo;

    @Enumerated(EnumType.STRING)
    @Column(name = "origem", nullable = false, length = 20)
    private OrigemAuditoria origem;

    @Column(name = "data_hora", nullable = false, updatable = false)
    private LocalDateTime dataHora;

    protected AuditoriaVisto() {
    }

    public AuditoriaVisto(
            Usuario usuario,
            AulaVisto aulaVisto,
            Aluno aluno,
            Boolean valorAnterior,
            Boolean valorNovo,
            OrigemAuditoria origem
    ) {
        this.usuario = usuario;
        this.aulaVisto = aulaVisto;
        this.aluno = aluno;
        this.valorAnterior = valorAnterior;
        this.valorNovo = valorNovo;
        this.origem = origem;
    }

    @PrePersist
    void prePersist() {
        if (this.dataHora == null) {
            this.dataHora = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public AulaVisto getAulaVisto() { return aulaVisto; }
    public Aluno getAluno() { return aluno; }
    public Boolean getValorAnterior() { return valorAnterior; }
    public Boolean getValorNovo() { return valorNovo; }
    public OrigemAuditoria getOrigem() { return origem; }
    public LocalDateTime getDataHora() { return dataHora; }
}