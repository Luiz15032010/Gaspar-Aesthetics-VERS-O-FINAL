package br.com.gasparaesthetics.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.data.ClientDto
import br.com.gasparaesthetics.ui.components.Avatar
import br.com.gasparaesthetics.ui.components.BotaoExcluir
import br.com.gasparaesthetics.ui.components.BotaoPainel
import br.com.gasparaesthetics.ui.components.CabecalhoTabela
import br.com.gasparaesthetics.ui.components.CampoBusca
import br.com.gasparaesthetics.ui.components.CampoData
import br.com.gasparaesthetics.ui.components.CampoTexto
import br.com.gasparaesthetics.ui.components.EstadoVazio
import br.com.gasparaesthetics.ui.components.LinhaBotoes
import br.com.gasparaesthetics.ui.components.LinhaTabela
import br.com.gasparaesthetics.ui.components.PainelCard
import br.com.gasparaesthetics.ui.components.TelaRolavel
import br.com.gasparaesthetics.ui.components.TituloPainel
import br.com.gasparaesthetics.ui.components.formatarData
import br.com.gasparaesthetics.ui.theme.CoresPainel

/** Dados do formulário de cliente (campos enviados em cadCliente). */
data class NovoCliente(val nome: String, val cpf: String, val email: String, val aniversario: String)

/** Aba "👥 Clientes": formulário de cadastro + tabela de clientes. */
@Composable
fun ClientesScreen(
    clientes: List<ClientDto>,
    salvando: Boolean,
    aoCadastrar: (NovoCliente, () -> Unit) -> Unit,
    aoExcluir: (ClientDto) -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var aniversario by remember { mutableStateOf("") }
    var tentouEnviar by remember { mutableStateOf(false) }
    var busca by remember { mutableStateOf("") }

    val erroNome = if (nome.isBlank()) "Informe o nome completo." else null
    val erroCpf = if (cpf.count(Char::isDigit) != 11) "Informe um CPF com 11 números." else null
    val erroEmail = if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) "Informe um e-mail válido." else null

    val filtrados = clientes.filter {
        it.nome.contains(busca, ignoreCase = true) || it.cpf.contains(busca) || it.email.contains(busca, ignoreCase = true)
    }

    TelaRolavel {
        TituloPainel("Gestão de Clientes", "Cadastre e gerencie os clientes da loja.")

        PainelCard {
            CampoTexto("Nome Completo *", nome, { nome = it }, erro = if (tentouEnviar) erroNome else null)
            CampoTexto(
                "CPF *", cpf, { cpf = formatarCpf(it) },
                placeholder = "000.000.000-00", teclado = KeyboardType.Number,
                erro = if (tentouEnviar) erroCpf else null
            )
            CampoTexto(
                "E-mail *", email, { email = it.trim() },
                teclado = KeyboardType.Email, erro = if (tentouEnviar) erroEmail else null
            )
            CampoData("Aniversário", aniversario, { aniversario = it })
            LinhaBotoes {
                BotaoPainel(
                    texto = "Cadastrar Cliente",
                    carregando = salvando,
                    onClick = {
                        tentouEnviar = true
                        if (erroNome == null && erroCpf == null && erroEmail == null) {
                            aoCadastrar(NovoCliente(nome.trim(), cpf, email.trim(), aniversario)) {
                                nome = ""; cpf = ""; email = ""; aniversario = ""
                                tentouEnviar = false
                            }
                        }
                    }
                )
            }
        }

        PainelCard {
            CampoBusca(busca, { busca = it }, "Buscar por nome, CPF ou e-mail")
            CabecalhoTabela("Cliente", "Ações")
            if (filtrados.isEmpty()) {
                EstadoVazio(if (busca.isBlank()) "Nenhum cliente cadastrado." else "Nenhum cliente encontrado para \"$busca\".")
            } else {
                Column {
                    filtrados.forEachIndexed { indice, cliente ->
                        LinhaTabela(ultima = indice == filtrados.lastIndex) {
                            Avatar(cliente.nome)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(cliente.nome, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(cliente.cpf, fontSize = 12.sp, color = CoresPainel.TextoSuave)
                                Text(cliente.email, fontSize = 12.sp, color = CoresPainel.TextoSuave, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Aniversário: ${formatarData(cliente.aniversario)}", fontSize = 12.sp, color = CoresPainel.TextoSuave)
                            }
                            BotaoExcluir(onClick = { aoExcluir(cliente) }, descricaoAcessivel = "Excluir cliente ${cliente.nome}")
                        }
                    }
                }
            }
        }
    }
}

/** Máscara do CPF enquanto digita: 00000000000 -> 000.000.000-00 */
private fun formatarCpf(entrada: String): String {
    val d = entrada.filter(Char::isDigit).take(11)
    return buildString {
        d.forEachIndexed { i, c ->
            if (i == 3 || i == 6) append('.')
            if (i == 9) append('-')
            append(c)
        }
    }
}
