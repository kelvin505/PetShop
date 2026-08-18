CREATE DATABASE DBPet_shop;
USE DBPet_shop;

-- 1. Tabela de Usuários (Tutores)
CREATE TABLE usuarios (
    id_usuario INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(20)
);

-- 2. Tabela de Pets
CREATE TABLE pets (
    id_pet INT PRIMARY KEY AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    nome VARCHAR(50) NOT NULL,
    especie VARCHAR(30) NOT NULL, -- Ex: Cão, Gato
    raca VARCHAR(50),
    idade INT,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
);

-- 3. Tabela de Agendamentos (Serviços)
CREATE TABLE agendamentos (
    id_agendamento INT PRIMARY KEY AUTO_INCREMENT,
    id_pet INT NOT NULL,
    servico VARCHAR(50) NOT NULL, -- Ex: Banho, Tosa, Banho e Tosa
    data_agendamento DATE NOT NULL,
    horario TIME NOT NULL,
    status VARCHAR(20) DEFAULT 'Pendente', -- Ex: Pendente, Concluído, Cancelado
    FOREIGN KEY (id_pet) REFERENCES pets(id_pet) ON DELETE CASCADE
);

INSERT INTO usuarios (nome, email, senha, telefone) VALUES 
('Carlos Silva', 'carlos.silva@email.com', '123456', '(11) 98765-4321'),
('Ana Maria', 'ana.maria@email.com', 'senha123', '(21) 99887-6655'),
('Lucas Pereira', 'lucas.p@email.com', 'minhasenha', '(31) 97766-5544');

INSERT INTO pets (id_usuario, nome, especie, raca, idade) VALUES 
(1, 'Thor', 'Cão', 'Golden Retriever', 3),
(1, 'Mel', 'Gato', 'Siamês', 2),
(2, 'Bob', 'Cão', 'Poodle', 5),
(3, 'Luna', 'Gato', 'Persa', 1);

INSERT INTO agendamentos (id_pet, servico, data_agendamento, horario, status) VALUES 
(1, 'Banho e Tosa', '2026-08-20', '14:00:00', 'Pendente'),
(2, 'Banho', '2026-08-21', '10:30:00', 'Pendente'),
(3, 'Tosa Higiênica', '2026-08-15', '16:00:00', 'Concluído'),
(4, 'Banho', '2026-08-18', '09:00:00', 'Cancelado');

SELECT * FROM usuarios;
SELECT * FROM agendamentos;
SELECT * FROM pets;
