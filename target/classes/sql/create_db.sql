-- Run this in phpMyAdmin or mysql client. Creates database and tables for SistemaLanchonete.
CREATE DATABASE IF NOT EXISTS lanchonete_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE lanchonete_db;

CREATE TABLE IF NOT EXISTS usuarios (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE NOT NULL,
  senha VARCHAR(100) NOT NULL,
  tipo VARCHAR(20) NOT NULL,
  nome VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS produtos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(200) NOT NULL,
  categoria VARCHAR(50) NOT NULL, -- Doce, Salgado, Bebida
  preco DECIMAL(10,2) NOT NULL,
  estoque INT NOT NULL DEFAULT 0,
  imagem VARCHAR(500),
  observacao TEXT
);

CREATE TABLE IF NOT EXISTS pedidos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  usuario_id INT,
  total DECIMAL(10,2),
  status VARCHAR(50) DEFAULT 'AGUARDANDO',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS itens_pedido (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id INT,
  produto_id INT,
  quantidade INT,
  preco_unitario DECIMAL(10,2),
  observacao VARCHAR(300),
  FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
  FOREIGN KEY (produto_id) REFERENCES produtos(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS reservations (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nome_cliente VARCHAR(150),
  mesa_num INT,
  quantidade INT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default users
INSERT IGNORE INTO usuarios (username, senha, tipo, nome) VALUES
('admin', '123', 'ADMIN', 'Administrador'),
('func', '123', 'FUNCIONARIO', 'Funcionario Exemplo'),
('cliente', '123', 'CLIENTE', 'Cliente Exemplo');