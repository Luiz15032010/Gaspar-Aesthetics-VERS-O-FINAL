package br.com.gasparaesthetics.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import br.com.gasparaesthetics.R

/**
 * Cores copiadas do painel web (assets/css/admin.css), para que o app
 * tenha a mesma identidade visual do sistema PHP.
 */
object CoresPainel {
    val Dourado = Color(0xFFC9A87C)        // .botao, .logo
    val DouradoEscuro = Color(0xFFB8956A)  // .botao:hover, .boas-vindas h2, .tag
    val Marfim = Color(0xFFFDF6F0)         // fundo do body
    val Texto = Color(0xFF2C2C2C)
    val TextoSuave = Color(0xFF6F6862)
    val Borda = Color(0xFFF0E4D9)
    val LinhaTabela = Color(0xFFF8EFE7)
    val CabecalhoTabela = Color(0xFFFFF8F2)
    val FundoTag = Color(0xFFF8E8E0)
    val FundoCampo = Color(0xFFFAFAFA)
    val FundoCategoria = Color(0xFFF8EEE6)

    val PerigoFundo = Color(0xFFFBEAEA)
    val PerigoTexto = Color(0xFFD97373)

    val VerdeFundo = Color(0xFFEAF6EE)
    val VerdeTexto = Color(0xFF3F8F58)
    val AmareloFundo = Color(0xFFFFF3DD)
    val AmareloTexto = Color(0xFFB47716)
    val VermelhoFundo = Color(0xFFFBE8E8)
    val VermelhoTexto = Color(0xFFB94F4F)
    val RoxoFundo = Color(0xFFF0E6FF)
    val RoxoTexto = Color(0xFF7A4FB5)

    val ErroFundo = Color(0xFFFFF0F0)      // .alert-erro do login.php
    val ErroTexto = Color(0xFF842020)

    // Cores da logo Gaspar Aesthetics (roxo e creme do "G")
    val RoxoLogo = Color(0xFF4F1250)
    val RoxoLogoMedio = Color(0xFF6C216C)
    val CremeLogo = Color(0xFFFCF2DC)
    val LilasClaro = Color(0xFFF6EEF7)
    val FundoLogo = Color(0xFFEDEAEC)

    // Cores de destaque dos indicadores e avatares
    val RosaFundo = Color(0xFFFCE4EC)
    val RosaTexto = Color(0xFFC2185B)
    val TurquesaFundo = Color(0xFFE0F2F1)
    val TurquesaTexto = Color(0xFF00796B)
    val AzulFundo = Color(0xFFE3F0FB)
    val AzulTexto = Color(0xFF1E64A8)
}

/** Gradiente roxo da logo, usado na barra superior, no menu e no banner de boas-vindas. */
val GradienteLogo = listOf(CoresPainel.RoxoLogo, CoresPainel.RoxoLogoMedio)

/** Fonte dos títulos do painel (Playfair Display). */
val PlayfairDisplay = FontFamily(Font(R.font.playfair_display_bold, FontWeight.Bold))

/** Fonte do corpo do painel (Poppins). */
val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

private val CoresGaspar = lightColorScheme(
    primary = CoresPainel.Dourado,
    onPrimary = Color.White,
    primaryContainer = CoresPainel.FundoTag,
    onPrimaryContainer = CoresPainel.Texto,
    secondary = CoresPainel.RoxoLogo,
    onSecondary = Color.White,
    background = CoresPainel.Marfim,
    onBackground = CoresPainel.Texto,
    surface = Color.White,
    onSurface = CoresPainel.Texto,
    surfaceVariant = CoresPainel.CabecalhoTabela,
    onSurfaceVariant = CoresPainel.TextoSuave,
    outline = CoresPainel.Borda,
    error = CoresPainel.VermelhoTexto
)

private fun TextStyle.comPoppins() = copy(fontFamily = Poppins)

private val TipografiaGaspar = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = PlayfairDisplay),
        displayMedium = base.displayMedium.copy(fontFamily = PlayfairDisplay),
        displaySmall = base.displaySmall.copy(fontFamily = PlayfairDisplay),
        headlineLarge = base.headlineLarge.copy(fontFamily = PlayfairDisplay),
        headlineMedium = base.headlineMedium.copy(fontFamily = PlayfairDisplay),
        headlineSmall = base.headlineSmall.copy(fontFamily = PlayfairDisplay),
        titleLarge = base.titleLarge.comPoppins(),
        titleMedium = base.titleMedium.comPoppins(),
        titleSmall = base.titleSmall.comPoppins(),
        bodyLarge = base.bodyLarge.comPoppins(),
        bodyMedium = base.bodyMedium.comPoppins(),
        bodySmall = base.bodySmall.comPoppins(),
        labelLarge = base.labelLarge.comPoppins(),
        labelMedium = base.labelMedium.comPoppins(),
        labelSmall = base.labelSmall.comPoppins()
    )
}

@Composable
fun GasparAestheticsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoresGaspar,
        typography = TipografiaGaspar,
        content = content
    )
}
