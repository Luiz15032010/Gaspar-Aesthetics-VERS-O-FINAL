package br.com.gasparaesthetics.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.ui.components.BotaoExcluir
import br.com.gasparaesthetics.ui.components.BotaoPainel
import br.com.gasparaesthetics.ui.components.CabecalhoTabela
import br.com.gasparaesthetics.ui.components.CampoTexto
import br.com.gasparaesthetics.ui.components.EstadoVazio
import br.com.gasparaesthetics.ui.components.LinhaBotoes
import br.com.gasparaesthetics.ui.components.LinhaTabela
import br.com.gasparaesthetics.ui.components.PainelCard
import br.com.gasparaesthetics.ui.components.TelaRolavel
import br.com.gasparaesthetics.ui.components.TituloPainel
import br.com.gasparaesthetics.ui.theme.CoresPainel

/** Um registro com id e nome (marca ou categoria). */
data class ItemSimples(val id: Int, val nome: String)

/**
 * Abas "🏷️ Marcas" e "📑 Categorias". No painel as duas têm o mesmo layout
 * (um campo + tabela ID/Nome/Ações), então o app usa uma única tela reaproveitável.
 */
@Composable
fun CadastroSimplesScreen(
    titulo: String,
    subtitulo: String,
    rotuloCampo: String,
    textoBotao: String,
    tipoItem: String,
    itens: List<ItemSimples>,
    salvando: Boolean,
    aoCadastrar: (String, () -> Unit) -> Unit,
    aoExcluir: (ItemSimples) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var tentouEnviar by remember { mutableStateOf(false) }
    val erro = if (nome.isBlank()) "Informe o nome da ${tipoItem.lowercase()}." else null

    fun enviar() {
        tentouEnviar = true
        if (erro == null) aoCadastrar(nome.trim()) { nome = ""; tentouEnviar = false }
    }

    TelaRolavel {
        TituloPainel(titulo, subtitulo)

        PainelCard {
            CampoTexto(
                rotuloCampo, nome, { nome = it },
                erro = if (tentouEnviar) erro else null,
                acaoTeclado = ImeAction.Done,
                aoConfirmarTeclado = { enviar() }
            )
            LinhaBotoes { BotaoPainel(textoBotao, onClick = { enviar() }, carregando = salvando) }
        }

        PainelCard {
            CabecalhoTabela("ID · Nome", "Ações")
            if (itens.isEmpty()) {
                EstadoVazio("Nenhuma ${tipoItem.lowercase()} cadastrada.")
            } else {
                Column {
                    itens.forEachIndexed { indice, item ->
                        LinhaTabela(ultima = indice == itens.lastIndex) {
                            Text("#${item.id}", fontSize = 13.sp, color = CoresPainel.TextoSuave)
                            Text(item.nome, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            BotaoExcluir(onClick = { aoExcluir(item) }, descricaoAcessivel = "Excluir ${tipoItem.lowercase()} ${item.nome}")
                        }
                    }
                }
            }
        }
    }
}
