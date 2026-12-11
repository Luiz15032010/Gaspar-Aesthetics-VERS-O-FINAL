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
import br.com.gasparaesthetics.data.SellerDto
import br.com.gasparaesthetics.ui.components.Avatar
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

/** Dados do formulário de vendedor (campos enviados em cadVendedor). */
data class NovoVendedor(val nome: String, val usuario: String, val senha: String)

/** Aba "💼 Vendedores": equipe de vendas com acesso ao sistema. */
@Composable
fun VendedoresScreen(
    vendedores: List<SellerDto>,
    salvando: Boolean,
    aoCadastrar: (NovoVendedor, () -> Unit) -> Unit,
    aoExcluir: (SellerDto) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var tentouEnviar by remember { mutableStateOf(false) }

    val erroNome = if (nome.isBlank()) "Informe o nome completo." else null
    val erroUsuario = when {
        usuario.isBlank() -> "Informe o usuário de login."
        vendedores.any { it.usuario.equals(usuario.trim(), ignoreCase = true) } -> "Este usuário já existe."
        else -> null
    }
    val erroSenha = if (senha.length < 6) "A senha deve ter pelo menos 6 caracteres." else null

    TelaRolavel {
        TituloPainel("Equipe de Vendas", "Cadastre os funcionários com acesso ao sistema.")

        PainelCard {
            CampoTexto("Nome Completo *", nome, { nome = it }, erro = if (tentouEnviar) erroNome else null)
            CampoTexto(
                "Usuário (Login) *", usuario, { usuario = it.filterNot(Char::isWhitespace) },
                erro = if (tentouEnviar) erroUsuario else null
            )
            CampoTexto(
                "Senha *", senha, { senha = it }, senha = true, acaoTeclado = ImeAction.Done,
                erro = if (tentouEnviar) erroSenha else null
            )
            LinhaBotoes {
                BotaoPainel(
                    texto = "Cadastrar Vendedor",
                    carregando = salvando,
                    onClick = {
                        tentouEnviar = true
                        if (erroNome == null && erroUsuario == null && erroSenha == null) {
                            aoCadastrar(NovoVendedor(nome.trim(), usuario.trim(), senha)) {
                                nome = ""; usuario = ""; senha = ""
                                tentouEnviar = false
                            }
                        }
                    }
                )
            }
        }

        PainelCard {
            CabecalhoTabela("Nome · Usuário", "Ações")
            if (vendedores.isEmpty()) {
                EstadoVazio("Nenhum vendedor cadastrado.")
            } else {
                Column {
                    vendedores.forEachIndexed { indice, vendedor ->
                        LinhaTabela(ultima = indice == vendedores.lastIndex) {
                            Avatar(vendedor.nome)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vendedor.nome, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("@${vendedor.usuario}", fontSize = 12.sp, color = CoresPainel.TextoSuave)
                            }
                            BotaoExcluir(onClick = { aoExcluir(vendedor) }, descricaoAcessivel = "Excluir vendedor ${vendedor.nome}")
                        }
                    }
                }
            }
        }
    }
}
