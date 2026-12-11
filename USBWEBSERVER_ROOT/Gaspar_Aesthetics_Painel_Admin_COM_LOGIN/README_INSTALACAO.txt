GASPAR AESTHETICS - PAINEL ADMINISTRATIVO
Pacote compativel com PHP 5.4 / MySQL 5.6 (USBWebserver 8.6)

BANCO DE DADOS UTILIZADO
Este projeto detecta automaticamente as duas estruturas utilizadas no projeto Gaspar Aesthetics (banco original e modelo físico brModelo):
- Cliente: idCliente, nome, cpf, email, aniversario
- Marca: idMarca, nome
- Categoria: idCategoria, nomeCategoria
- Vendedor: idVendedor, nome, usuario, senha
- Produto: idProduto, nome, descricao, preco, estoque e FK de Marca/Categoria (idMarca/idCategoria OU fk_Marca_idMarca/fk_Categoria_idCategoria)
- Compra: idCompra, dataCompra, formaDePagamento e referências de Cliente/Vendedor (idCliente/idVendedor OU FKs do modelo físico)
- itemcompra: idCompra, idProduto, quantidade, precoPago (ou nomes fk_Compra_idCompra/fk_Produto_idProduto do modelo físico)

IMPORTANTE
O painel consulta o banco gaspar_aesthetics e identifica os nomes das chaves estrangeiras.
Ele funciona com o SQL original e com o modelo físico brModelo enviado anteriormente.
Para o modelo físico, utilize o arquivo DADOS_FICTICIOS_MODELO_FISICO.sql incluído neste pacote.

INSTALACAO
1. Extraia este ZIP em uma pasta dentro de:
   USBWebserver v8.6/root/
2. Mantenha a estrutura da pasta assets:
   assets/css/admin.css
   assets/js/admin.js
3. Abra conexao.php e confira as credenciais:
   Host: localhost
   Usuario: root
   Senha: usbw
   Banco: gaspar_aesthetics
4. Inicie o Apache e o MySQL do USBWebserver.
5. Para conferir a conexão e os totais cadastrados, abra verificar_banco.php.
6. Acesse pelo navegador:
   http://localhost:8080/Gaspar_Aesthetics_Painel_Admin_DADOS/TelaAdmin.php
   (ajuste o nome da pasta se voce extrair com outro nome).

O QUE O PAINEL CONSULTA
- Visao Geral: quantidade de clientes, produtos, itens em estoque,
  vendas e as cinco compras mais recentes.
- Clientes: lista os cinco clientes ficticios e permite cadastrar outros.
- Produtos: mostra os 20 produtos, suas marcas, categorias, precos e estoque.
- Marcas, Categorias e Vendedores: consulta os registros inseridos.
- Historico de Vendas: permite cadastrar produtos e registrar vendas.
- verificar_banco.php: confere a conexão e mostra quantos registros existem em cada tabela.

SOBRE AS ULTIMAS 5 VENDAS
O script de dados ficticios cadastra vendedores, clientes, marcas, categorias
e produtos, mas nao cria compras. Por isso, a tabela de ultimas vendas ficara
vazia ate registrar pelo menos uma venda na aba Historico de Vendas.
Ao registrar uma venda, o sistema grava Compra e itemcompra e desconta o
estoque do produto. A Visao Geral atualiza automaticamente as cinco mais
recentes na proxima abertura/atualizacao da pagina.

FUSO HORARIO
O arquivo conexao.php define America/Sao_Paulo antes de qualquer formatacao de datas.
Isso evita os avisos de timezone do PHP no USBWebserver e apresenta datas no horario de Brasilia.

COMPATIBILIDADE
- Nao utiliza operador ??, array_column() ou mysqli fetch_all().
- Detecta automaticamente idMarca/idCategoria ou fk_Marca_idMarca/fk_Categoria_idCategoria.
- Também adapta as referências de Cliente, Vendedor e itemCompra no registro/consulta de vendas.
- O cadastro de vendedor gera hash bcrypt compativel com PHP antigo.
- As consultas mostram uma mensagem de erro do banco caso uma tabela ou
  coluna esperada nao exista.
- O botao Ver Loja nao esta presente.

OBSERVACAO
O ZIP contem os arquivos do painel, nao contem o banco de dados nem substitui
os inserts ficticios. Faca backup antes de alterar ou apagar registros.


ARQUIVO DE DADOS PARA O MODELO FISICO
Se o seu banco foi criado pelo arquivo Modelo_Fisico_Gaspar_Aesthetics.sql,
importe o arquivo DADOS_FICTICIOS_MODELO_FISICO.sql pelo phpMyAdmin > SQL.
Esse script usa os nomes corretos das FKs: fk_Marca_idMarca,
fk_Categoria_idCategoria, fk_Cliente_cpf, fk_Cliente_idCliente,
fk_Vendedor_idVendedor, fk_Compra_idCompra e fk_Produto_idProduto.
A senha inicial dos três vendedores de demonstração é 123456.

============================================================
APLICATIVO MOBILE (GasparAestheticsMobile)
============================================================
Esta pasta também atende o aplicativo Android pelo arquivo api_mobile.php.
- O app usa o MESMO login deste painel (função autenticarUsuario em funcoes.php).
- Endereço no emulador: http://10.0.2.2:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/
- Sem login, api_mobile.php?acao=bootstrap e api_admin.php respondem HTTP 401
  ("Sessão expirada. Faça login novamente."). Isso é o esperado.
- Teste rápido no navegador: api_mobile.php?acao=sessao deve responder {"ok":true,...}.
