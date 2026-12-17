package com.br.escola.controle_vistos_api.infrastructure.entity;

import com.br.escola.controle_vistos_api.infrastructure.enums.SegmentoEnsino;
import jakarta.persistence.*;

@Entity
@Table(
        name = "turmas",
        uniqueConstraints = @UniqueConstraint(name = "uk_turma_ano", columnNames = {"nome", "ano_letivo"})
)
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 50)
    private String nome;

    @Column(name = "serie_numero", nullable = false)
    private Integer serieNumero;

    @Enumerated(EnumType.STRING)
    @Column(name = "segmento", nullable = false, length = 20)
    private SegmentoEnsino segmento;

    @Column(name = "ano_letivo", nullable = false)
    private Integer anoLetivo;

    protected Turma() {
    }

    public Turma(String nome, Integer serieNumero, SegmentoEnsino segmento, Integer anoLetivo) {
        this.nome = nome;
        this.serieNumero = serieNumero;
        this.segmento = segmento;
        this.anoLetivo = anoLetivo;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getSerieNumero() {
        return serieNumero;
    }

    public void setSerieNumero(Integer serieNumero) {
        this.serieNumero = serieNumero;
    }

    public SegmentoEnsino getSegmento() {
        return segmento;
    }

    public void setSegmento(SegmentoEnsino segmento) {
        this.segmento = segmento;
    }

    public Integer getAnoLetivo() {
        return anoLetivo;
    }

    public void setAnoLetivo(Integer anoLetivo) {
        this.anoLetivo = anoLetivo;
    }

}
