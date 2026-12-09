CREATE TABLE IF NOT EXISTS Genero (
    idGenero INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(45) NOT NULL
);

CREATE TABLE IF NOT EXISTS Classe (
    idClasse INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS Especialidade (
    idEspecialidade INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(45) NOT NULL,
    -- Rótulo completo do manual, com a sigla: 'Estudos da Natureza (EN)'.
    categoria VARCHAR(60),
    descricao TEXT,
    -- Caminho ou URL da insígnia; nulo enquanto não for cadastrada.
    imagem VARCHAR(500),
    Documento_idInsignia INT
);

CREATE TABLE IF NOT EXISTS Cargo (
    idCargo INT AUTO_INCREMENT PRIMARY KEY,
    Nome VARCHAR(45) NOT NULL
);

CREATE TABLE IF NOT EXISTS evento (
    idEvento INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo VARCHAR(50),
    data_inicio DATE NOT NULL,
    data_fim DATE,
    descricao TEXT,
    serie VARCHAR(36),
    repeticao VARCHAR(20),
    repetir_ate DATE,
    aviso_novo_pendente BIT(1),
    lembrete_enviado_em DATETIME(6)
);

CREATE TABLE IF NOT EXISTS chamada (
    idChamada INT AUTO_INCREMENT PRIMARY KEY,
    Evento_idEvento INT NOT NULL,
    data_chamada DATE NOT NULL,
    titulo VARCHAR(100),
    FOREIGN KEY (Evento_idEvento) REFERENCES evento(idEvento) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Medicamento (
    idMedicamento INT AUTO_INCREMENT PRIMARY KEY,
    Nome VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS Comorbidade (
    idComorbidade INT AUTO_INCREMENT PRIMARY KEY,
    Nome VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS Unidade (
    idUnidade INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    Genero_idGenero INT,
    -- Texto livre ('10 - 12', '>15'): nem toda unidade tem limite superior.
    faixa_etaria VARCHAR(45),
    -- A FK para Pessoa é criada no fim do arquivo: Unidade é declarada antes de
    -- Pessoa, então a referência ainda não existe neste ponto.
    Pessoa_idConselheiro INT,
    FOREIGN KEY (Genero_idGenero) REFERENCES Genero(idGenero) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS turma (
    idTurma INT AUTO_INCREMENT PRIMARY KEY,
    Classe_idClasse INT NOT NULL,
    Unidade_idUnidade INT NOT NULL,
    FOREIGN KEY (Classe_idClasse) REFERENCES Classe(idClasse) ON DELETE CASCADE,
    FOREIGN KEY (Unidade_idUnidade) REFERENCES Unidade(idUnidade) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Disciplina (
    Classe_idClasse INT,
    Especialidade_idEspecialidade INT,
    PRIMARY KEY (Classe_idClasse, Especialidade_idEspecialidade),
    FOREIGN KEY (Classe_idClasse) REFERENCES Classe(idClasse) ON DELETE CASCADE,
    FOREIGN KEY (Especialidade_idEspecialidade) REFERENCES Especialidade(idEspecialidade) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Pessoa (
    idPessoa INT AUTO_INCREMENT PRIMARY KEY,
    Classe_idClasse INT,
    Genero_idGenero INT,
    Unidade_idUnidade INT,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14),
    rg VARCHAR(20),
    data_nascimento DATE NOT NULL,
    telefone VARCHAR(20),
    isDesbravador BOOLEAN DEFAULT FALSE,
    idResponsavel INT,
    fkCargo INT,
    ativo BOOLEAN DEFAULT TRUE,
    escola VARCHAR(150),
    serie_escolar VARCHAR(45),
    nome_responsavel1 VARCHAR(100),
    telefone_responsavel1 VARCHAR(20),
    rg_responsavel1 VARCHAR(20),
    cpf_responsavel1 VARCHAR(14),
    nome_responsavel2 VARCHAR(100),
    telefone_responsavel2 VARCHAR(20),
    rg_responsavel2 VARCHAR(20),
    cpf_responsavel2 VARCHAR(14),
    consentimento_responsavel VARCHAR(100),
    consentimento_em DATETIME,
    consentimento_versao VARCHAR(20),
    FOREIGN KEY (Classe_idClasse) REFERENCES Classe(idClasse) ON DELETE SET NULL,
    FOREIGN KEY (Genero_idGenero) REFERENCES Genero(idGenero) ON DELETE SET NULL,
    FOREIGN KEY (Unidade_idUnidade) REFERENCES Unidade(idUnidade) ON DELETE SET NULL,
    FOREIGN KEY (idResponsavel) REFERENCES Pessoa(idPessoa) ON DELETE SET NULL,
    FOREIGN KEY (fkCargo) REFERENCES Cargo(idCargo) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Usuario (
    idUsuario INT AUTO_INCREMENT PRIMARY KEY,
    Pessoa_idPessoa INT NOT NULL,
    fkCargo INT,
    email VARCHAR(255) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (Pessoa_idPessoa) REFERENCES Pessoa(idPessoa) ON DELETE CASCADE,
    FOREIGN KEY (fkCargo) REFERENCES Cargo(idCargo) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Ocorrencia (
    idOcorrencia INT AUTO_INCREMENT PRIMARY KEY,
    data DATE NOT NULL,
    descricao TEXT,
    Pessoa_idPessoa INT NOT NULL,
    FOREIGN KEY (Pessoa_idPessoa) REFERENCES Pessoa(idPessoa) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Documento (
    idDocumento INT AUTO_INCREMENT PRIMARY KEY,
    Pessoa_idPessoa INT,
    tipo VARCHAR(45),
    nomeOriginal VARCHAR(255) NOT NULL,
    nomeGerado VARCHAR(255) UNIQUE,
    mimeType VARCHAR(100) NOT NULL,
    tamanho BIGINT NOT NULL,
    dados LONGBLOB,
    dataUpload DATETIME NOT NULL,
    FOREIGN KEY (Pessoa_idPessoa) REFERENCES Pessoa(idPessoa) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Historico_escolar (
    idHistoricoEscolar INT AUTO_INCREMENT PRIMARY KEY,
    Pessoa_idPessoa INT NOT NULL,
    ano INT NOT NULL,
    serie VARCHAR(45),
    obediencia BOOLEAN NOT NULL DEFAULT FALSE,
    prestatividade BOOLEAN NOT NULL DEFAULT FALSE,
    participacao BOOLEAN NOT NULL DEFAULT FALSE,
    Documento_idBoletim INT,
    Documento_idDeclaracao INT,
    outroClube BOOLEAN NOT NULL DEFAULT FALSE,
    clubeOrigem VARCHAR(100),
    classeConcluidaOrigem BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (Pessoa_idPessoa, ano),
    FOREIGN KEY (Pessoa_idPessoa) REFERENCES Pessoa(idPessoa) ON DELETE CASCADE,
    FOREIGN KEY (Documento_idBoletim) REFERENCES Documento(idDocumento) ON DELETE SET NULL,
    FOREIGN KEY (Documento_idDeclaracao) REFERENCES Documento(idDocumento) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Especialidade_concluida (
    idEspecialidadeConcluida INT AUTO_INCREMENT PRIMARY KEY,
    Pessoa_idPessoa INT NOT NULL,
    Especialidade_idEspecialidade INT NOT NULL,
    ano INT NOT NULL,
    UNIQUE (Pessoa_idPessoa, Especialidade_idEspecialidade),
    FOREIGN KEY (Pessoa_idPessoa) REFERENCES Pessoa(idPessoa) ON DELETE CASCADE,
    FOREIGN KEY (Especialidade_idEspecialidade) REFERENCES Especialidade(idEspecialidade) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS presenca (
    idPresenca INT AUTO_INCREMENT PRIMARY KEY,
    Chamada_idChamada INT NOT NULL,
    Pessoa_idPessoa INT NOT NULL,
    presenca BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (Chamada_idChamada) REFERENCES chamada(idChamada) ON DELETE CASCADE,
    FOREIGN KEY (Pessoa_idPessoa) REFERENCES Pessoa(idPessoa) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Ficha_medica (
    idFichaMedica INT AUTO_INCREMENT PRIMARY KEY,
    Pessoa_idPessoa INT UNIQUE NOT NULL,
    FOREIGN KEY (Pessoa_idPessoa) REFERENCES Pessoa(idPessoa) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Medicacao (
    idMedicacao INT AUTO_INCREMENT PRIMARY KEY,
    Ficha_medica_idFichaMedica INT NOT NULL,
    Medicamento_idMedicamento INT NOT NULL,
    Documento_idDocumento INT,
    horario_inicio DATETIME,
    horario_fim DATETIME,
    dose DECIMAL(10,2),
    unidade_dose VARCHAR(20),
    dias_semana VARCHAR(45),
    horarios VARCHAR(100),
    observacoes VARCHAR(255),
    FOREIGN KEY (Ficha_medica_idFichaMedica) REFERENCES Ficha_medica(idFichaMedica) ON DELETE CASCADE,
    FOREIGN KEY (Medicamento_idMedicamento) REFERENCES Medicamento(idMedicamento) ON DELETE CASCADE,
    FOREIGN KEY (Documento_idDocumento) REFERENCES Documento(idDocumento) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Diagnostico (
    idDiagnostico INT AUTO_INCREMENT PRIMARY KEY,
    Ficha_medica_idFichaMedica INT NOT NULL,
    Comorbidade_idComorbidade INT NOT NULL,
    Documento_idDocumento INT,
    FOREIGN KEY (Ficha_medica_idFichaMedica) REFERENCES Ficha_medica(idFichaMedica) ON DELETE CASCADE,
    FOREIGN KEY (Comorbidade_idComorbidade) REFERENCES Comorbidade(idComorbidade) ON DELETE CASCADE,
    FOREIGN KEY (Documento_idDocumento) REFERENCES Documento(idDocumento) ON DELETE SET NULL
);

-- Conselheiro da unidade. Fica aqui, e não no CREATE TABLE Unidade, porque a
-- tabela Pessoa só é declarada mais abaixo. Sai da unidade sem apagar a pessoa.
ALTER TABLE Unidade
    ADD CONSTRAINT fk_unidade_conselheiro
    FOREIGN KEY (Pessoa_idConselheiro) REFERENCES Pessoa(idPessoa) ON DELETE SET NULL;
