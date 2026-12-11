package br.com.gasparaesthetics.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import br.com.gasparaesthetics.R
import br.com.gasparaesthetics.ui.components.LogoSelo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.ui.components.BannerErro
import br.com.gasparaesthetics.ui.components.BotaoPainel
import br.com.gasparaesthetics.ui.components.CampoTexto
import br.com.gasparaesthetics.ui.theme.CoresPainel
import br.com.gasparaesthetics.ui.theme.PlayfairDisplay

/** Tela de acesso, com o mesmo layout do login.php do painel. */
@Composable
fun LoginScreen(
    enderecoServidor: String,
    usuarioInicial: String,
    pronto: Boolean,
    entrando: Boolean,
    mensagemErro: String?,
    aoEntrar: (usuario: String, senha: String, lembrar: Boolean) -> Unit,
    aoConfigurarServidor: () -> Unit,
    aoEsqueciSenha: () -> Unit
) {
    var usuario by remember(usuarioInicial) { mutableStateOf(usuarioInicial) }
    var senha by remember { mutableStateOf("") }
    var lembrar by remember { mutableStateOf(true) }
    var tentouEnviar by remember { mutableStateOf(false) }

    val erroUsuario = if (usuario.isBlank()) "Digite seu login." else null
    val erroSenha = if (senha.isEmpty()) "Digite sua senha." else null

    fun enviar() {
        tentouEnviar = true
        if (pronto && erroUsuario == null && erroSenha == null) aoEntrar(usuario, senha, lembrar)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(CoresPainel.Marfim, CoresPainel.LilasClaro, Color(0xFFF8E8E0))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // <header> com .logo e .badge-admin
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.95f))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LogoSelo(tamanho = 34.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                "Gaspar Aesthetics",
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = CoresPainel.RoxoLogo,
                modifier = Modifier.weight(1f)
            )
            Surface(color = CoresPainel.Marfim, shape = RoundedCornerShape(50)) {
                Text(
                    "PAINEL ADMINISTRATIVO",
                    fontSize = 9.sp,
                    letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CoresPainel.TextoSuave,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            IconButton(onClick = aoConfigurarServidor) {
                Icon(Icons.Outlined.Settings, contentDescription = "Configurar servidor", tint = CoresPainel.TextoSuave)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // .auth-container
            val forma = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, forma, ambientColor = Color.Black.copy(alpha = 0.06f), spotColor = Color.Black.copy(alpha = 0.08f))
                    .background(Color.White, forma)
                    .padding(horizontal = 22.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    // Logo completa da loja
                    Image(
                        painter = painterResource(R.drawable.logo_gaspar),
                        contentDescription = "Logo Gaspar Aesthetics",
                        modifier = Modifier
                            .size(132.dp)
                            .clip(RoundedCornerShape(28.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Bem-vindo(a)", fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = CoresPainel.Texto)
                    Text(
                        "Acesse o painel administrativo do sistema",
                        fontSize = 13.sp,
                        color = CoresPainel.TextoSuave,
                        textAlign = TextAlign.Center
                    )
                }

                if (mensagemErro != null) BannerErro(mensagemErro)

                CampoTexto(
                    rotulo = "Usuário ou Login",
                    valor = usuario,
                    aoMudar = { usuario = it },
                    placeholder = "Digite seu login",
                    erro = if (tentouEnviar) erroUsuario else null
                )
                CampoTexto(
                    rotulo = "Senha",
                    valor = senha,
                    aoMudar = { senha = it },
                    placeholder = "••••••••",
                    senha = true,
                    acaoTeclado = ImeAction.Done,
                    aoConfirmarTeclado = { enviar() },
                    erro = if (tentouEnviar) erroSenha else null
                )

                // .form-options
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = lembrar,
                        onCheckedChange = { lembrar = it },
                        colors = CheckboxDefaults.colors(checkedColor = CoresPainel.Dourado)
                    )
                    Text("Lembrar de mim", fontSize = 13.sp, color = Color(0xFF666666), modifier = Modifier.weight(1f))
                    TextButton(onClick = aoEsqueciSenha) {
                        Text("Esqueceu a senha?", fontSize = 13.sp, color = CoresPainel.Dourado)
                    }
                }

                BotaoPainel(
                    texto = if (entrando) "Entrando..." else "Entrar no Painel",
                    onClick = { enviar() },
                    habilitado = pronto && !entrando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
            }

            TextButton(onClick = aoConfigurarServidor) {
                Text(
                    "Servidor: $enderecoServidor",
                    fontSize = 11.sp,
                    color = CoresPainel.TextoSuave,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        // <footer>
        Text(
            "© 2026 Gaspar Aesthetics. Todos os direitos reservados.",
            fontSize = 11.sp,
            color = CoresPainel.TextoSuave,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        )
    }
}
