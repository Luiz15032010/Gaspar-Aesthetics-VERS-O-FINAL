package br.com.gasparaesthetics.notificacoes

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import br.com.gasparaesthetics.MainActivity
import br.com.gasparaesthetics.R
import br.com.gasparaesthetics.data.ProductDto

/**
 * Recurso do dispositivo: notificação do Android quando há produtos com estoque baixo.
 *
 * Usa o mesmo limite do painel web (função statusEstoque em funcoes.php):
 * 0 = "Sem estoque", 1 a 5 = "Baixo".
 * Só avisa de novo quando um produto ENTRA na lista de estoque baixo, para não repetir
 * a mesma notificação a cada atualização da tela.
 */
class EstoqueNotificador(private val context: Context) {

    private var idsJaAvisados: Set<Int> = emptySet()

    fun verificar(produtos: List<ProductDto>) {
        val gerenciador = context.getSystemService(NotificationManager::class.java) ?: return
        val baixos = produtos.filter { it.estoque <= LIMITE_ESTOQUE_BAIXO }.sortedBy { it.estoque }
        val ids = baixos.map { it.id }.toSet()

        if (ids.isEmpty()) {
            idsJaAvisados = emptySet()
            gerenciador.cancel(ID_NOTIFICACAO)
            return
        }
        if ((ids - idsJaAvisados).isEmpty()) {
            idsJaAvisados = ids
            return
        }
        if (!permissaoConcedida(context)) return

        criarCanal(gerenciador)

        val linhas = baixos.joinToString("\n") { produto ->
            if (produto.estoque <= 0) "• ${produto.nome}: sem estoque"
            else "• ${produto.nome}: ${produto.estoque} un."
        }
        val abrirEstoque = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ABRIR_TELA, TELA_ESTOQUE)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, abrirEstoque,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notificacao = Notification.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacao_estoque)
            .setColor(0xFF4F1250.toInt()) // roxo da logo
            .setContentTitle("Estoque baixo: ${baixos.size} produto(s)")
            .setContentText(baixos.first().let { "${it.nome}: ${it.estoque} un." })
            .setStyle(Notification.BigTextStyle().bigText(linhas))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            gerenciador.notify(ID_NOTIFICACAO, notificacao)
            idsJaAvisados = ids
        } catch (_: SecurityException) {
            // Permissão revogada entre a verificação e o envio.
        }
    }

    /** Permite avisar novamente (por exemplo, logo depois de o usuário conceder a permissão). */
    fun reiniciar() {
        idsJaAvisados = emptySet()
    }

    private fun criarCanal(gerenciador: NotificationManager) {
        val canal = NotificationChannel(CANAL_ID, "Estoque baixo", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Avisa quando um produto está com estoque baixo ou zerado."
        }
        gerenciador.createNotificationChannel(canal)
    }

    companion object {
        const val LIMITE_ESTOQUE_BAIXO = 5
        const val EXTRA_ABRIR_TELA = "abrir_tela"
        const val TELA_ESTOQUE = "ESTOQUE"
        private const val CANAL_ID = "estoque_baixo"
        private const val ID_NOTIFICACAO = 1001

        /** No Android 13+ (API 33) a notificação exige a permissão POST_NOTIFICATIONS. */
        fun permissaoConcedida(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }
}
