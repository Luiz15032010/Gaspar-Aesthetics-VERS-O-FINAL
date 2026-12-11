<?php
function limpar($conn, $valor) {
    if ($valor === null) {
        $valor = '';
    }
    return $conn->real_escape_string(trim($valor));
}

function executarSQL($conn, $sql) {
    $resultado = $conn->query($sql);
    if ($resultado === false) {
        throw new Exception('Erro no banco de dados: ' . $conn->error);
    }
    return $resultado;
}

function consultarTodos($conn, $sql) {
    $resultado = $conn->query($sql);
    if ($resultado === false) {
        die('<div style="margin:30px;padding:20px;background:#fff0f0;border:1px solid #e5aaaa;color:#842020;font-family:Arial,sans-serif;">' .
            '<strong>Erro ao consultar o banco de dados.</strong><br>' .
            htmlspecialchars($conn->error, ENT_QUOTES, 'UTF-8') .
            '<br><br>Confira se o banco gaspar_aesthetics foi importado e se as tabelas possuem a estrutura original.</div>');
    }
    $linhas = array();
    while ($linha = $resultado->fetch_assoc()) {
        $linhas[] = $linha;
    }
    return $linhas;
}


/** Retorna as colunas reais de uma tabela; funciona com o modelo original e o modelo físico do brModelo. */
function listarColunasTabela($conn, $tabela) {
    static $cacheColunas = array();
    if (isset($cacheColunas[$tabela])) {
        return $cacheColunas[$tabela];
    }
    $permitidas = array('Cliente', 'Marca', 'Categoria', 'Vendedor', 'Produto', 'Compra', 'itemcompra');
    if (!in_array($tabela, $permitidas)) {
        throw new Exception('Tabela não permitida para inspeção: ' . $tabela);
    }
    $resultado = $conn->query('SHOW COLUMNS FROM `' . $tabela . '`');
    if (!$resultado) {
        throw new Exception('Não foi possível verificar a estrutura da tabela ' . $tabela . ': ' . $conn->error);
    }
    $colunas = array();
    while ($linha = $resultado->fetch_assoc()) {
        $colunas[] = $linha['Field'];
    }
    $cacheColunas[$tabela] = $colunas;
    return $colunas;
}

function tabelaTemColuna($conn, $tabela, $coluna) {
    return in_array($coluna, listarColunasTabela($conn, $tabela));
}

/** Escolhe a primeira coluna existente entre os nomes usados pelas duas versões do modelo. */
function escolherColuna($conn, $tabela, $opcoes) {
    $colunas = listarColunasTabela($conn, $tabela);
    foreach ($opcoes as $opcao) {
        if (in_array($opcao, $colunas)) {
            return $opcao;
        }
    }
    throw new Exception('Nenhuma coluna compatível encontrada em ' . $tabela . ': ' . implode(', ', $opcoes));
}

function buscarTodos($resultado) {
    $linhas = array();
    if ($resultado) {
        while ($linha = $resultado->fetch_assoc()) {
            $linhas[] = $linha;
        }
    }
    return $linhas;
}

function statusEstoque($estoque) {
    if ($estoque == 0) return array('Sem estoque', 'vermelho');
    if ($estoque <= 5) return array('Baixo', 'amarelo');
    return array('Disponível', 'verde');
}

function formataDinheiro($valor) {
    return 'R$ ' . number_format($valor, 2, ',', '.');
}

function formataData($data) {
    if (!$data || $data === '0000-00-00') return '-';
    $timestamp = strtotime($data);
    if ($timestamp === false) return '-';
    return date('d/m/Y', $timestamp);
}

/** Gera bcrypt em PHP 5.4 e usa password_hash nas versões mais novas. */
function gerarHashSenha($senha) {
    if (function_exists('password_hash')) {
        return password_hash($senha, PASSWORD_DEFAULT);
    }

    $semente = sha1(uniqid(mt_rand(), true), true);
    $sal = substr(strtr(base64_encode($semente), '+', '.'), 0, 22);
    $hash = crypt($senha, '$2y$10$' . $sal);

    if (strlen($hash) < 50 || substr($hash, 0, 4) !== '$2y$') {
        throw new Exception('Não foi possível gerar o hash seguro da senha neste servidor.');
    }
    return $hash;
}

/**
 * Valida o login do painel. Usada pela tela web (login.php) e pelo aplicativo
 * mobile (api_mobile.php), para que as duas formas de acesso sigam a mesma regra.
 * Retorna o nome a exibir quando o login é válido, ou null quando é inválido.
 */
function autenticarUsuario($conn, $usuario, $senha) {
    $usuario = trim((string)$usuario);
    $senha = (string)$senha;

    // 1. Credencial padrão do administrador
    if (($usuario === 'Luiz15032010' && $senha === 'Luiz15032010') ||
        (strcasecmp($usuario, 'admin') === 0 && $senha === 'Luiz15032010') ||
        (strcasecmp($usuario, 'luiz') === 0 && $senha === 'Luiz15032010')) {
        return 'Luiz (Administrador)';
    }

    // 2. Vendedores cadastrados na tabela Vendedor
    if ($usuario === '' || $senha === '') {
        return null;
    }
    $usuarioEsc = limpar($conn, $usuario);
    $res = $conn->query("SELECT idVendedor, nome, usuario, senha FROM Vendedor WHERE usuario = '$usuarioEsc' LIMIT 1");
    if (!$res || $res->num_rows === 0) {
        return null;
    }
    $vend = $res->fetch_assoc();
    $hash = (string)$vend['senha'];

    if (function_exists('password_verify') && password_verify($senha, $hash)) {
        return $vend['nome'];
    }
    if ($hash !== '' && crypt($senha, $hash) === $hash) {
        return $vend['nome'];
    }
    if ($senha === $hash) {
        return $vend['nome'];
    }
    return null;
}
?>