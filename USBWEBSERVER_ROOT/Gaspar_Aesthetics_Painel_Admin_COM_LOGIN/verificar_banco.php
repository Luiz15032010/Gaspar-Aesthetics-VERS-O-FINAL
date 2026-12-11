<?php
include 'conexao.php';
include 'funcoes.php';

$consultas = array(
    'Marcas' => 'Marca',
    'Categorias' => 'Categoria',
    'Vendedores' => 'Vendedor',
    'Clientes' => 'Cliente',
    'Produtos' => 'Produto',
    'Compras / vendas' => 'Compra'
);
$resultados = array();
$erro = '';
$estrutura = ''; 

foreach ($consultas as $rotulo => $tabela) {
    $consulta = $conn->query('SELECT COUNT(*) AS total FROM `' . $tabela . '`');
    if (!$consulta) {
        $erro = $conn->error;
        break;
    }
    $linha = $consulta->fetch_assoc();
    $resultados[$rotulo] = (int)$linha['total'];
}
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Verificação do Banco | Gaspar Aesthetics</title>
    <style>
        body{font-family:Arial,sans-serif;background:#fdf6f0;color:#2c2c2c;margin:0;padding:30px}
        .painel{max-width:700px;margin:30px auto;background:#fff;border-radius:16px;padding:28px;box-shadow:0 8px 28px rgba(0,0,0,.07)}
        h1{color:#b8956a;margin-top:0}.sub{color:#6f6862}
        table{width:100%;border-collapse:collapse;margin-top:20px}td{padding:13px;border-bottom:1px solid #f0e4d9}
        td:last-child{text-align:right;font-weight:bold}.ok{color:#287a45}.erro{background:#fff0f0;border:1px solid #e5aaaa;padding:14px;color:#842020;border-radius:8px}
        a{display:inline-block;margin-top:22px;color:#8d6a3f}
    </style>
</head>
<body>
<div class="painel">
    <h1>Gaspar Aesthetics</h1>
    <p class="sub">Diagnóstico de conexão e leitura do banco de dados.</p>
    <?php if ($erro !== ''): ?>
        <div class="erro"><strong>Não foi possível consultar uma tabela.</strong><br><?php echo htmlspecialchars($erro, ENT_QUOTES, 'UTF-8'); ?></div>
    <?php else: ?>
        <p class="ok"><strong>Conexão com o banco gaspar_aesthetics estabelecida.</strong></p>
        <table>
            <?php foreach ($resultados as $rotulo => $total): ?>
            <tr><td><?php echo htmlspecialchars($rotulo, ENT_QUOTES, 'UTF-8'); ?></td><td><?php echo $total; ?></td></tr>
            <?php endforeach; ?>
        </table>
        <p class="sub">Com os dados fictícios cadastrados, o esperado é: 3 marcas, 6 categorias, 4 vendedores (incluindo o Admin original), 5 clientes e 20 produtos. As compras começam em zero até registrar vendas.</p>
    <?php endif; ?>
    <?php if ($erro === ''): ?>
        <?php
        $marcaProduto = escolherColuna($conn, 'Produto', array('idMarca', 'fk_Marca_idMarca'));
        $categoriaProduto = escolherColuna($conn, 'Produto', array('idCategoria', 'fk_Categoria_idCategoria'));
        ?>
        <p class="sub">Estrutura detectada para Produto: marca = <strong><?php echo htmlspecialchars($marcaProduto, ENT_QUOTES, 'UTF-8'); ?></strong>; categoria = <strong><?php echo htmlspecialchars($categoriaProduto, ENT_QUOTES, 'UTF-8'); ?></strong>.</p>
    <?php endif; ?>
    <a href="TelaAdmin.php">Abrir painel administrativo</a>
</div>
</body>
</html>
