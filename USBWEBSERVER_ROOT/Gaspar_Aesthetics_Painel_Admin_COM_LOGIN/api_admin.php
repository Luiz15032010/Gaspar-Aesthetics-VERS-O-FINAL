<?php
session_start();
if (!isset($_SESSION['admin_logado']) || $_SESSION['admin_logado'] !== true) {
    // HTTP 401 permite que o aplicativo mobile volte para a tela de login.
    http_response_code(401);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode(array('ok' => false, 'erro' => 'Sessão expirada. Faça login novamente.', 'sessaoExpirada' => true), JSON_UNESCAPED_UNICODE);
    exit;
}
include 'conexao.php';
include 'funcoes.php';

header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    echo json_encode(array('ok' => false, 'erro' => 'Método inválido'));
    exit;
}

$acao = isset($_POST['acao']) ? $_POST['acao'] : '';
$resposta = array('ok' => false);
$transacaoAtiva = false;

try {
    switch ($acao) {
        case 'cadCliente':
            $nome = limpar($conn, isset($_POST['nome']) ? $_POST['nome'] : '');
            $cpf = limpar($conn, isset($_POST['cpf']) ? $_POST['cpf'] : '');
            $email = limpar($conn, isset($_POST['email']) ? $_POST['email'] : '');
            $nasc = limpar($conn, isset($_POST['nasc']) ? $_POST['nasc'] : '');
            if ($nome === '' || $cpf === '' || $email === '') {
                throw new Exception('Preencha nome, CPF e e-mail do cliente.');
            }
            $nascSql = ($nasc === '') ? 'NULL' : "'$nasc'";
            // idCliente existe como AUTO_INCREMENT no banco original e como inteiro
            // manual na chave composta do modelo físico. Fornecer um valor funciona nos dois.
            $proximoId = consultarTodos($conn, "SELECT IFNULL(MAX(idCliente), 0) + 1 AS proximo FROM Cliente");
            $idNovoCliente = (int)$proximoId[0]['proximo'];
            executarSQL($conn, "INSERT INTO Cliente (idCliente, nome, cpf, email, aniversario) VALUES ($idNovoCliente, '$nome', '$cpf', '$email', $nascSql)");
            $resposta = array('ok' => true);
            break;

        case 'exCliente':
            $id = (int)(isset($_POST['id']) ? $_POST['id'] : 0);
            executarSQL($conn, "DELETE FROM Cliente WHERE idCliente=$id");
            $resposta = array('ok' => true);
            break;

        case 'cadProduto':
            $nome = limpar($conn, isset($_POST['nome']) ? $_POST['nome'] : '');
            $idMarca = (int)(isset($_POST['idMarca']) ? $_POST['idMarca'] : 0);
            $idCat = (int)(isset($_POST['idCategoria']) ? $_POST['idCategoria'] : 0);
            $preco = (float)str_replace(',', '.', isset($_POST['preco']) ? $_POST['preco'] : 0);
            $estoque = (int)(isset($_POST['estoque']) ? $_POST['estoque'] : -1);
            $desc = limpar($conn, isset($_POST['desc']) ? $_POST['desc'] : '');

            if ($nome === '' || $preco <= 0 || $estoque < 0) {
                throw new Exception('Informe o nome, um preço maior que zero e um estoque igual ou maior que zero.');
            }

            $colMarca = escolherColuna($conn, 'Produto', array('idMarca', 'fk_Marca_idMarca'));
            $colCategoria = escolherColuna($conn, 'Produto', array('idCategoria', 'fk_Categoria_idCategoria'));
            $marcaSql = ($idMarca > 0) ? $idMarca : 'NULL';
            $categoriaSql = ($idCat > 0) ? $idCat : 'NULL';
            $descricaoSql = ($desc === '') ? 'NULL' : "'$desc'";
            $colunasProduto = array('nome', 'descricao', 'preco', 'estoque', $colMarca, $colCategoria);
            $valoresProduto = array("'$nome'", $descricaoSql, (string)$preco, (string)$estoque, $marcaSql, $categoriaSql);
            // No modelo físico há também uma coluna textual chamada categoria.
            if (tabelaTemColuna($conn, 'Produto', 'categoria')) {
                $nomeCategoria = '';
                if ($idCat > 0) {
                    $catResultado = consultarTodos($conn, "SELECT nomeCategoria FROM Categoria WHERE idCategoria=$idCat LIMIT 1");
                    if (count($catResultado) > 0) $nomeCategoria = limpar($conn, $catResultado[0]['nomeCategoria']);
                }
                $colunasProduto[] = 'categoria';
                $valoresProduto[] = ($nomeCategoria === '') ? 'NULL' : "'$nomeCategoria'";
            }
            executarSQL($conn, "INSERT INTO Produto (`" . implode('`, `', $colunasProduto) . "`) VALUES (" . implode(', ', $valoresProduto) . ")");
            $resposta = array('ok' => true);
            break;

        case 'registrarVenda':
            $idProduto = (int)(isset($_POST['idProduto']) ? $_POST['idProduto'] : 0);
            $quantidade = (int)(isset($_POST['quantidade']) ? $_POST['quantidade'] : 0);
            $idCliente = (int)(isset($_POST['idCliente']) ? $_POST['idCliente'] : 0);
            $idVendedor = (int)(isset($_POST['idVendedor']) ? $_POST['idVendedor'] : 0);
            $formaPagamento = limpar($conn, isset($_POST['formaDePagamento']) ? $_POST['formaDePagamento'] : '');

            if ($idProduto <= 0 || $quantidade <= 0 || $formaPagamento === '') {
                throw new Exception('Selecione um produto, informe uma quantidade válida e escolha a forma de pagamento.');
            }

            if (!$conn->query('START TRANSACTION')) {
                throw new Exception('Não foi possível iniciar o registro da venda: ' . $conn->error);
            }
            $transacaoAtiva = true;

            $consultaProduto = $conn->query("SELECT idProduto, nome, preco, estoque FROM Produto WHERE idProduto = $idProduto FOR UPDATE");
            if (!$consultaProduto || $consultaProduto->num_rows == 0) {
                throw new Exception('O produto selecionado não foi encontrado.');
            }
            $produtoVenda = $consultaProduto->fetch_assoc();

            if ((int)$produtoVenda['estoque'] < $quantidade) {
                throw new Exception('Estoque insuficiente. Disponível: ' . (int)$produtoVenda['estoque'] . ' unidade(s).');
            }

            $colCompraVendedor = escolherColuna($conn, 'Compra', array('idVendedor', 'fk_Vendedor_idVendedor'));
            $colunasCompra = array('dataCompra', 'formaDePagamento', $colCompraVendedor);
            $valoresCompra = array('NOW()', "'$formaPagamento'", ($idVendedor > 0 ? (string)$idVendedor : 'NULL'));

            if (tabelaTemColuna($conn, 'Compra', 'fk_Cliente_cpf') && tabelaTemColuna($conn, 'Compra', 'fk_Cliente_idCliente')) {
                if ($idCliente > 0) {
                    $dadosClienteVenda = consultarTodos($conn, "SELECT cpf, idCliente FROM Cliente WHERE idCliente=$idCliente LIMIT 1");
                    if (count($dadosClienteVenda) == 0) throw new Exception('O cliente selecionado não foi encontrado.');
                    $cpfClienteVenda = limpar($conn, $dadosClienteVenda[0]['cpf']);
                    $cpfClienteVendaSql = "'" . $cpfClienteVenda . "'";
                    $idClienteVendaSql = (string)$idCliente;
                } else {
                    $cpfClienteVendaSql = 'NULL';
                    $idClienteVendaSql = 'NULL';
                }
                $colunasCompra[] = 'fk_Cliente_cpf';
                $colunasCompra[] = 'fk_Cliente_idCliente';
                $valoresCompra[] = $cpfClienteVendaSql;
                $valoresCompra[] = $idClienteVendaSql;
            } else {
                $colunasCompra[] = 'idCliente';
                $valoresCompra[] = ($idCliente > 0 ? (string)$idCliente : 'NULL');
            }

            executarSQL($conn, "INSERT INTO Compra (`" . implode('`, `', $colunasCompra) . "`) VALUES (" . implode(', ', $valoresCompra) . ")");
            $idCompraNova = (int)$conn->insert_id;
            $precoPago = number_format((float)$produtoVenda['preco'], 2, '.', '');
            $colItemCompra = escolherColuna($conn, 'itemcompra', array('idCompra', 'fk_Compra_idCompra'));
            $colItemProduto = escolherColuna($conn, 'itemcompra', array('idProduto', 'fk_Produto_idProduto'));

            executarSQL($conn, "INSERT INTO itemcompra (`$colItemCompra`, `$colItemProduto`, quantidade, precoPago) VALUES ($idCompraNova, $idProduto, $quantidade, $precoPago)");
            executarSQL($conn, "UPDATE Produto SET estoque = estoque - $quantidade WHERE idProduto = $idProduto AND estoque >= $quantidade");
            if ($conn->affected_rows != 1) {
                throw new Exception('Não foi possível atualizar o estoque do produto.');
            }

            if (!$conn->query('COMMIT')) {
                throw new Exception('Não foi possível concluir a venda: ' . $conn->error);
            }
            $transacaoAtiva = false;
            $resposta = array('ok' => true, 'idCompra' => $idCompraNova);
            break;

        case 'exProduto':
            $id = (int)(isset($_POST['id']) ? $_POST['id'] : 0);
            executarSQL($conn, "DELETE FROM Produto WHERE idProduto=$id");
            $resposta = array('ok' => true);
            break;

        case 'setEstoque':
            $id = (int)(isset($_POST['id']) ? $_POST['id'] : 0);
            $v = (int)(isset($_POST['v']) ? $_POST['v'] : 0);
            if ($v < 0) {
                throw new Exception('O estoque não pode ser negativo.');
            }
            executarSQL($conn, "UPDATE Produto SET estoque=$v WHERE idProduto=$id");
            $resposta = array('ok' => true);
            break;

        case 'cadMarca':
            $nome = limpar($conn, isset($_POST['nome']) ? $_POST['nome'] : '');
            if ($nome === '') throw new Exception('Informe o nome da marca.');
            executarSQL($conn, "INSERT INTO Marca (nome) VALUES ('$nome')");
            $resposta = array('ok' => true);
            break;

        case 'exMarca':
            $id = (int)(isset($_POST['id']) ? $_POST['id'] : 0);
            executarSQL($conn, "DELETE FROM Marca WHERE idMarca=$id");
            $resposta = array('ok' => true);
            break;

        case 'cadCategoria':
            $nome = limpar($conn, isset($_POST['nome']) ? $_POST['nome'] : '');
            if ($nome === '') throw new Exception('Informe o nome da categoria.');
            executarSQL($conn, "INSERT INTO Categoria (nomeCategoria) VALUES ('$nome')");
            $resposta = array('ok' => true);
            break;

        case 'exCategoria':
            $id = (int)(isset($_POST['id']) ? $_POST['id'] : 0);
            executarSQL($conn, "DELETE FROM Categoria WHERE idCategoria=$id");
            $resposta = array('ok' => true);
            break;

        case 'cadVendedor':
            $nome = limpar($conn, isset($_POST['nome']) ? $_POST['nome'] : '');
            $user = limpar($conn, isset($_POST['usuario']) ? $_POST['usuario'] : '');
            $senhaInformada = isset($_POST['senha']) ? $_POST['senha'] : '';
            if ($nome === '' || $user === '' || $senhaInformada === '') {
                throw new Exception('Preencha nome, usuário e senha do vendedor.');
            }
            $senha = gerarHashSenha($senhaInformada);
            executarSQL($conn, "INSERT INTO Vendedor (nome, usuario, senha) VALUES ('$nome', '$user', '$senha')");
            $resposta = array('ok' => true);
            break;

        case 'exVendedor':
            $id = (int)(isset($_POST['id']) ? $_POST['id'] : 0);
            executarSQL($conn, "DELETE FROM Vendedor WHERE idVendedor=$id");
            $resposta = array('ok' => true);
            break;

        default:
            $resposta = array('ok' => false, 'erro' => 'Ação não reconhecida');
    }
} catch (Exception $e) {
    if ($transacaoAtiva) {
        $conn->query('ROLLBACK');
    }
    $resposta = array('ok' => false, 'erro' => $e->getMessage());
}

echo json_encode($resposta);
exit;
?>
