package br.com.gasparaesthetics.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val localeBrasil = Locale("pt", "BR")

/** Igual a formataDinheiro() do funcoes.php: R$ 1.234,56 */
fun formatarMoeda(valor: Double): String = NumberFormat.getCurrencyInstance(localeBrasil).format(valor)

/** "2026-12-10 17:18:48" -> "10/12/2026 17:18" (mesmo formato da tabela de vendas do painel). */
fun formatarDataHora(valor: String): String = try {
    val entrada = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", localeBrasil)
    SimpleDateFormat("dd/MM/yyyy HH:mm", localeBrasil).format(entrada.parse(valor) ?: Date())
} catch (_: Exception) {
    valor
}

/** Igual a formataData() do funcoes.php: "1998-08-22" -> "22/08/1998"; vazio -> "-". */
fun formatarData(valor: String?): String {
    if (valor.isNullOrBlank() || valor == "0000-00-00") return "-"
    return try {
        val entrada = SimpleDateFormat("yyyy-MM-dd", localeBrasil)
        SimpleDateFormat("dd/MM/yyyy", localeBrasil).format(entrada.parse(valor) ?: return "-")
    } catch (_: Exception) {
        "-"
    }
}

/** Milissegundos (UTC) do seletor de data -> "AAAA-MM-DD", formato aceito pelo MySQL. */
fun dataIsoDeMillis(millis: Long): String {
    val formato = SimpleDateFormat("yyyy-MM-dd", localeBrasil)
    formato.timeZone = TimeZone.getTimeZone("UTC")
    return formato.format(Date(millis))
}

/** Igual a statusEstoque() do funcoes.php. */
fun statusEstoque(estoque: Int): Pair<String, EstiloSelo> = when {
    estoque <= 0 -> "Sem estoque" to EstiloSelo.VERMELHO
    estoque <= 5 -> "Baixo" to EstiloSelo.AMARELO
    else -> "Disponível" to EstiloSelo.VERDE
}
