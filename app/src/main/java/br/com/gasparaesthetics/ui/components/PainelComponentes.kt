package br.com.gasparaesthetics.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import br.com.gasparaesthetics.R
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.ui.theme.CoresPainel
import br.com.gasparaesthetics.ui.theme.PlayfairDisplay

/** Cores dos selos (.badge .verde/.amarelo/.vermelho/.roxo do admin.css). */
enum class EstiloSelo(val fundo: Color, val texto: Color) {
    VERDE(CoresPainel.VerdeFundo, CoresPainel.VerdeTexto),
    AMARELO(CoresPainel.AmareloFundo, CoresPainel.AmareloTexto),
    VERMELHO(CoresPainel.VermelhoFundo, CoresPainel.VermelhoTexto),
    ROXO(CoresPainel.RoxoFundo, CoresPainel.RoxoTexto),
    DOURADO(CoresPainel.FundoCategoria, CoresPainel.DouradoEscuro)
}

/** Equivalente ao .card do painel: fundo branco, cantos de 22 px e sombra suave. */
@Composable
fun PainelCard(
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = forma,
                ambientColor = Color.Black.copy(alpha = 0.06f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .background(Color.White, forma)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = conteudo
    )
}

/** h1 + .subtitulo de cada seção do painel, com um traço colorido (roxo da logo -> dourado). */
@Composable
fun TituloPainel(titulo: String, subtitulo: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(titulo, fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = CoresPainel.Texto, lineHeight = 34.sp)
        Box(
            modifier = Modifier
                .padding(vertical = 4.dp)
                .size(width = 56.dp, height = 4.dp)
                .background(Brush.horizontalGradient(listOf(CoresPainel.RoxoLogo, CoresPainel.Dourado)), RoundedCornerShape(50))
        )
        Text(subtitulo, fontSize = 14.sp, color = CoresPainel.TextoSuave)
    }
}

/** "G" da logo dentro de um quadrado arredondado (barra superior, menu, login e banner). */
@Composable
fun LogoSelo(tamanho: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.logo_gaspar_g),
        contentDescription = "Logo Gaspar Aesthetics",
        modifier = modifier
            .size(tamanho)
            .clip(RoundedCornerShape(tamanho * 0.28f))
    )
}

/** Paleta dos avatares: cada pessoa recebe sempre a mesma cor (calculada pelo nome). */
private val coresAvatar: List<Pair<Color, Color>> = listOf(
    CoresPainel.RoxoFundo to CoresPainel.RoxoTexto,
    CoresPainel.RosaFundo to CoresPainel.RosaTexto,
    CoresPainel.TurquesaFundo to CoresPainel.TurquesaTexto,
    CoresPainel.AmareloFundo to CoresPainel.AmareloTexto,
    CoresPainel.AzulFundo to CoresPainel.AzulTexto
)

/** Círculo colorido com as iniciais do nome (lista de clientes e de vendedores). */
@Composable
fun Avatar(nome: String) {
    val (fundo, texto) = coresAvatar[(nome.hashCode() and 0x7fffffff) % coresAvatar.size]
    val iniciais = nome.trim().split(" ").filter { it.isNotBlank() }.let { partes ->
        ((partes.firstOrNull()?.take(1) ?: "") + (if (partes.size > 1) partes.last().take(1) else "")).uppercase()
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(fundo, CircleShape)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        Text(iniciais, color = texto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

/** .titulo-card */
@Composable
fun TituloCard(texto: String) {
    Text(texto, fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = CoresPainel.Texto)
}

/** .texto-ajuda */
@Composable
fun TextoAjuda(texto: String) {
    Text(texto, fontSize = 12.sp, color = CoresPainel.TextoSuave, lineHeight = 17.sp)
}

/** .botao: botão dourado arredondado. */
@Composable
fun BotaoPainel(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    carregando: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = habilitado && !carregando,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = CoresPainel.Dourado,
            contentColor = Color.White,
            disabledContainerColor = CoresPainel.Dourado.copy(alpha = 0.55f),
            disabledContentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp)
    ) {
        if (carregando) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Salvando...", fontSize = 14.sp)
        } else {
            Text(texto, fontSize = 14.sp)
        }
    }
}

/** .botao-claro */
@Composable
fun BotaoClaro(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color.White,
        border = BorderStroke(1.dp, CoresPainel.Borda)
    ) {
        Text(texto, color = CoresPainel.TextoSuave, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
    }
}

/** .botao.botao-perigo.botao-pequeno ("Excluir"). */
@Composable
fun BotaoExcluir(onClick: () -> Unit, descricaoAcessivel: String, habilitado: Boolean = true) {
    Surface(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(50),
        color = CoresPainel.PerigoFundo
    ) {
        Text(
            "Excluir",
            color = CoresPainel.PerigoTexto,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .clearAndSetSemantics { contentDescription = descricaoAcessivel }
        )
    }
}

/** .badge */
@Composable
fun Selo(texto: String, estilo: EstiloSelo) {
    Surface(color = estilo.fundo, shape = RoundedCornerShape(50)) {
        Text(
            texto,
            color = estilo.texto,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/** .tabela .cabecalho: faixa com os nomes das colunas. */
@Composable
fun CabecalhoTabela(vararg colunas: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CoresPainel.LilasClaro, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        colunas.forEach {
            Text(it.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CoresPainel.RoxoLogoMedio, letterSpacing = 0.5.sp)
        }
    }
}

/** Uma linha da tabela, com a borda inferior do painel. */
@Composable
fun LinhaTabela(ultima: Boolean, conteudo: @Composable RowScope.() -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            content = conteudo
        )
        if (!ultima) HorizontalDivider(color = CoresPainel.LinhaTabela)
    }
}

/** Mensagem de tabela vazia ("Nenhuma venda registrada."). */
@Composable
fun EstadoVazio(texto: String) {
    Text(
        texto,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        textAlign = TextAlign.Center,
        color = CoresPainel.TextoSuave,
        fontSize = 13.sp
    )
}

/** Faixa de erro (.alert-erro do login.php), com botão para tentar de novo. */
@Composable
fun BannerErro(mensagem: String, aoTentarNovamente: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CoresPainel.ErroFundo, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = CoresPainel.ErroTexto, modifier = Modifier.size(18.dp))
        Text(mensagem, color = CoresPainel.ErroTexto, fontSize = 13.sp, modifier = Modifier.weight(1f))
        if (aoTentarNovamente != null) {
            TextButton(onClick = aoTentarNovamente) { Text("Tentar de novo", color = CoresPainel.ErroTexto, fontSize = 12.sp) }
        }
    }
}

/** Tela de carregamento inicial. */
@Composable
fun CarregandoTela(texto: String = "Carregando dados do painel...") {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = CoresPainel.Dourado)
            Text(texto, color = CoresPainel.TextoSuave, fontSize = 13.sp)
        }
    }
}

/** Confirmação antes de excluir (o painel web usa confirm() do navegador). */
@Composable
fun DialogoConfirmacao(
    titulo: String,
    mensagem: String,
    textoConfirmar: String,
    aoConfirmar: () -> Unit,
    aoCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        containerColor = Color.White,
        title = { Text(titulo, fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold) },
        text = { Text(mensagem, color = CoresPainel.TextoSuave) },
        confirmButton = {
            Button(
                onClick = aoConfirmar,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CoresPainel.PerigoFundo, contentColor = CoresPainel.PerigoTexto)
            ) { Text(textoConfirmar) }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar", color = CoresPainel.TextoSuave) } }
    )
}

/** Área rolável padrão de cada tela (equivale ao .painel dentro de .conteudo). */
@Composable
fun TelaRolavel(conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        content = conteudo
    )
}

/** Linha de botões alinhada à direita (.linha-botoes). */
@Composable
fun LinhaBotoes(conteudo: @Composable RowScope.() -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, content = conteudo)
}
