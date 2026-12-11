package br.com.gasparaesthetics

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import br.com.gasparaesthetics.notificacoes.EstoqueNotificador
import br.com.gasparaesthetics.ui.GasparApp
import br.com.gasparaesthetics.ui.GasparViewModel
import br.com.gasparaesthetics.ui.Tela
import br.com.gasparaesthetics.ui.theme.GasparAestheticsTheme

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: GasparViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this).get(GasparViewModel::class.java)
        tratarIntent(intent)
        setContent {
            GasparAestheticsTheme {
                GasparApp(viewModel)
            }
        }
    }

    // Toque na notificação com o app já aberto (launchMode="singleTop").
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        tratarIntent(intent)
    }

    private fun tratarIntent(intent: Intent?) {
        if (intent?.getStringExtra(EstoqueNotificador.EXTRA_ABRIR_TELA) == EstoqueNotificador.TELA_ESTOQUE) {
            viewModel.abrirTelaQuandoPossivel(Tela.ESTOQUE)
        }
    }
}
