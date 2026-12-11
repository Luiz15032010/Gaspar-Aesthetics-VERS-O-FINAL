package br.com.gasparaesthetics.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.data.GasparRepository
import br.com.gasparaesthetics.data.SettingsStore
import br.com.gasparaesthetics.ui.theme.CoresPainel
import br.com.gasparaesthetics.ui.theme.PlayfairDisplay

/** Configuração do endereço da API (salvo no aparelho com Preferences DataStore). */
@Composable
fun DialogoServidor(enderecoAtual: String, aoCancelar: () -> Unit, aoSalvar: (String) -> Unit) {
    var url by remember(enderecoAtual) { mutableStateOf(enderecoAtual) }
    val valido = url.trim().startsWith("http://") || url.trim().startsWith("https://")
    AlertDialog(
        onDismissRequest = aoCancelar,
        containerColor = Color.White,
        title = { Text("Conexão com o servidor", fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Endereço da pasta ${GasparRepository.PASTA_PAINEL} no USBWebserver.",
                    fontSize = 12.sp,
                    color = CoresPainel.TextoSuave
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("URL da API") },
                    isError = !valido,
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = coresCampo()
                )
                if (!valido) {
                    Text("O endereço deve começar com http:// ou https://", color = CoresPainel.VermelhoTexto, fontSize = 11.sp)
                }
                Text("Emulador: ${SettingsStore.DEFAULT_API_URL}", fontSize = 11.sp, color = CoresPainel.TextoSuave)
                Text(
                    "Celular físico: troque 10.0.2.2 pelo IP do computador (mesma rede Wi-Fi).",
                    fontSize = 11.sp,
                    color = CoresPainel.TextoSuave
                )
            }
        },
        confirmButton = { BotaoPainel("Salvar endereço", onClick = { aoSalvar(url.trim()) }, habilitado = valido) },
        dismissButton = {
            TextButton(onClick = { url = SettingsStore.DEFAULT_API_URL }) {
                Text("Usar padrão", color = CoresPainel.TextoSuave)
            }
        }
    )
}
