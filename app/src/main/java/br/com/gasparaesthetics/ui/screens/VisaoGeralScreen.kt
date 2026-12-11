package br.com.gasparaesthetics.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.data.BootstrapResponse
import br.com.gasparaesthetics.notificacoes.EstoqueNotificador
import br.com.gasparaesthetics.ui.components.BotaoClaro
import br.com.gasparaesthetics.ui.components.EstadoVazio
import br.com.gasparaesthetics.ui.components.LinhaTabela
import br.com.gasparaesthetics.ui.components.LogoSelo
import br.com.gasparaesthetics.ui.components.PainelCard
import br.com.gasparaesthetics.ui.components.Selo
import br.com.gasparaesthetics.ui.components.TelaRolavel
import br.com.gasparaesthetics.ui.components.TextoAjuda
import br.com.gasparaesthetics.ui.components.TituloCard
import br.com.gasparaesthetics.ui.components.TituloPainel
import br.com.gasparaesthetics.ui.components.statusEstoque
import br.com.gasparaesthetics.ui.theme.CoresPainel
import br.com.gasparaesthetics.ui.theme.GradienteLogo
import br.com.gasparaesthetics.ui.theme.PlayfairDisplay

/** Aba "📊 Visão Geral" do painel: indicadores, últimas vendas e alertas de estoque. */
@Composable
fun VisaoGeralScreen(
    dados: BootstrapResponse,
    nomeUsuario: String?,
    notificacoesAtivas: Boolean,
    aoAtivarNotificacoes: () -> Unit,
    aoAbrirEstoque: () -> Unit
) {
    val estoqueBaixo = dados.produtos
        .filter { it.estoque <= EstoqueNotificador.LIMITE_ESTOQUE_BAIXO }
        .sortedBy { it.estoque }

    TelaRolavel {
        // .boas-vindas, em um banner com o roxo da logo
        val formaBanner = RoundedCornerShape(24.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, formaBanner, ambientColor = CoresPainel.RoxoLogo.copy(alpha = 0.25f), spotColor = CoresPainel.RoxoLogo.copy(alpha = 0.35f))
                .background(Brush.linearGradient(GradienteLogo), formaBanner)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LogoSelo(tamanho = 56.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Bem-vindo ao Gerenciamento",
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = CoresPainel.CremeLogo,
                    lineHeight = 25.sp
                )
                Text(
                    "GESTÃO COMPLETA DO SISTEMA",
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CoresPainel.Dourado
                )
                if (nomeUsuario != null) {
                    Text("Olá, $nomeUsuario", fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }

        TituloPainel("Visão Geral", "Resumo rápido do seu negócio.")

        // .stats (2 x 2 no celular)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CartaoIndicador("👥", dados.dashboard.totalClientes.toString(), "Clientes Cadastrados", CoresPainel.RoxoFundo, CoresPainel.RoxoTexto, Modifier.weight(1f))
            CartaoIndicador("🧴", dados.dashboard.totalProdutos.toString(), "Produtos no Catálogo", CoresPainel.RosaFundo, CoresPainel.RosaTexto, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CartaoIndicador("📦", dados.dashboard.totalEstoque.toString(), "Itens em Estoque", CoresPainel.TurquesaFundo, CoresPainel.TurquesaTexto, Modifier.weight(1f))
            CartaoIndicador("💰", dados.dashboard.totalVendas.toString(), "Vendas Realizadas", CoresPainel.AmareloFundo, CoresPainel.AmareloTexto, Modifier.weight(1f))
        }

        PainelCard {
            TituloCard("Últimas 5 Vendas")
            if (dados.ultimasVendas.isEmpty()) {
                EstadoVazio("Nenhuma venda registrada.")
            } else {
                Column {
                    dados.ultimasVendas.forEachIndexed { indice, venda ->
                        LinhaVenda(venda = venda, mostrarId = false, ultima = indice == dados.ultimasVendas.lastIndex)
                    }
                }
            }
        }

        // Card exclusivo do app: liga a lista ao aviso por notificação.
        PainelCard {
            TituloCard("Alertas de Estoque")
            TextoAjuda("Produtos com ${EstoqueNotificador.LIMITE_ESTOQUE_BAIXO} unidades ou menos. O app avisa por notificação quando um produto entra nesta lista.")
            if (estoqueBaixo.isEmpty()) {
                EstadoVazio("Nenhum produto com estoque baixo.")
            } else {
                Column {
                    estoqueBaixo.forEachIndexed { indice, produto ->
                        val (texto, estilo) = statusEstoque(produto.estoque)
                        LinhaTabela(ultima = indice == estoqueBaixo.lastIndex) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(produto.nome, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("${produto.estoque} un.", fontSize = 12.sp, color = CoresPainel.TextoSuave)
                            }
                            Selo(texto, estilo)
                        }
                    }
                }
                TextButton(onClick = aoAbrirEstoque) {
                    Text("Ajustar no Controle de Estoque →", color = CoresPainel.DouradoEscuro, fontSize = 13.sp)
                }
            }
            if (!notificacoesAtivas) {
                BotaoClaro("🔔 Ativar notificações de estoque", onClick = aoAtivarNotificacoes)
            } else {
                Text("🔔 Notificações de estoque ativadas", fontSize = 12.sp, color = CoresPainel.VerdeTexto)
            }
        }
    }
}

/** .stat: ícone em quadrado colorido + número + legenda, com uma faixa da mesma cor embaixo. */
@Composable
private fun CartaoIndicador(
    icone: String,
    valor: String,
    rotulo: String,
    corFundo: Color,
    corDestaque: Color,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .shadow(5.dp, forma, ambientColor = Color.Black.copy(alpha = 0.05f), spotColor = Color.Black.copy(alpha = 0.06f))
            .clip(forma)
            .background(Color.White)
            .drawBehind {
                // faixa colorida na base do card
                drawRect(color = corDestaque, topLeft = Offset(0f, size.height - 4.dp.toPx()), size = Size(size.width, 4.dp.toPx()))
            }
            .padding(14.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$rotulo: $valor" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(corFundo, RoundedCornerShape(14.dp))
                .clearAndSetSemantics { },
            contentAlignment = Alignment.Center
        ) {
            Text(icone, fontSize = 22.sp)
        }
        Column {
            Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = corDestaque, lineHeight = 26.sp)
            Text(rotulo, fontSize = 11.sp, color = CoresPainel.TextoSuave, fontWeight = FontWeight.Medium, lineHeight = 14.sp)
        }
    }
}
