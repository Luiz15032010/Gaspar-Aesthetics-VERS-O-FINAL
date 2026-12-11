package br.com.gasparaesthetics.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.data.BootstrapResponse
import br.com.gasparaesthetics.data.SaleDto
import br.com.gasparaesthetics.ui.components.BotaoPainel
import br.com.gasparaesthetics.ui.components.CampoSelecao
import br.com.gasparaesthetics.ui.components.CampoTexto
import br.com.gasparaesthetics.ui.components.EstadoVazio
import br.com.gasparaesthetics.ui.components.EstiloSelo
import br.com.gasparaesthetics.ui.components.LinhaBotoes
import br.com.gasparaesthetics.ui.components.OpcaoSelecao
import br.com.gasparaesthetics.ui.components.PainelCard
import br.com.gasparaesthetics.ui.components.Selo
import br.com.gasparaesthetics.ui.components.TelaRolavel
import br.com.gasparaesthetics.ui.components.TextoAjuda
import br.com.gasparaesthetics.ui.components.TituloCard
import br.com.gasparaesthetics.ui.components.TituloPainel
import br.com.gasparaesthetics.ui.components.formatarDataHora
import br.com.gasparaesthetics.ui.components.formatarMoeda
import br.com.gasparaesthetics.ui.theme.CoresPainel

/** Dados do formulário "Registrar Venda" (mesmos campos do painel). */
data class NovaVenda(
    val idProduto: String,
    val quantidade: String,
    val idCliente: String,
    val idVendedor: String,
    val formaDePagamento: String
)

/** Mesmas opções do <select name="formaDePagamento"> do painel. */
private val formasDePagamento = listOf("Pix", "Dinheiro", "Cartão de crédito", "Cartão de débito", "Transferência")

/** Aba "🛒 Histórico de Vendas": cadastrar produto, registrar venda e listar as vendas. */
@Composable
fun VendasScreen(
    dados: BootstrapResponse,
    salvando: Boolean,
    aoCadastrarProduto: (NovoProduto, () -> Unit) -> Unit,
    aoRegistrarVenda: (NovaVenda, () -> Unit) -> Unit
) {
    TelaRolavel {
        TituloPainel("Histórico de Vendas", "Cadastre produtos, registre vendas e acompanhe as compras realizadas.")

        PainelCard {
            TituloCard("Cadastrar Produto")
            TextoAjuda("O produto será salvo no catálogo e ficará disponível para selecionar em uma venda. O cadastro, sozinho, não gera uma venda.")
            FormularioProduto(dados = dados, salvando = salvando, aoCadastrar = aoCadastrarProduto)
        }

        PainelCard {
            TituloCard("Registrar Venda")
            TextoAjuda("Ao confirmar, o sistema grava a venda em Compra, o produto em itemcompra e desconta a quantidade do estoque.")
            FormularioVenda(dados = dados, salvando = salvando, aoRegistrar = aoRegistrarVenda)
        }

        PainelCard {
            TituloCard("Vendas Registradas")
            if (dados.vendas.isEmpty()) {
                EstadoVazio("Nenhuma venda registrada até o momento.")
            } else {
                Column {
                    dados.vendas.forEachIndexed { indice, venda ->
                        LinhaVenda(venda = venda, mostrarId = true, ultima = indice == dados.vendas.lastIndex)
                    }
                }
            }
        }
    }
}

@Composable
private fun FormularioVenda(
    dados: BootstrapResponse,
    salvando: Boolean,
    aoRegistrar: (NovaVenda, () -> Unit) -> Unit
) {
    var idProduto by remember { mutableStateOf("") }
    var quantidade by remember { mutableStateOf("1") }
    var idCliente by remember { mutableStateOf("0") }
    var idVendedor by remember { mutableStateOf("0") }
    var pagamento by remember { mutableStateOf("") }
    var tentouEnviar by remember { mutableStateOf(false) }

    val produto = dados.produtos.firstOrNull { it.id.toString() == idProduto }
    val qtd = quantidade.toIntOrNull() ?: 0

    // Mesmas regras do api_admin.php, verificadas antes de enviar (prevenção de erros).
    val erroProduto = if (produto == null) "Selecione um produto." else null
    val erroQuantidade = when {
        qtd <= 0 -> "Informe uma quantidade maior que zero."
        produto != null && qtd > produto.estoque -> "Estoque insuficiente. Disponível: ${produto.estoque} unidade(s)."
        else -> null
    }
    val erroPagamento = if (pagamento.isBlank()) "Escolha a forma de pagamento." else null
    val valido = erroProduto == null && erroQuantidade == null && erroPagamento == null

    CampoSelecao(
        rotulo = "Produto *",
        chaveSelecionada = idProduto,
        opcoes = dados.produtos.map {
            // Como no painel, produtos sem estoque aparecem desabilitados.
            OpcaoSelecao(it.id.toString(), "${it.nome} — ${formatarMoeda(it.preco)} (Estoque: ${it.estoque})", habilitada = it.estoque > 0)
        },
        aoSelecionar = { idProduto = it },
        textoVazio = "Selecione um produto...",
        erro = if (tentouEnviar) erroProduto else null
    )
    CampoTexto(
        rotulo = "Quantidade *",
        valor = quantidade,
        aoMudar = { quantidade = it.filter(Char::isDigit).take(4) },
        teclado = KeyboardType.Number,
        // O aviso de estoque insuficiente aparece na hora, sem esperar o envio.
        erro = if (tentouEnviar || (produto != null && qtd > produto.estoque)) erroQuantidade else null
    )
    CampoSelecao(
        rotulo = "Cliente (Opcional)",
        chaveSelecionada = idCliente,
        opcoes = listOf(OpcaoSelecao("0", "Venda sem cliente cadastrado")) + dados.clientes.map { OpcaoSelecao(it.id.toString(), it.nome) },
        aoSelecionar = { idCliente = it }
    )
    CampoSelecao(
        rotulo = "Vendedor (Opcional)",
        chaveSelecionada = idVendedor,
        opcoes = listOf(OpcaoSelecao("0", "Não informado")) + dados.vendedores.map { OpcaoSelecao(it.id.toString(), it.nome) },
        aoSelecionar = { idVendedor = it }
    )
    CampoSelecao(
        rotulo = "Forma de Pagamento *",
        chaveSelecionada = pagamento,
        opcoes = formasDePagamento.map { OpcaoSelecao(it, it) },
        aoSelecionar = { pagamento = it },
        erro = if (tentouEnviar) erroPagamento else null
    )

    if (produto != null && qtd > 0) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CoresPainel.CabecalhoTabela, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Total da venda", fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(formatarMoeda(produto.preco * qtd), fontWeight = FontWeight.Bold, color = CoresPainel.DouradoEscuro)
        }
    }

    LinhaBotoes {
        BotaoPainel(
            texto = "Confirmar Venda",
            carregando = salvando,
            onClick = {
                tentouEnviar = true
                if (valido) {
                    aoRegistrar(NovaVenda(idProduto, qtd.toString(), idCliente, idVendedor, pagamento)) {
                        idProduto = ""
                        quantidade = "1"
                        idCliente = "0"
                        idVendedor = "0"
                        pagamento = ""
                        tentouEnviar = false
                    }
                }
            }
        )
    }
}

/** Uma venda nas tabelas "Últimas 5 Vendas" e "Vendas Registradas". */
@Composable
fun LinhaVenda(venda: SaleDto, mostrarId: Boolean, ultima: Boolean) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    (if (mostrarId) "#${venda.id} · " else "") + formatarDataHora(venda.dataCompra),
                    fontSize = 12.sp,
                    color = CoresPainel.TextoSuave,
                    modifier = Modifier.weight(1f)
                )
                Text(formatarMoeda(venda.totalVenda), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Text(
                venda.itensVenda?.takeIf { it.isNotBlank() } ?: "Itens não disponíveis",
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                venda.nomeCliente?.takeIf { it.isNotBlank() } ?: "Venda sem cliente cadastrado",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Vendedor: " + (venda.nomeVendedor?.takeIf { it.isNotBlank() } ?: "Não informado"),
                    fontSize = 12.sp,
                    color = CoresPainel.TextoSuave,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Selo(venda.formaDePagamento.ifBlank { "Não informado" }, EstiloSelo.ROXO)
            }
        }
        if (!ultima) HorizontalDivider(color = CoresPainel.LinhaTabela)
    }
}
