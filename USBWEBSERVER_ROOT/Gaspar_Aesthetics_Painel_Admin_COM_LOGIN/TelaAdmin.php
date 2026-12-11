<?php
session_start();
if (!isset($_SESSION['admin_logado']) || $_SESSION['admin_logado'] !== true) {
    header('Location: login.php');
    exit;
}
include 'conexao.php';
include 'funcoes.php';

$aba = isset($_GET['aba']) ? $_GET['aba'] : 'visao';

// Detecta automaticamente os nomes das FKs: modelo original (idMarca/idCategoria)
// ou modelo físico do brModelo (fk_Marca_idMarca/fk_Categoria_idCategoria).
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

$clientes = consultarTodos($conn, "SELECT * FROM Cliente ORDER BY nome");
$marcas = consultarTodos($conn, "SELECT * FROM Marca ORDER BY nome");
$categorias = consultarTodos($conn, "SELECT * FROM Categoria ORDER BY nomeCategoria");
$vendedores = consultarTodos($conn, "SELECT * FROM Vendedor ORDER BY nome");

$produtos = consultarTodos($conn, "
    SELECT p.*, m.nome AS nomeMarca, c.nomeCategoria AS nomeCat
    FROM Produto p
    LEFT JOIN Marca m ON p.`$colProdutoMarca` = m.idMarca
    LEFT JOIN Categoria c ON p.`$colProdutoCategoria` = c.idCategoria
    ORDER BY p.nome
");

$compras = consultarTodos($conn, "
    SELECT c.*, cli.nome AS nomeCliente, v.nome AS nomeVendedor,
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
    ORDER BY c.dataCompra DESC, c.idCompra DESC
");

$ultimasCompras = array_slice($compras, 0, 5);
$total_vendas = count($compras);
$total_estoque = 0;
foreach ($produtos as $produto) {
    $total_estoque += isset($produto['estoque']) ? (int)$produto['estoque'] : 0;
}
?>
<!DOCTYPE html>
<html lang="pt-BR">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Painel Admin | Gaspar Aesthetics</title>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@700&family=Poppins:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="assets/css/admin.css">
</head>

<body>

    <header class="topo">
        <div style="display:flex; align-items:center;">
            <div class="logo">Gaspar Aesthetics</div>
            <span class="tag">Painel de Controle</span>
        </div>
        <div class="acoes">
            <a href="logout.php" class="botao">Sair</a>
        </div>
    </header>

    <div class="boas-vindas">
        <h2>Bem-vindo ao Gerenciamento</h2>
        <p style="font-size:.75rem; letter-spacing:3px; text-transform:uppercase; color:#6f6862; font-weight: 600;">Gestão completa do sistema</p>
    </div>

    <div class="layout">
        <aside class="menu">
            <h3 style="padding: 10px; color:#b8956a; font-family:'Playfair Display';">Navegação</h3>
            <div class="item <?=$aba=='visao'?'ativo':''?>" onclick="abrirAba('visao',this)">📊 Visão Geral</div>
            <div class="item <?=$aba=='clientes'?'ativo':''?>" onclick="abrirAba('clientes',this)">👥 Clientes</div>
            <div class="item <?=$aba=='produtos'?'ativo':''?>" onclick="abrirAba('produtos',this)">🧴 Produtos</div>
            <div class="item <?=$aba=='estoque'?'ativo':''?>" onclick="abrirAba('estoque',this)">📦 Estoque</div>

            <hr style="border:0; border-top:1px solid #f0e4d9; margin:15px 0;">

            <div class="item <?=$aba=='marcas'?'ativo':''?>" onclick="abrirAba('marcas',this)">🏷️ Marcas</div>
            <div class="item <?=$aba=='categorias'?'ativo':''?>" onclick="abrirAba('categorias',this)">📑 Categorias</div>
            <div class="item <?=$aba=='vendedores'?'ativo':''?>" onclick="abrirAba('vendedores',this)">💼 Vendedores</div>
            <div class="item <?=$aba=='compras'?'ativo':''?>" onclick="abrirAba('compras',this)">🛒 Histórico de Vendas</div>
        </aside>

        <main class="conteudo">

            <div id="visao" class="painel" style="display:<?=$aba=='visao'?'block':'none'?>">
                <h1>Visão Geral</h1>
                <p class="subtitulo">Resumo rápido do seu negócio.</p>
                <div class="stats">
                    <div class="stat">
                        <div class="stat-icone">👥</div>
                        <div class="stat-info"><strong><?=count($clientes)?></strong><span>Clientes Cadastrados</span></div>
                    </div>
                    <div class="stat">
                        <div class="stat-icone">🧴</div>
                        <div class="stat-info"><strong><?=count($produtos)?></strong><span>Produtos no Catálogo</span></div>
                    </div>
                    <div class="stat">
                        <div class="stat-icone">📦</div>
                        <div class="stat-info"><strong><?=$total_estoque?></strong><span>Itens em Estoque</span></div>
                    </div>
                    <div class="stat">
                        <div class="stat-icone">💰</div>
                        <div class="stat-info"><strong><?=$total_vendas?></strong><span>Vendas Realizadas</span></div>
                    </div>
                </div>

                <div class="card">
                    <h3 style="margin-bottom: 15px; font-family: 'Playfair Display';">Últimas 5 Vendas</h3>
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>Data</td>
                            <td>Produtos vendidos</td>
                            <td>Cliente</td>
                            <td>Vendedor</td>
                            <td>Pagamento</td>
                            <td>Total</td>
                        </tr>
                        <?php foreach($ultimasCompras as $c): ?>
                        <tr>
                            <td><?=date('d/m/Y H:i', strtotime($c['dataCompra']))?></td>
                            <td><?=htmlspecialchars(!empty($c['itensVenda']) ? $c['itensVenda'] : 'Itens não disponíveis')?></td>
                            <td><strong><?=htmlspecialchars(!empty($c['nomeCliente']) ? $c['nomeCliente'] : 'Venda sem cliente cadastrado')?></strong></td>
                            <td><?=htmlspecialchars(!empty($c['nomeVendedor']) ? $c['nomeVendedor'] : 'Não informado')?></td>
                            <td><span class="badge roxo"><?=htmlspecialchars(!empty($c['formaDePagamento']) ? $c['formaDePagamento'] : 'Não informado')?></span></td>
                            <td><strong><?=formataDinheiro($c['totalVenda'])?></strong></td>
                        </tr>
                        <?php endforeach; if(!$compras) echo "<tr><td colspan='6' style='text-align:center;'>Nenhuma venda registrada.</td></tr>"; ?>
                    </table>
                </div>
            </div>

            <div id="clientes" class="painel" style="display:<?=$aba=='clientes'?'block':'none'?>">
                <h1>Gestão de Clientes</h1>
                <p class="subtitulo">Cadastre e gerencie os clientes da loja.</p>
                <div class="card">
                    <form class="formulario" onsubmit="cadastrarCliente(event)">
                        <div class="campo"><label>Nome Completo *</label><input type="text" name="nome" required></div>
                        <div class="campo"><label>CPF *</label><input type="text" name="cpf" placeholder="000.000.000-00" required></div>
                        <div class="campo"><label>E-mail *</label><input type="email" name="email" required></div>
                        <div class="campo"><label>Aniversário</label><input type="date" name="nasc"></div>
                        <div style="width:100%; text-align:right;"><button type="submit" class="botao">Cadastrar Cliente</button></div>
                    </form>
                </div>
                <div class="card">
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>Nome</td>
                            <td>CPF</td>
                            <td>E-mail</td>
                            <td>Aniversário</td>
                            <td>Ações</td>
                        </tr>
                        <?php foreach($clientes as $c): ?>
                        <tr>
                            <td><strong><?=htmlspecialchars($c['nome'])?></strong></td>
                            <td><?=htmlspecialchars($c['cpf'])?></td>
                            <td><?=htmlspecialchars($c['email'])?></td>
                            <td><?=formataData($c['aniversario'])?></td>
                            <td><button class="botao botao-perigo botao-pequeno" onclick="excluirCliente(<?=$c['idCliente']?>)">Excluir</button></td>
                        </tr>
                        <?php endforeach; ?>
                    </table>
                </div>
            </div>

            <div id="produtos" class="painel" style="display:<?=$aba=='produtos'?'block':'none'?>">
                <h1>Catálogo de Produtos</h1>
                <p class="subtitulo">Adicione e organize os cosméticos.</p>
                <div class="card">
                    <form class="formulario" onsubmit="cadastrarProduto(event)">
                        <div class="campo"><label>Nome do Produto *</label><input type="text" name="nome" required></div>
                        <div class="campo">
                            <label>Marca (Opcional)</label>
                            <select name="idMarca">
                                <option value="0">Sem marca</option>
                                <?php foreach($marcas as $m): ?>
                                <option value="<?=$m['idMarca']?>"><?=htmlspecialchars($m['nome'])?></option>
                                <?php endforeach; ?>
                            </select>
                        </div>
                        <div class="campo">
                            <label>Categoria (Opcional)</label>
                            <select name="idCategoria">
                                <option value="0">Sem categoria</option>
                                <?php foreach($categorias as $cat): ?>
                                <option value="<?=$cat['idCategoria']?>"><?=htmlspecialchars($cat['nomeCategoria'])?></option>
                                <?php endforeach; ?>
                            </select>
                        </div>
                        <div class="campo"><label>Preço (R$) *</label><input type="number" step="0.01" name="preco" required></div>
                        <div class="campo"><label>Estoque Inicial *</label><input type="number" name="estoque" required></div>
                        <div class="campo" style="flex: 100%;"><label>Descrição (Opcional)</label><input type="text" name="desc"></div>
                        <div style="width:100%; text-align:right;"><button type="submit" class="botao">Cadastrar Produto</button></div>
                    </form>
                </div>
                <div class="card">
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>Produto</td>
                            <td>Marca</td>
                            <td>Categoria</td>
                            <td>Preço</td>
                            <td>Estoque</td>
                            <td>Ações</td>
                        </tr>
                        <?php foreach($produtos as $p): ?>
                        <tr>
                            <td><strong><?=htmlspecialchars($p['nome'])?></strong></td>
                            <td><?=htmlspecialchars((isset($p['nomeMarca']) ? $p['nomeMarca'] : '-'))?></td>
                            <td><span class="badge" style="background:#f8eee6; color:#b8956a;"><?=htmlspecialchars((isset($p['nomeCat']) ? $p['nomeCat'] : '-'))?></span></td>
                            <td><?=formataDinheiro($p['preco'])?></td>
                            <td><?=$p['estoque']?> un.</td>
                            <td><button class="botao botao-perigo botao-pequeno" onclick="excluirProduto(<?=$p['idProduto']?>)">Excluir</button></td>
                        </tr>
                        <?php endforeach; ?>
                    </table>
                </div>
            </div>

            <div id="estoque" class="painel" style="display:<?=$aba=='estoque'?'block':'none'?>">
                <h1>Controle de Estoque</h1>
                <p class="subtitulo">Ajuste a entrada e saída rápida de produtos.</p>
                <div class="card">
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>Produto</td>
                            <td>Estoque Atual</td>
                            <td>Status</td>
                            <td style="text-align:center;">Ajustar</td>
                        </tr>
                        <?php foreach($produtos as $p): 
                            list($textoStatus, $classeStatus) = statusEstoque($p['estoque']);
                        ?>
                        <tr>
                            <td><strong><?=htmlspecialchars($p['nome'])?></strong><br><small style="color:#888;"><?=htmlspecialchars((isset($p['nomeMarca']) ? $p['nomeMarca'] : ''))?></small></td>
                            <td><strong id="un-<?=$p['idProduto']?>"><?=$p['estoque']?> un.</strong></td>
                            <td><span class="badge <?=$classeStatus?>" id="st-<?=$p['idProduto']?>"><?=$textoStatus?></span></td>
                            <td>
                                <div class="estoque">
                                    <button class="qty" onclick="mudarEstoque(<?=$p['idProduto']?>,-1)">−</button>
                                    <span id="est-<?=$p['idProduto']?>" style="font-weight:700; min-width:40px; text-align:center; font-size:1.1rem;"><?=$p['estoque']?></span>
                                    <button class="qty" onclick="mudarEstoque(<?=$p['idProduto']?>,1)">+</button>
                                </div>
                            </td>
                        </tr>
                        <?php endforeach; ?>
                    </table>
                </div>
            </div>

            <div id="marcas" class="painel" style="display:<?=$aba=='marcas'?'block':'none'?>">
                <h1>Marcas</h1>
                <p class="subtitulo">Gerencie as marcas dos cosméticos.</p>
                <div class="card">
                    <form class="formulario" onsubmit="cadastrarMarca(event)">
                        <div class="campo"><label>Nome da Marca *</label><input type="text" name="nome" required></div>
                        <div style="width:100%; text-align:right;"><button type="submit" class="botao">Cadastrar Marca</button></div>
                    </form>
                </div>
                <div class="card">
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>ID</td>
                            <td>Nome</td>
                            <td>Ações</td>
                        </tr>
                        <?php foreach($marcas as $m): ?>
                        <tr>
                            <td>#<?=$m['idMarca']?></td>
                            <td><strong><?=htmlspecialchars($m['nome'])?></strong></td>
                            <td><button class="botao botao-perigo botao-pequeno" onclick="excluirMarca(<?=$m['idMarca']?>)">Excluir</button></td>
                        </tr>
                        <?php endforeach; ?>
                    </table>
                </div>
            </div>

            <div id="categorias" class="painel" style="display:<?=$aba=='categorias'?'block':'none'?>">
                <h1>Categorias</h1>
                <p class="subtitulo">Organize o catálogo por categorias.</p>
                <div class="card">
                    <form class="formulario" onsubmit="cadastrarCategoria(event)">
                        <div class="campo"><label>Nome da Categoria *</label><input type="text" name="nome" required></div>
                        <div style="width:100%; text-align:right;"><button type="submit" class="botao">Cadastrar Categoria</button></div>
                    </form>
                </div>
                <div class="card">
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>ID</td>
                            <td>Nome</td>
                            <td>Ações</td>
                        </tr>
                        <?php foreach($categorias as $cat): ?>
                        <tr>
                            <td>#<?=$cat['idCategoria']?></td>
                            <td><strong><?=htmlspecialchars($cat['nomeCategoria'])?></strong></td>
                            <td><button class="botao botao-perigo botao-pequeno" onclick="excluirCategoria(<?=$cat['idCategoria']?>)">Excluir</button></td>
                        </tr>
                        <?php endforeach; ?>
                    </table>
                </div>
            </div>

            <div id="vendedores" class="painel" style="display:<?=$aba=='vendedores'?'block':'none'?>">
                <h1>Equipe de Vendas</h1>
                <p class="subtitulo">Cadastre os funcionários com acesso ao sistema.</p>
                <div class="card">
                    <form class="formulario" onsubmit="cadastrarVendedor(event)">
                        <div class="campo"><label>Nome Completo *</label><input type="text" name="nome" required></div>
                        <div class="campo"><label>Usuário (Login) *</label><input type="text" name="usuario" required></div>
                        <div class="campo"><label>Senha *</label><input type="password" name="senha" required></div>
                        <div style="width:100%; text-align:right;"><button type="submit" class="botao">Cadastrar Vendedor</button></div>
                    </form>
                </div>
                <div class="card">
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>Nome</td>
                            <td>Usuário</td>
                            <td>Ações</td>
                        </tr>
                        <?php foreach($vendedores as $v): ?>
                        <tr>
                            <td><strong><?=htmlspecialchars($v['nome'])?></strong></td>
                            <td>@<?=htmlspecialchars($v['usuario'])?></td>
                            <td><button class="botao botao-perigo botao-pequeno" onclick="excluirVendedor(<?=$v['idVendedor']?>)">Excluir</button></td>
                        </tr>
                        <?php endforeach; ?>
                    </table>
                </div>
            </div>

            <div id="compras" class="painel" style="display:<?=$aba=='compras'?'block':'none'?>">
                <h1>Histórico de Vendas</h1>
                <p class="subtitulo">Cadastre produtos, registre vendas e acompanhe as compras realizadas.</p>

                <div class="card">
                    <h3 class="titulo-card">Cadastrar Produto</h3>
                    <p class="texto-ajuda">O produto será salvo no catálogo e ficará disponível para selecionar em uma venda. O cadastro, sozinho, não gera uma venda.</p>
                    <form class="formulario" data-redirect="compras" onsubmit="cadastrarProduto(event)">
                        <div class="campo"><label>Nome do Produto *</label><input type="text" name="nome" maxlength="100" required></div>
                        <div class="campo">
                            <label>Marca (Opcional)</label>
                            <select name="idMarca">
                                <option value="0">Sem marca</option>
                                <?php foreach($marcas as $m): ?>
                                <option value="<?=$m['idMarca']?>"><?=htmlspecialchars($m['nome'])?></option>
                                <?php endforeach; ?>
                            </select>
                        </div>
                        <div class="campo">
                            <label>Categoria (Opcional)</label>
                            <select name="idCategoria">
                                <option value="0">Sem categoria</option>
                                <?php foreach($categorias as $cat): ?>
                                <option value="<?=$cat['idCategoria']?>"><?=htmlspecialchars($cat['nomeCategoria'])?></option>
                                <?php endforeach; ?>
                            </select>
                        </div>
                        <div class="campo"><label>Preço de Venda (R$) *</label><input type="number" name="preco" min="0.01" step="0.01" required></div>
                        <div class="campo"><label>Estoque Inicial *</label><input type="number" name="estoque" min="0" step="1" required></div>
                        <div class="campo campo-largo"><label>Descrição (Opcional)</label><input type="text" name="desc"></div>
                        <div class="linha-botoes"><button type="submit" class="botao">Cadastrar Produto</button></div>
                    </form>
                </div>

                <div class="card">
                    <h3 class="titulo-card">Registrar Venda</h3>
                    <p class="texto-ajuda">Ao confirmar, o sistema grava a venda em Compra, o produto em itemcompra e desconta a quantidade do estoque.</p>
                    <form class="formulario" onsubmit="registrarVenda(event)">
                        <div class="campo campo-largo">
                            <label>Produto *</label>
                            <select name="idProduto" required>
                                <option value="">Selecione um produto...</option>
                                <?php foreach($produtos as $p): ?>
                                <option value="<?=$p['idProduto']?>" <?php if((int)$p['estoque'] <= 0) echo 'disabled'; ?>>
                                    <?=htmlspecialchars($p['nome'])?> — <?=formataDinheiro($p['preco'])?> (Estoque: <?=$p['estoque']?>)
                                </option>
                                <?php endforeach; ?>
                            </select>
                        </div>
                        <div class="campo"><label>Quantidade *</label><input type="number" name="quantidade" min="1" step="1" value="1" required></div>
                        <div class="campo">
                            <label>Cliente (Opcional)</label>
                            <select name="idCliente">
                                <option value="0">Venda sem cliente cadastrado</option>
                                <?php foreach($clientes as $cli): ?>
                                <option value="<?=$cli['idCliente']?>"><?=htmlspecialchars($cli['nome'])?></option>
                                <?php endforeach; ?>
                            </select>
                        </div>
                        <div class="campo">
                            <label>Vendedor (Opcional)</label>
                            <select name="idVendedor">
                                <option value="0">Não informado</option>
                                <?php foreach($vendedores as $vend): ?>
                                <option value="<?=$vend['idVendedor']?>"><?=htmlspecialchars($vend['nome'])?></option>
                                <?php endforeach; ?>
                            </select>
                        </div>
                        <div class="campo">
                            <label>Forma de Pagamento *</label>
                            <select name="formaDePagamento" required>
                                <option value="">Selecione...</option>
                                <option value="Pix">Pix</option>
                                <option value="Dinheiro">Dinheiro</option>
                                <option value="Cartão de crédito">Cartão de crédito</option>
                                <option value="Cartão de débito">Cartão de débito</option>
                                <option value="Transferência">Transferência</option>
                            </select>
                        </div>
                        <div class="linha-botoes"><button type="submit" class="botao">Confirmar Venda</button></div>
                    </form>
                </div>

                <div class="card">
                    <h3 class="titulo-card">Vendas Registradas</h3>
                    <table class="tabela">
                        <tr class="cabecalho">
                            <td>ID</td>
                            <td>Data</td>
                            <td>Produtos</td>
                            <td>Cliente</td>
                            <td>Vendedor</td>
                            <td>Pagamento</td>
                            <td>Total</td>
                        </tr>
                        <?php foreach($compras as $comp): ?>
                        <tr>
                            <td>#<?=$comp['idCompra']?></td>
                            <td><?=date('d/m/Y H:i', strtotime($comp['dataCompra']))?></td>
                            <td><?=htmlspecialchars(!empty($comp['itensVenda']) ? $comp['itensVenda'] : 'Itens não disponíveis')?></td>
                            <td><strong><?=htmlspecialchars(!empty($comp['nomeCliente']) ? $comp['nomeCliente'] : 'Venda sem cliente cadastrado')?></strong></td>
                            <td><?=htmlspecialchars(!empty($comp['nomeVendedor']) ? $comp['nomeVendedor'] : 'Não informado')?></td>
                            <td><span class="badge roxo"><?=htmlspecialchars(!empty($comp['formaDePagamento']) ? $comp['formaDePagamento'] : 'Não informado')?></span></td>
                            <td><strong><?=formataDinheiro($comp['totalVenda'])?></strong></td>
                        </tr>
                        <?php endforeach; if(!$compras) echo "<tr><td colspan='7' style='text-align:center;'>Nenhuma venda registrada até o momento.</td></tr>"; ?>
                    </table>
                </div>
            </div>

        </main>
    </div>

    <script src="assets/js/admin.js"></script>
</body>

</html>