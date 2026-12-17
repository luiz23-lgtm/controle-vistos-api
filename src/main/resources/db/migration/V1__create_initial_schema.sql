CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nome_completo VARCHAR(150) NOT NULL,
    login VARCHAR(100) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL CHECK (perfil IN ('GESTOR', 'PROFESSOR')),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE turmas (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    serie_numero INT NOT NULL,
    segmento VARCHAR(20) NOT NULL CHECK (segmento IN ('FUNDAMENTAL', 'MEDIO')),
    ano_letivo INT NOT NULL,
    CONSTRAINT uk_turma_ano UNIQUE (nome, ano_letivo)
);

CREATE TABLE alunos (
    ra VARCHAR(30) PRIMARY KEY,
    nome_completo VARCHAR(150) NOT NULL,
    turma_id BIGINT REFERENCES turmas(id),
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO'
        CHECK (status IN ('ATIVO', 'INATIVO', 'EGRESSO_RETIDO', 'ARQUIVADO')),
    ano_conclusao_em INT NULL,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE atribuicoes_aulas (
    id BIGSERIAL PRIMARY KEY,
    professor_id BIGINT NOT NULL REFERENCES usuarios(id),
    turma_id BIGINT NOT NULL REFERENCES turmas(id),
    disciplina VARCHAR(100) NOT NULL,
    ano_letivo INT NOT NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_prof_turma_disc_ano UNIQUE (professor_id, turma_id, disciplina, ano_letivo)
);

CREATE TABLE aulas_vistos (
    id BIGSERIAL PRIMARY KEY,
    atribuicao_id BIGINT NOT NULL REFERENCES atribuicoes_aulas(id),
    data_aula DATE NOT NULL DEFAULT CURRENT_DATE,
    ano_letivo INT NOT NULL,
    peso NUMERIC(10, 4) NOT NULL DEFAULT 1.0000 CHECK (peso > 0),
    observacao VARCHAR(150) NULL
);

CREATE TABLE vistos_alunos (
    id BIGSERIAL PRIMARY KEY,
    aula_visto_id BIGINT NOT NULL REFERENCES aulas_vistos(id) ON DELETE CASCADE,
    aluno_ra VARCHAR(30) NOT NULL REFERENCES alunos(ra),
    recebeu_visto BOOLEAN NOT NULL DEFAULT TRUE,
    registrado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_aula_aluno UNIQUE (aula_visto_id, aluno_ra)
);

CREATE TABLE auditoria_vistos (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    aula_visto_id BIGINT REFERENCES aulas_vistos(id) ON DELETE SET NULL,
    aluno_ra VARCHAR(30) REFERENCES alunos(ra),
    valor_anterior BOOLEAN NULL,
    valor_novo BOOLEAN NULL,
    origem VARCHAR(20) NOT NULL CHECK (origem IN ('MANUAL', 'FOTO_IA', 'IMPORTACAO')),
    data_hora TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_alunos_turma_status ON alunos(turma_id, status);
CREATE INDEX idx_atribuicoes_prof_ativa ON atribuicoes_aulas(professor_id, ativa);
CREATE INDEX idx_aulas_vistos_ano ON aulas_vistos(ano_letivo);
CREATE INDEX idx_vistos_alunos_ra ON vistos_alunos(aluno_ra);
CREATE INDEX idx_auditoria_aluno_data ON auditoria_vistos(aluno_ra, data_hora);