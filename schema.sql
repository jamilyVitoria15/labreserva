-- LabReserva: esquema do banco de dados (MySQL 8)
-- Recria o banco do zero a cada execução.

DROP DATABASE IF EXISTS labreserva;
CREATE DATABASE labreserva
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE labreserva;

CREATE TABLE usuarios (
  id         INT          NOT NULL AUTO_INCREMENT,
  nome       VARCHAR(100) NOT NULL,
  email      VARCHAR(150) NOT NULL,
  senha_hash VARCHAR(100) NOT NULL,
  perfil     ENUM('ALUNO', 'PROFESSOR', 'ADMIN') NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_email (email)
) ENGINE=InnoDB;

CREATE TABLE laboratorios (
  id         INT          NOT NULL AUTO_INCREMENT,
  codigo     VARCHAR(20)  NOT NULL,
  nome       VARCHAR(100) NOT NULL,
  capacidade INT          NOT NULL,
  recursos   VARCHAR(255),
  ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  UNIQUE KEY uk_laboratorios_codigo (codigo),
  CONSTRAINT ck_laboratorios_capacidade CHECK (capacidade > 0)
) ENGINE=InnoDB;

CREATE TABLE reservas (
  id                INT          NOT NULL AUTO_INCREMENT,
  laboratorio_id    INT          NOT NULL,
  usuario_id        INT          NOT NULL,
  data              DATE         NOT NULL,
  hora_inicio       TIME         NOT NULL,
  hora_fim          TIME         NOT NULL,
  participantes     INT          NOT NULL,
  finalidade        VARCHAR(200) NOT NULL,
  status            ENUM('PENDENTE', 'CONFIRMADA', 'RECUSADA', 'CANCELADA')
                    NOT NULL DEFAULT 'PENDENTE',
  criada_em         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  grupo_recorrencia VARCHAR(36)  NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_reservas_laboratorio FOREIGN KEY (laboratorio_id)
    REFERENCES laboratorios (id),
  CONSTRAINT fk_reservas_usuario FOREIGN KEY (usuario_id)
    REFERENCES usuarios (id),
  CONSTRAINT ck_reservas_horario CHECK (hora_fim > hora_inicio),
  CONSTRAINT ck_reservas_participantes CHECK (participantes > 0),
  INDEX idx_reservas_lab_data (laboratorio_id, data),
  INDEX idx_reservas_usuario (usuario_id),
  INDEX idx_reservas_grupo (grupo_recorrencia)
) ENGINE=InnoDB;

-- ============================================================
-- J01: dados de teste
-- Senha de todos os usuários de teste: senha123
-- ============================================================
SET NAMES utf8mb4;

INSERT INTO usuarios (id, nome, email, senha_hash, perfil) VALUES
  (1, 'Administrador do Sistema', 'admin@labreserva.com',         '$2a$10$.Xp5/SdRr4O1qawq9/r16.IXoXBtXv60o5u9FcpeqdlBiOBtcnpKC', 'ADMIN'),
  (2, 'Carlos Silva',             'carlos.silva@labreserva.com',  '$2a$10$.Xp5/SdRr4O1qawq9/r16.IXoXBtXv60o5u9FcpeqdlBiOBtcnpKC', 'PROFESSOR'),
  (3, 'Marina Souza',             'marina.souza@labreserva.com',  '$2a$10$.Xp5/SdRr4O1qawq9/r16.IXoXBtXv60o5u9FcpeqdlBiOBtcnpKC', 'PROFESSOR'),
  (4, 'Ana Lima',                 'ana.lima@labreserva.com',      '$2a$10$.Xp5/SdRr4O1qawq9/r16.IXoXBtXv60o5u9FcpeqdlBiOBtcnpKC', 'ALUNO'),
  (5, 'Bruno Costa',              'bruno.costa@labreserva.com',   '$2a$10$.Xp5/SdRr4O1qawq9/r16.IXoXBtXv60o5u9FcpeqdlBiOBtcnpKC', 'ALUNO'),
  (6, 'Carla Mendes',             'carla.mendes@labreserva.com',  '$2a$10$.Xp5/SdRr4O1qawq9/r16.IXoXBtXv60o5u9FcpeqdlBiOBtcnpKC', 'ALUNO');

INSERT INTO laboratorios (id, codigo, nome, capacidade, recursos, ativo) VALUES
  (1, 'LAB01', 'Laboratório de Informática 1', 30, '30 computadores e projetor',               TRUE),
  (2, 'LAB02', 'Laboratório de Informática 2', 25, '25 computadores e quadro branco',          TRUE),
  (3, 'LAB03', 'Laboratório de Redes',         20, '20 computadores, switches e roteadores',   TRUE),
  (4, 'LAB04', 'Laboratório de Hardware',      15, 'Bancadas e ferramentas',                   FALSE);

-- @seg = próxima segunda-feira (sempre de 1 a 7 dias à frente).
-- Offsets negativos caem no passado; positivos (0 a 14) caem em dias úteis futuros.
SET @seg = DATE_ADD(CURDATE(), INTERVAL 7 - WEEKDAY(CURDATE()) DAY);

INSERT INTO reservas
  (laboratorio_id, usuario_id, data, hora_inicio, hora_fim, participantes, finalidade, status, grupo_recorrencia)
VALUES
  -- passadas (todos os status)
  (1, 2, DATE_ADD(@seg, INTERVAL -14 DAY), '08:00', '10:00', 25, 'Aula de Programação Web',                'CONFIRMADA', NULL),
  (2, 4, DATE_ADD(@seg, INTERVAL -13 DAY), '14:00', '16:00',  5, 'Estudo em grupo para a prova de redes',  'CONFIRMADA', NULL),
  (3, 5, DATE_ADD(@seg, INTERVAL -12 DAY), '10:00', '11:00',  4, 'Trabalho de conclusão de curso',         'RECUSADA',   NULL),
  (1, 6, DATE_ADD(@seg, INTERVAL -11 DAY), '19:00', '21:00',  6, 'Monitoria de algoritmos',                'CANCELADA',  NULL),
  (2, 3, DATE_ADD(@seg, INTERVAL  -7 DAY), '09:00', '12:00', 20, 'Aula de Banco de Dados',                 'CONFIRMADA', NULL),
  (1, 4, DATE_ADD(@seg, INTERVAL  -6 DAY), '15:00', '16:00',  3, 'Reunião do grupo de extensão',           'PENDENTE',   NULL),

  -- futuras (todos os status)
  (1, 2, DATE_ADD(@seg, INTERVAL  0 DAY),  '08:00', '10:00', 28, 'Aula de Desenvolvimento Web',            'CONFIRMADA', NULL),
  (2, 3, DATE_ADD(@seg, INTERVAL  0 DAY),  '09:00', '11:00', 20, 'Aula de Banco de Dados (semanal)',       'CONFIRMADA', '3f2b8c1e-5d6a-4b7c-9e10-0a1b2c3d4e5f'),
  (2, 3, DATE_ADD(@seg, INTERVAL  7 DAY),  '09:00', '11:00', 20, 'Aula de Banco de Dados (semanal)',       'CONFIRMADA', '3f2b8c1e-5d6a-4b7c-9e10-0a1b2c3d4e5f'),
  (2, 3, DATE_ADD(@seg, INTERVAL 14 DAY),  '09:00', '11:00', 20, 'Aula de Banco de Dados (semanal)',       'CONFIRMADA', '3f2b8c1e-5d6a-4b7c-9e10-0a1b2c3d4e5f'),
  (1, 4, DATE_ADD(@seg, INTERVAL  1 DAY),  '14:00', '16:00',  5, 'Estudo para a prova de programação',     'PENDENTE',   NULL),
  (3, 5, DATE_ADD(@seg, INTERVAL  2 DAY),  '10:00', '12:00',  4, 'Projeto de redes do semestre',           'PENDENTE',   NULL),
  (1, 6, DATE_ADD(@seg, INTERVAL  2 DAY),  '14:00', '15:00',  6, 'Ensaio de apresentação de trabalho',     'CONFIRMADA', NULL),
  (3, 5, DATE_ADD(@seg, INTERVAL  3 DAY),  '16:00', '17:00',  4, 'Treino de configuração de roteadores',   'RECUSADA',   NULL),
  (1, 4, DATE_ADD(@seg, INTERVAL  4 DAY),  '08:00', '09:00',  3, 'Revisão de exercícios',                  'CANCELADA',  NULL);
