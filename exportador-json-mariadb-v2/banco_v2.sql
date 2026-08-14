CREATE DATABASE IF NOT EXISTS teste_json
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE teste_json;

CREATE TABLE IF NOT EXISTS pessoa (
    id INT NOT NULL AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    telefone VARCHAR(30) NOT NULL,
    PRIMARY KEY (id)
);

-- Limpa somente os dados de demonstração para permitir repetir o teste.
TRUNCATE TABLE pessoa;

INSERT INTO pessoa (nome, telefone) VALUES
('Ana Silva', '(61) 99999-1111'),
('Bruno Souza', '(61) 98888-2222'),
('Carla Oliveira', '(41) 97777-3333'),
('Daniel Santos', '(11) 96666-4444'),
('Eduardo Lima', '(21) 95555-5555');

CREATE TABLE IF NOT EXISTS configuracao_exportacao (
    id INT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT FALSE,
    tipo_frequencia VARCHAR(20) NOT NULL DEFAULT 'HORAS',
    intervalo INT NULL,
    horario TIME NULL,
    dia_mes INT NULL,
    ultima_execucao DATETIME NULL,
    proxima_execucao DATETIME NULL,
    PRIMARY KEY (id)
);

INSERT INTO configuracao_exportacao
    (id, ativo, tipo_frequencia, intervalo, horario, dia_mes)
VALUES
    (1, FALSE, 'HORAS', 1, '08:00:00', 1)
ON DUPLICATE KEY UPDATE id = id;

CREATE TABLE IF NOT EXISTS historico_exportacao (
    id BIGINT NOT NULL AUTO_INCREMENT,
    data_execucao DATETIME NOT NULL,
    origem VARCHAR(20) NOT NULL,
    quantidade_registros INT NULL,
    status VARCHAR(20) NOT NULL,
    mensagem VARCHAR(1000) NULL,
    arquivo VARCHAR(1000) NULL,
    PRIMARY KEY (id)
);

SELECT * FROM pessoa;
SELECT * FROM configuracao_exportacao;
