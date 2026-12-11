package br.com.gasparaesthetics.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.data.BootstrapResponse
import br.com.gasparaesthetics.data.ProductDto
import br.com.gasparaesthetics.ui.components.BotaoExcluir
import br.com.gasparaesthetics.ui.components.BotaoPainel
import br.com.gasparaesthetics.ui.components.CabecalhoTabela
import br.com.gasparaesthetics.ui.components.CampoBusca
import br.com.gasparaesthetics.ui.components.CampoSelecao
import br.com.gasparaesthetics.ui.components.CampoTexto
import br.com.gasparaesthetics.ui.components.EstadoVazio
import br.com.gasparaesthetics.ui.components.EstiloSelo
import br.com.gasparaesthetics.ui.components.LinhaBotoes
import br.com.gasparaesthetics.ui.components.LinhaTabela
import br.com.gasparaesthetics.ui.components.OpcaoSelecao
import br.com.gasparaesthetics.ui.components.PainelCard
import br.com.gasparaesthetics.ui.components.Selo
import br.com.gasparaesthetics.ui.components.TelaRolavel
import br.com.gasparaesthetics.ui.components.TituloPainel
import br.com.gasparaesthetics.ui.components.formatarMoeda
import br.com.gasparaesthetics.ui.theme.CoresPainel

/** Dados do formulário de produto (mesmos campos enviados pelo painel em cadProduto). */
data class NovoProduto(
    val nome: String,
    val descricao: String,
    val preco: String,
    val estoque: String,
    val idMarca: String,
    val idCategoria: String
)

/** Aba "🧴 Produtos": formulário de cadastro + tabela do catálogo. */
@Composable
fun ProdutosScreen(
    dados: BootstrapResponse,
    salvando: Boolean,
    aoCadastrar: (NovoProduto, () -> Unit) -> Unit,
    aoExcluir: (ProductDto) -> Unit
) {
    var busca by remember { mutableStateOf("") }
    val filtrados = dados.produtos.filter {
        it.nome.contains(busca, ignoreCase = true) ||
            (it.nomeMarca ?: "").contains(busca, ignoreCase = true) ||
            (it.nomeCategoria ?: "").contains(busca, ignoreCase = true)
    }

    TelaRolavel {
        TituloPainel("Catálogo de Produtos", "Adicione e organize os cosméticos.")

        PainelCard {
            FormularioProduto(dados = dados, salvando = salvando, aoCadastrar = aoCadastrar)
        }

        PainelCard {
            CampoBusca(busca, { busca = it }, "Buscar produto, marca ou categoria")
            CabecalhoTabela("Produto", "Preço / Estoque")
            if (filtrados.isEmpty()) {
                EstadoVazio(if (busca.isBlank()) "Nenhum produto cadastrado." else "Nenhum produto encontrado para \"$busca\".")
            } else {
                Column {
                    filtrados.forEachIndexed { indice, produto ->
                        LinhaTabela(ultima = indice == filtrados.lastIndex) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(produto.nome, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(produto.nomeMarca ?: "-", fontSize = 12.sp, color = CoresPainel.TextoSuave)
                                Selo(produto.nomeCategoria ?: "-", EstiloSelo.DOURADO)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(formatarMoeda(produto.preco), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("${produto.estoque} un.", fontSize = 12.sp, color = CoresPainel.TextoSuave)
                                BotaoExcluir(onClick = { aoExcluir(produto) }, descricaoAcessivel = "Excluir produto ${produto.nome}")
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Formulário "Cadastrar Produto" (usado aqui e na aba Histórico de Vendas, como no painel). */
@Composable
fun FormularioProduto(
    dados: BootstrapResponse,
    salvando: Boolean,
    aoCadastrar: (NovoProduto, () -> Unit) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var idMarca by remember { mutableStateOf("0") }
    var idCategoria by remember { mutableStateOf("0") }
    var preco by remember { mutableStateOf("") }
    var estoque by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var tentouEnviar by remember { mutableStateOf(false) }

    val precoNumero = preco.replace(',', '.').toDoubleOrNull()
    val estoqueNumero = estoque.toIntOrNull()
    // Mesmas regras do api_admin.php (cadProduto).
    val erroNome = if (nome.isBlank()) "Informe o nome do produto." else null
    val erroPreco = if (precoNumero == null || precoNumero <= 0.0) "Informe um preço maior que zero." else null
    val erroEstoque = if (estoqueNumero == null || estoqueNumero < 0) "Informe um estoque igual ou maior que zero." else null

    CampoTexto("Nome do Produto *", nome, { nome = it.take(100) }, erro = if (tentouEnviar) erroNome else null)
    CampoSelecao(
        rotulo = "Marca (Opcional)",
        chaveSelecionada = idMarca,
        opcoes = listOf(OpcaoSelecao("0", "Sem marca")) + dados.marcas.map { OpcaoSelecao(it.id.toString(), it.nome) },
        aoSelecionar = { idMarca = it }
    )
    CampoSelecao(
        rotulo = "Categoria (Opcional)",
        chaveSelecionada = idCategoria,
        opcoes = listOf(OpcaoSelecao("0", "Sem categoria")) + dados.categorias.map { OpcaoSelecao(it.id.toString(), it.nome) },
        aoSelecionar = { idCategoria = it }
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CampoTexto(
            "Preço (R$) *", preco, { preco = it.filter { c -> c.isDigit() || c == ',' || c == '.' }.take(10) },
            modifier = Modifier.weight(1f), placeholder = "0,00", teclado = KeyboardType.Decimal,
            erro = if (tentouEnviar) erroPreco else null
        )
        CampoTexto(
            "Estoque Inicial *", estoque, { estoque = it.filter(Char::isDigit).take(6) },
            modifier = Modifier.weight(1f), placeholder = "0", teclado = KeyboardType.Number,
            erro = if (tentouEnviar) erroEstoque else null
        )
    }
    CampoTexto("Descrição (Opcional)", descricao, { descricao = it }, linhaUnica = false, acaoTeclado = ImeAction.Default)

    LinhaBotoes {
        BotaoPainel(
            texto = "Cadastrar Produto",
            carregando = salvando,
            onClick = {
                tentouEnviar = true
                if (erroNome == null && erroPreco == null && erroEstoque == null) {
                    aoCadastrar(
                        NovoProduto(nome.trim(), descricao.trim(), precoNumero.toString(), estoqueNumero.toString(), idMarca, idCategoria)
                    ) {
                        nome = ""; idMarca = "0"; idCategoria = "0"; preco = ""; estoque = ""; descricao = ""
                        tentouEnviar = false
                    }
                }
            }
        )
    }
}
