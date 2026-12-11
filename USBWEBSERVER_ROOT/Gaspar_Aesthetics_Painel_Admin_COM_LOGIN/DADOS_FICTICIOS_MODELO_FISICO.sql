-- DADOS FICTICIOS PARA O MODELO FISICO BRMODELO
-- Compatível com a estrutura do arquivo Modelo_Fisico_Gaspar_Aesthetics.sql
-- MySQL 5.6+ / InnoDB. Não apaga dados existentes e evita duplicação por nome/CPF/usuario.

USE gaspar_aesthetics;
SET NAMES utf8mb4;

-- MARCAS
INSERT INTO Marca (nome)
SELECT 'Avon' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Marca WHERE nome='Avon');
INSERT INTO Marca (nome)
SELECT 'Natura' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Marca WHERE nome='Natura');
INSERT INTO Marca (nome)
SELECT 'O Boticário' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Marca WHERE nome='O Boticário');

-- CATEGORIAS
INSERT INTO Categoria (nomeCategoria)
SELECT 'Perfumes' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nomeCategoria='Perfumes');
INSERT INTO Categoria (nomeCategoria)
SELECT 'Maquiagem' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nomeCategoria='Maquiagem');
INSERT INTO Categoria (nomeCategoria)
SELECT 'Cabelo' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nomeCategoria='Cabelo');
INSERT INTO Categoria (nomeCategoria)
SELECT 'Limpeza de Pele' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nomeCategoria='Limpeza de Pele');
INSERT INTO Categoria (nomeCategoria)
SELECT 'Corpo e Banho' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nomeCategoria='Corpo e Banho');
INSERT INTO Categoria (nomeCategoria)
SELECT 'Cuidados Faciais' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Categoria WHERE nomeCategoria='Cuidados Faciais');

-- VENDEDORES: senha inicial dos três = 123456 (hash bcrypt válido)
INSERT INTO Vendedor (nome, usuario, senha)
SELECT 'Ana Carolina Silva', 'ana.silva', '$2y$10$WAwrc/LHGW9gVk1OQWtAFeS.VeJW/scLefCDpLbPlySCV6FhaxuKK'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Vendedor WHERE usuario='ana.silva');
INSERT INTO Vendedor (nome, usuario, senha)
SELECT 'Bruno Henrique Costa', 'bruno.costa', '$2y$10$WAwrc/LHGW9gVk1OQWtAFeS.VeJW/scLefCDpLbPlySCV6FhaxuKK'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Vendedor WHERE usuario='bruno.costa');
INSERT INTO Vendedor (nome, usuario, senha)
SELECT 'Carla Mendes Oliveira', 'carla.mendes', '$2y$10$WAwrc/LHGW9gVk1OQWtAFeS.VeJW/scLefCDpLbPlySCV6FhaxuKK'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Vendedor WHERE usuario='carla.mendes');

-- CLIENTES: idCliente é informado manualmente porque integra a PK composta (cpf, idCliente).
INSERT INTO Cliente (cpf, idCliente, nome, email, aniversario)
SELECT '000.000.000-01', IFNULL((SELECT MAX(idCliente)+1 FROM Cliente),1), 'Mariana Souza', 'mariana@example.com', '2002-05-14'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Cliente WHERE cpf='000.000.000-01');
INSERT INTO Cliente (cpf, idCliente, nome, email, aniversario)
SELECT '000.000.000-02', IFNULL((SELECT MAX(idCliente)+1 FROM Cliente),1), 'Gabriela Ferreira', 'gabriela@example.com', '1998-08-22'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Cliente WHERE cpf='000.000.000-02');
INSERT INTO Cliente (cpf, idCliente, nome, email, aniversario)
SELECT '000.000.000-03', IFNULL((SELECT MAX(idCliente)+1 FROM Cliente),1), 'Lucas Almeida', 'lucas@example.com', '2000-02-10'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Cliente WHERE cpf='000.000.000-03');
INSERT INTO Cliente (cpf, idCliente, nome, email, aniversario)
SELECT '000.000.000-04', IFNULL((SELECT MAX(idCliente)+1 FROM Cliente),1), 'Juliana Martins', 'juliana@example.com', '1995-11-30'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Cliente WHERE cpf='000.000.000-04');
INSERT INTO Cliente (cpf, idCliente, nome, email, aniversario)
SELECT '000.000.000-05', IFNULL((SELECT MAX(idCliente)+1 FROM Cliente),1), 'Rafael Oliveira', 'rafael@example.com', '1999-06-18'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Cliente WHERE cpf='000.000.000-05');

-- PRODUTOS (20)
INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Shampoo Nutrição Intensa', 'Shampoo para cabelos ressecados e danificados.', 29.90, 35, 'Cabelo',
 (SELECT idMarca FROM Marca WHERE nome='Natura' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Cabelo' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Shampoo Nutrição Intensa');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Condicionador Hidratante', 'Condicionador para hidratação dos fios.', 32.90, 28, 'Cabelo',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Cabelo' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Condicionador Hidratante');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Máscara Capilar Reparadora', 'Máscara de tratamento para cabelos danificados.', 45.90, 20, 'Cabelo',
 (SELECT idMarca FROM Marca WHERE nome='O Boticário' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Cabelo' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Máscara Capilar Reparadora');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Óleo Reparador de Pontas', 'Óleo finalizador para cabelos.', 24.90, 40, 'Cabelo',
 (SELECT idMarca FROM Marca WHERE nome='Natura' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Cabelo' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Óleo Reparador de Pontas');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Creme para Pentear', 'Creme para desembaraçar e finalizar os fios.', 27.50, 32, 'Cabelo',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Cabelo' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Creme para Pentear');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Sabonete Facial Purificante', 'Sabonete para limpeza diária do rosto.', 22.90, 45, 'Limpeza de Pele',
 (SELECT idMarca FROM Marca WHERE nome='Natura' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Limpeza de Pele' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Sabonete Facial Purificante');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Água Micelar', 'Produto para remover maquiagem e impurezas.', 31.90, 25, 'Limpeza de Pele',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Limpeza de Pele' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Água Micelar');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Esfoliante Facial', 'Esfoliante para renovação e limpeza da pele.', 26.90, 18, 'Limpeza de Pele',
 (SELECT idMarca FROM Marca WHERE nome='O Boticário' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Limpeza de Pele' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Esfoliante Facial');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Gel de Limpeza Facial', 'Gel de limpeza para uso diário.', 35.90, 22, 'Limpeza de Pele',
 (SELECT idMarca FROM Marca WHERE nome='Natura' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Limpeza de Pele' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Gel de Limpeza Facial');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Hidratante Facial', 'Hidratante facial para uso diário.', 39.90, 30, 'Cuidados Faciais',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Cuidados Faciais' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Hidratante Facial');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Perfume Essencial', 'Fragrância marcante para uso diário.', 119.90, 15, 'Perfumes',
 (SELECT idMarca FROM Marca WHERE nome='Natura' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Perfumes' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Perfume Essencial');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Colônia Floratta', 'Fragrância floral delicada.', 99.90, 12, 'Perfumes',
 (SELECT idMarca FROM Marca WHERE nome='O Boticário' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Perfumes' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Colônia Floratta');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Desodorante Colônia', 'Colônia feminina para o dia a dia.', 79.90, 20, 'Perfumes',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Perfumes' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Desodorante Colônia');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Base Líquida Matte', 'Base de maquiagem com acabamento matte.', 49.90, 25, 'Maquiagem',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Maquiagem' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Base Líquida Matte');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Batom Matte Vermelho', 'Batom com acabamento matte.', 24.90, 40, 'Maquiagem',
 (SELECT idMarca FROM Marca WHERE nome='Natura' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Maquiagem' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Batom Matte Vermelho');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Máscara para Cílios', 'Máscara para destacar os cílios.', 32.90, 30, 'Maquiagem',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Maquiagem' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Máscara para Cílios');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Blush Compacto', 'Blush compacto para maquiagem facial.', 29.90, 22, 'Maquiagem',
 (SELECT idMarca FROM Marca WHERE nome='O Boticário' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Maquiagem' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Blush Compacto');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Loção Hidratante Corporal', 'Loção hidratante para cuidados com o corpo.', 42.90, 35, 'Corpo e Banho',
 (SELECT idMarca FROM Marca WHERE nome='Natura' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Corpo e Banho' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Loção Hidratante Corporal');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Creme para as Mãos', 'Creme hidratante para as mãos.', 19.90, 38, 'Corpo e Banho',
 (SELECT idMarca FROM Marca WHERE nome='Avon' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Corpo e Banho' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Creme para as Mãos');

INSERT INTO Produto (nome, descricao, preco, estoque, categoria, fk_Marca_idMarca, fk_Categoria_idCategoria)
SELECT 'Sabonete Líquido Corporal', 'Sabonete líquido para banho.', 28.90, 26, 'Corpo e Banho',
 (SELECT idMarca FROM Marca WHERE nome='O Boticário' LIMIT 1), (SELECT idCategoria FROM Categoria WHERE nomeCategoria='Corpo e Banho' LIMIT 1)
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM Produto WHERE nome='Sabonete Líquido Corporal');

-- CONFERENCIA DOS REGISTROS
SELECT COUNT(*) AS total_marcas FROM Marca;
SELECT COUNT(*) AS total_categorias FROM Categoria;
SELECT COUNT(*) AS total_vendedores FROM Vendedor;
SELECT COUNT(*) AS total_clientes FROM Cliente;
SELECT COUNT(*) AS total_produtos FROM Produto;

SELECT p.idProduto, p.nome, m.nome AS marca, c.nomeCategoria AS categoria, p.preco, p.estoque
FROM Produto p
LEFT JOIN Marca m ON p.fk_Marca_idMarca = m.idMarca
LEFT JOIN Categoria c ON p.fk_Categoria_idCategoria = c.idCategoria
ORDER BY p.nome;
