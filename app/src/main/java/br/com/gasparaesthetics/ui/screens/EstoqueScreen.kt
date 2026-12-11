package br.com.gasparaesthetics.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.data.ProductDto
import br.com.gasparaesthetics.ui.components.BotaoPainel
import br.com.gasparaesthetics.ui.components.CabecalhoTabela
import br.com.gasparaesthetics.ui.components.CampoBusca
import br.com.gasparaesthetics.ui.components.EstadoVazio
import br.com.gasparaesthetics.ui.components.LinhaTabela
import br.com.gasparaesthetics.ui.components.PainelCard
import br.com.gasparaesthetics.ui.components.Selo
import br.com.gasparaesthetics.ui.components.TelaRolavel
import br.com.gasparaesthetics.ui.components.TituloPainel
import br.com.gasparaesthetics.ui.components.coresCampo
import br.com.gasparaesthetics.ui.components.statusEstoque
import br.com.gasparaesthetics.ui.theme.CoresPainel
import br.com.gasparaesthetics.ui.theme.PlayfairDisplay

/** Aba "📦 Estoque": status de cada produto e botões − / + para ajuste rápido. */
@Composable
fun EstoqueScreen(
    produtos: List<ProductDto>,
    estoqueEmEdicao: Map<Int, Int>,
    salvando: Boolean,
    aoAlterar: (ProductDto, Int) -> Unit,
    aoDefinir: (ProductDto, Int) -> Unit
) {
    var busca by remember { mutableStateOf("") }
    var produtoDefinindo by remember { mutableStateOf<ProductDto?>(null) }
    val filtrados = produtos.filter {
        it.nome.contains(busca, ignoreCase = true) || (it.nomeMarca ?: "").contains(busca, ignoreCase = true)
    }

    TelaRolavel {
        TituloPainel("Controle de Estoque", "Ajuste a entrada e saída rápida de produtos.")

        PainelCard {
            CampoBusca(busca, { busca = it }, "Buscar produto ou marca")
            CabecalhoTabela("Produto / Status", "Ajustar")
            if (filtrados.isEmpty()) {
                EstadoVazio("Nenhum produto encontrado.")
            } else {
                Column {
                    filtrados.forEachIndexed { indice, produto ->
                        // Mostra o valor tocado na hora; o servidor confirma em seguida.
                        val quantidade = estoqueEmEdicao[produto.id] ?: produto.estoque
                        val (texto, estilo) = statusEstoque(quantidade)
                        LinhaTabela(ultima = indice == filtrados.lastIndex) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(produto.nome, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                if (!produto.nomeMarca.isNullOrBlank()) {
                                    Text(produto.nomeMarca, fontSize = 12.sp, color = Color(0xFF888888))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("$quantidade un.", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Selo(texto, estilo)
                                }
                            }
                            // .estoque com os botões .qty
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                BotaoQuantidade("−", "Diminuir estoque de ${produto.nome}", habilitado = quantidade > 0) {
                                    aoAlterar(produto, -1)
                                }
                                TextButton(
                                    onClick = { produtoDefinindo = produto },
                                    modifier = Modifier
                                        .widthIn(min = 48.dp)
                                        .semantics { contentDescription = "Estoque de ${produto.nome}: $quantidade. Toque para digitar o valor." }
                                ) {
                                    Text("$quantidade", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = CoresPainel.Texto, textAlign = TextAlign.Center)
                                }
                                BotaoQuantidade("+", "Aumentar estoque de ${produto.nome}") {
                                    aoAlterar(produto, 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    produtoDefinindo?.let { produto ->
        DialogoDefinirEstoque(
            produto = produto,
            salvando = salvando,
            aoCancelar = { produtoDefinindo = null },
            aoSalvar = { valor ->
                aoDefinir(produto, valor)
                produtoDefinindo = null
            }
        )
    }
}

/** .qty: botão redondo de − ou +. */
@Composable
private fun BotaoQuantidade(simbolo: String, descricao: String, habilitado: Boolean = true, aoTocar: () -> Unit) {
    Surface(
        onClick = aoTocar,
        enabled = habilitado,
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFCCCCCC)),
        modifier = Modifier
            .size(40.dp)
            .semantics { contentDescription = descricao }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                simbolo,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (habilitado) CoresPainel.Texto else Color(0xFFCCCCCC)
            )
        }
    }
}

/** Tocar no número abre este diálogo para digitar o estoque exato (útil para entradas grandes). */
@Composable
private fun DialogoDefinirEstoque(
    produto: ProductDto,
    salvando: Boolean,
    aoCancelar: () -> Unit,
    aoSalvar: (Int) -> Unit
) {
    var valor by remember(produto.id) { mutableStateOf(produto.estoque.toString()) }
    val numero = valor.toIntOrNull()
    AlertDialog(
        onDismissRequest = aoCancelar,
        containerColor = Color.White,
        title = { Text("Definir estoque", fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(produto.nome, fontWeight = FontWeight.SemiBold)
                Text("Estoque atual: ${produto.estoque} un.", color = CoresPainel.TextoSuave, fontSize = 13.sp)
                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it.filter(Char::isDigit).take(6) },
                    label = { Text("Nova quantidade") },
                    singleLine = true,
                    colors = coresCampo(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            BotaoPainel("Salvar", onClick = { numero?.let(aoSalvar) }, habilitado = numero != null, carregando = salvando)
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar", color = CoresPainel.TextoSuave) } }
    )
}
