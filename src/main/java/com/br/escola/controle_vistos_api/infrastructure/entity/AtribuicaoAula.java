package com.br.escola.controle_vistos_api.infrastructure.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "atribuicoes_aulas",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_prof_turma_disc_ano",
                columnNames = {"professor_id", "turma_id", "disciplina", "ano_letivo"}
        )
)
public class AtribuicaoAula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "professor_id", nullable = false)
    private Usuario professor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "turma_id", nullable = false)
    private Turma turma;

    @Column(name = "disciplina", nullable = false, length = 100)
    private String disciplina;

    @Column(name = "ano_letivo", nullable = false)
    private Integer anoLetivo;

    @Column(name = "ativa", nullable = false)
    private boolean ativa = true;

    protected AtribuicaoAula() {
    }

    public AtribuicaoAula(Usuario professor, Turma turma, String disciplina, Integer anoLetivo) {
        this.professor = professor;
        this.turma = turma;
        this.disciplina = disciplina;
        this.anoLetivo = anoLetivo;
        this.ativa = true;
    }

    public Long getId() { return id; }
    public Usuario getProfessor() { return professor; }
    public void setProfessor(Usuario professor) { this.professor = professor; }
    public Turma getTurma() { return turma; }
    public void setTurma(Turma turma) { this.turma = turma; }
    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }
    public Integer getAnoLetivo() { return anoLetivo; }
    public void setAnoLetivo(Integer anoLetivo) { this.anoLetivo = anoLetivo; }
    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
}