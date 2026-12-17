package com.br.escola.controle_vistos_api.infrastructure.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "aulas_vistos")
public class AulaVisto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "atribuicao_id", nullable = false)
    private AtribuicaoAula atribuicao;

    @Column(name = "data_aula", nullable = false)
    private LocalDate dataAula;

    @Column(name = "ano_letivo", nullable = false)
    private Integer anoLetivo;

    @Column(name = "peso", nullable = false, precision = 10, scale = 4)
    private BigDecimal peso = new BigDecimal("1.0000");

    @Column(name = "observacao", length = 150)
    private String observacao;

    protected AulaVisto() {
    }

    public AulaVisto(AtribuicaoAula atribuicao, LocalDate dataAula, Integer anoLetivo, BigDecimal peso, String observacao) {
        this.atribuicao = atribuicao;
        this.dataAula = dataAula;
        this.anoLetivo = anoLetivo;
        this.peso = peso != null ? peso : new BigDecimal("1.0000");
        this.observacao = observacao;
    }

    @PrePersist
    void prePersist() {
        if (this.dataAula == null) {
            this.dataAula = LocalDate.now();
        }
        if (this.peso == null) {
            this.peso = new BigDecimal("1.0000");
        }
    }

    public Long getId() { return id; }
    public AtribuicaoAula getAtribuicao() { return atribuicao; }
    public void setAtribuicao(AtribuicaoAula atribuicao) { this.atribuicao = atribuicao; }
    public LocalDate getDataAula() { return dataAula; }
    public void setDataAula(LocalDate dataAula) { this.dataAula = dataAula; }
    public Integer getAnoLetivo() { return anoLetivo; }
    public void setAnoLetivo(Integer anoLetivo) { this.anoLetivo = anoLetivo; }
    public BigDecimal getPeso() { return peso; }
    public void setPeso(BigDecimal peso) { this.peso = peso; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}