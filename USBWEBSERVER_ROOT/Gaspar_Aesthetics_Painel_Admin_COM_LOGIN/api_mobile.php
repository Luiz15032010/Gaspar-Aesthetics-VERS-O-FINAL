<?php
/**
 * API do aplicativo Gaspar Aesthetics Mobile (versão do painel COM LOGIN).
 *
 * Ações:
 *   POST api_mobile.php  acao=login   usuario=...  senha=...   -> abre a sessão
 *   POST api_mobile.php  acao=logout                           -> encerra a sessão
 *   GET  api_mobile.php?acao=sessao                            -> informa se há sessão ativa
 *   GET  api_mobile.php?acao=bootstrap                         -> dados do painel (exige login)
 *
 * O login usa a mesma regra da tela login.php (função autenticarUsuario em funcoes.php)
 * e a mesma sessão PHP ($_SESSION['admin_logado']) exigida por api_admin.php.
 * Sem sessão válida, as ações protegidas respondem HTTP 401.
 */
session_start();
include 'conexao.php';
include 'funcoes.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store, no-cache, must-revalidate, max-age=0');

function apiMobileResponder($dados, $status = 200) {
    http_response_code($status);
    echo json_encode($dados, JSON_UNESCAPED_UNICODE);
    exit;
}

function apiMobileLogado() {
    return isset($_SESSION['admin_logado']) && $_SESSION['admin_logado'] === true;
}

function apiMobileRows($conn, $sql) {
    $resultado = $conn->query($sql);
    if ($resultado === false) {
        throw new Exception('Erro ao consultar o banco: ' . $conn->error);
    }
    $linhas = array();
    while ($linha = $resultado->fetch_assoc()) {
        $linhas[] = $linha;
    }
    return $linhas;
}

function apiMobileCount($conn, $tabela) {
    $permitidas = array('Cliente', 'Produto', 'Compra');
    if (!in_array($tabela, $permitidas)) {
        throw new Exception('Tabela não permitida para contagem.');
    }
    $resultado = $conn->query('SELECT COUNT(*) AS total FROM `' . $tabela . '`');
    if (!$resultado) {
        throw new Exception('Erro ao contar registros: ' . $conn->error);
    }
    $linha = $resultado->fetch_assoc();
    return (int)$linha['total'];
}

$acao = isset($_POST['acao']) ? $_POST['acao'] : (isset($_GET['acao']) ? $_GET['acao'] : 'bootstrap');
$metodo = $_SERVER['REQUEST_METHOD'];

try {
    // ---------- LOGIN ----------
    if ($acao === 'login') {
        if ($metodo !== 'POST') {
            apiMobileResponder(array('ok' => false, 'erro' => 'Utilize o método POST para fazer login.'), 405);
        }
        $usuario = isset($_POST['usuario']) ? trim($_POST['usuario']) : '';
        $senha = isset($_POST['senha']) ? $_POST['senha'] : '';
        if ($usuario === '' || $senha === '') {
            apiMobileResponder(array('ok' => false, 'erro' => 'Informe usuário e senha.'), 400);
        }

        $nomeLogado = autenticarUsuario($conn, $usuario, $senha);
        if ($nomeLogado === null) {
            apiMobileResponder(array('ok' => false, 'erro' => 'Usuário ou senha inválidos. Tente novamente.'), 401);
        }

        session_regenerate_id(true);
        $_SESSION['admin_logado'] = true;
        $_SESSION['admin_nome'] = $nomeLogado;
        apiMobileResponder(array('ok' => true, 'nome' => $nomeLogado));
    }

    // ---------- LOGOUT ----------
    if ($acao === 'logout') {
        $_SESSION = array();
        if (ini_get('session.use_cookies')) {
            $params = session_get_cookie_params();
            setcookie(session_name(), '', time() - 42000,
                $params['path'], $params['domain'], $params['secure'], $params['httponly']);
        }
        session_destroy();
        apiMobileResponder(array('ok' => true));
    }

    // ---------- SESSÃO ----------
    if ($acao === 'sessao') {
        apiMobileResponder(array(
            'ok' => true,
            'logado' => apiMobileLogado(),
            'nome' => apiMobileLogado() && isset($_SESSION['admin_nome']) ? $_SESSION['admin_nome'] : null
        ));
    }

    // ---------- DADOS (exige login) ----------
    if ($acao !== 'bootstrap') {
        apiMobileResponder(array('ok' => false, 'erro' => 'Ação não reconhecida. Use login, logout, sessao ou bootstrap.'), 400);
    }
    if (!apiMobileLogado()) {
        apiMobileResponder(array('ok' => false, 'erro' => 'Sessão expirada. Faça login novamente.', 'sessaoExpirada' => true), 401);
    }
    if ($metodo !== 'GET') {
        apiMobileResponder(array('ok' => false, 'erro' => 'Utilize o método GET para consultar os dados.'), 405);
    }

    $colProdutoMarca = escolherColuna($conn, 'Produto', array('idMarca', 'fk_Marca_idMarca'));
    $colProdutoCategoria = escolherColuna($conn, 'Produto', array('idCategoria', 'fk_Categoria_idCategoria'));
    $colItemCompraCompra = escolherColuna($conn, 'itemcompra', array('idCompra', 'fk_Compra_idCompra'));
    $colItemCompraProduto = escolherColuna($conn, 'itemcompra', array('idProduto', 'fk_Produto_idProduto'));
    $colCompraVendedor = escolherColuna($conn, 'Compra', array('idVendedor', 'fk_Vendedor_idVendedor'));

    if (tabelaTemColuna($conn, 'Compra', 'fk_Cliente_cpf') && tabelaTemColuna($conn, 'Compra', 'fk_Cliente_idCliente')) {
        $joinCompraCliente = 'cli.cpf = c.fk_Cliente_cpf AND cli.idCliente = c.fk_Cliente_idCliente';
    } else {
        $joinCompraCliente = 'cli.idCliente = c.idCliente';
    }

    $clientes = apiMobileRows($conn,
        "SELECT idCliente, cpf, nome, email, aniversario
         FROM Cliente ORDER BY nome"
    );

    $produtos = apiMobileRows($conn,
        "SELECT p.idProduto, p.nome, p.descricao, p.preco, p.estoque,
                m.idMarca, m.nome AS nomeMarca,
                c.idCategoria, c.nomeCategoria
         FROM Produto p
         LEFT JOIN Marca m ON p.`$colProdutoMarca` = m.idMarca
         LEFT JOIN Categoria c ON p.`$colProdutoCategoria` = c.idCategoria
         ORDER BY p.nome"
    );

    $marcas = apiMobileRows($conn, "SELECT idMarca, nome FROM Marca ORDER BY nome");
    $categorias = apiMobileRows($conn, "SELECT idCategoria, nomeCategoria FROM Categoria ORDER BY nomeCategoria");
    $vendedores = apiMobileRows($conn, "SELECT idVendedor, nome, usuario FROM Vendedor ORDER BY nome");

    $vendas = apiMobileRows($conn,
        "SELECT c.idCompra, c.dataCompra, c.formaDePagamento,
                cli.nome AS nomeCliente, v.nome AS nomeVendedor,
                (SELECT GROUP_CONCAT(CONCAT(p.nome, ' (', ic.quantidade, 'x)') ORDER BY p.nome SEPARATOR ', ')
                 FROM itemcompra ic
                 INNER JOIN Produto p ON p.idProduto = ic.`$colItemCompraProduto`
                 WHERE ic.`$colItemCompraCompra` = c.idCompra) AS itensVenda,
                (SELECT IFNULL(SUM(ic.quantidade * ic.precoPago), 0)
                 FROM itemcompra ic
                 WHERE ic.`$colItemCompraCompra` = c.idCompra) AS totalVenda
         FROM Compra c
         LEFT JOIN Cliente cli ON $joinCompraCliente
         LEFT JOIN Vendedor v ON c.`$colCompraVendedor` = v.idVendedor
         ORDER BY c.dataCompra DESC, c.idCompra DESC"
    );

    $totalEstoqueResult = $conn->query('SELECT IFNULL(SUM(estoque), 0) AS total FROM Produto');
    if (!$totalEstoqueResult) {
        throw new Exception('Erro ao calcular o estoque: ' . $conn->error);
    }
    $totalEstoqueRow = $totalEstoqueResult->fetch_assoc();

    apiMobileResponder(array(
        'ok' => true,
        'usuario' => isset($_SESSION['admin_nome']) ? $_SESSION['admin_nome'] : null,
        'dashboard' => array(
            'totalClientes' => apiMobileCount($conn, 'Cliente'),
            'totalProdutos' => apiMobileCount($conn, 'Produto'),
            'totalEstoque' => (int)$totalEstoqueRow['total'],
            'totalVendas' => apiMobileCount($conn, 'Compra')
        ),
        'produtos' => $produtos,
        'clientes' => $clientes,
        'marcas' => $marcas,
        'categorias' => $categorias,
        'vendedores' => $vendedores,
        'vendas' => $vendas,
        'ultimasVendas' => array_slice($vendas, 0, 5)
    ));
} catch (Exception $e) {
    apiMobileResponder(array('ok' => false, 'erro' => $e->getMessage()), 400);
}
?>
