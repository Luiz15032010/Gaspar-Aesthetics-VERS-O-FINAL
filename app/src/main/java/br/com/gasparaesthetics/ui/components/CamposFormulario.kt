package br.com.gasparaesthetics.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.ui.theme.CoresPainel

/** Uma opção de lista (equivale a <option value="chave">rotulo</option>). */
data class OpcaoSelecao(val chave: String, val rotulo: String, val habilitada: Boolean = true)

/** Cores do input/select do admin.css: fundo #fafafa, borda #f0e4d9 e dourado ao focar. */
@Composable
fun coresCampo(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = CoresPainel.FundoCampo,
    disabledContainerColor = CoresPainel.FundoCampo,
    errorContainerColor = Color.White,
    focusedBorderColor = CoresPainel.Dourado,
    unfocusedBorderColor = CoresPainel.Borda,
    disabledBorderColor = CoresPainel.Borda,
    errorBorderColor = CoresPainel.VermelhoTexto,
    cursorColor = CoresPainel.Dourado,
    focusedTextColor = CoresPainel.Texto,
    unfocusedTextColor = CoresPainel.Texto,
    disabledTextColor = CoresPainel.Texto
)

/** .campo label */
@Composable
private fun RotuloCampo(texto: String) {
    Text(
        texto,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = CoresPainel.TextoSuave,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun MensagemErro(erro: String?) {
    if (erro != null) {
        Text(erro, color = CoresPainel.VermelhoTexto, fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp))
    }
}

/** .campo com <input>: rótulo em cima, campo embaixo e mensagem de erro opcional. */
@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    erro: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    senha: Boolean = false,
    linhaUnica: Boolean = true,
    acaoTeclado: ImeAction = ImeAction.Next,
    aoConfirmarTeclado: (() -> Unit)? = null
) {
    var mostrarSenha by remember { mutableStateOf(false) }
    val textoAuxiliar: (@Composable () -> Unit)? =
        if (placeholder.isNotEmpty()) { { Text(placeholder, color = Color(0xFFB5ADA6)) } } else null
    val iconeSenha: (@Composable () -> Unit)? = if (senha) {
        {
            IconButton(onClick = { mostrarSenha = !mostrarSenha }) {
                Icon(
                    if (mostrarSenha) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    contentDescription = if (mostrarSenha) "Ocultar senha" else "Mostrar senha",
                    tint = CoresPainel.TextoSuave
                )
            }
        }
    } else null
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        RotuloCampo(rotulo)
        OutlinedTextField(
            value = valor,
            onValueChange = aoMudar,
            modifier = Modifier.fillMaxWidth(),
            placeholder = textoAuxiliar,
            isError = erro != null,
            singleLine = linhaUnica,
            minLines = if (linhaUnica) 1 else 2,
            shape = RoundedCornerShape(12.dp),
            colors = coresCampo(),
            visualTransformation = if (senha && !mostrarSenha) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = iconeSenha,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (senha) KeyboardType.Password else teclado,
                imeAction = acaoTeclado
            ),
            keyboardActions = KeyboardActions(onDone = { aoConfirmarTeclado?.invoke() })
        )
        MensagemErro(erro)
    }
}

/** .campo com <select>: abre uma lista para escolher a opção. */
@Composable
fun CampoSelecao(
    rotulo: String,
    chaveSelecionada: String,
    opcoes: List<OpcaoSelecao>,
    aoSelecionar: (String) -> Unit,
    modifier: Modifier = Modifier,
    textoVazio: String = "Selecione...",
    erro: String? = null
) {
    var aberto by remember { mutableStateOf(false) }
    val selecionada = opcoes.firstOrNull { it.chave == chaveSelecionada }?.rotulo ?: textoVazio
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        RotuloCampo(rotulo)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selecionada,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                singleLine = true,
                isError = erro != null,
                shape = RoundedCornerShape(12.dp),
                colors = coresCampo(),
                trailingIcon = { Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = CoresPainel.DouradoEscuro) }
            )
            // Camada transparente que abre a lista ao tocar em qualquer parte do campo.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(role = Role.DropdownList, onClickLabel = "Escolher $rotulo") { aberto = true }
            )
            DropdownMenu(
                expanded = aberto,
                onDismissRequest = { aberto = false },
                modifier = Modifier.fillMaxWidth(0.88f),
                containerColor = Color.White
            ) {
                opcoes.forEach { opcao ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                opcao.rotulo,
                                fontSize = 14.sp,
                                color = if (opcao.habilitada) CoresPainel.Texto else Color(0xFFB5ADA6)
                            )
                        },
                        enabled = opcao.habilitada,
                        onClick = {
                            aoSelecionar(opcao.chave)
                            aberto = false
                        }
                    )
                }
            }
        }
        MensagemErro(erro)
    }
}

/** <input type="date">: abre o calendário do Material 3 e devolve "AAAA-MM-DD". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoData(
    rotulo: String,
    valorIso: String,
    aoMudar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var abrirCalendario by remember { mutableStateOf(false) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        RotuloCampo(rotulo)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = if (valorIso.isBlank()) "" else formatarData(valorIso),
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                singleLine = true,
                placeholder = { Text("dd/mm/aaaa", color = Color(0xFFB5ADA6)) },
                shape = RoundedCornerShape(12.dp),
                colors = coresCampo(),
                trailingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = CoresPainel.DouradoEscuro) }
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(role = Role.Button, onClickLabel = "Escolher data") { abrirCalendario = true }
            )
        }
    }

    if (abrirCalendario) {
        val estado = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { abrirCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { aoMudar(dataIsoDeMillis(it)) }
                    abrirCalendario = false
                }) { Text("OK", color = CoresPainel.DouradoEscuro) }
            },
            dismissButton = {
                TextButton(onClick = {
                    aoMudar("")
                    abrirCalendario = false
                }) { Text("Limpar", color = CoresPainel.TextoSuave) }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}

/** Campo de busca usado nas listas de clientes, produtos e estoque. */
@Composable
fun CampoBusca(valor: String, aoMudar: (String) -> Unit, placeholder: String) {
    val botaoLimpar: (@Composable () -> Unit)? = if (valor.isNotEmpty()) {
        {
            IconButton(onClick = { aoMudar("") }) {
                Icon(Icons.Outlined.Close, contentDescription = "Limpar busca", tint = CoresPainel.TextoSuave)
            }
        }
    } else null
    OutlinedTextField(
        value = valor,
        onValueChange = aoMudar,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(placeholder, color = Color(0xFFB5ADA6), fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = CoresPainel.TextoSuave) },
        trailingIcon = botaoLimpar,
        shape = RoundedCornerShape(12.dp),
        colors = coresCampo(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
    )
}
