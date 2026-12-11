package br.com.gasparaesthetics.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.gasparaesthetics.notificacoes.EstoqueNotificador
import br.com.gasparaesthetics.ui.components.BannerErro
import br.com.gasparaesthetics.ui.components.BotaoPainel
import br.com.gasparaesthetics.ui.components.CarregandoTela
import br.com.gasparaesthetics.ui.components.DialogoConfirmacao
import br.com.gasparaesthetics.ui.components.DialogoServidor
import br.com.gasparaesthetics.ui.components.LogoSelo
import br.com.gasparaesthetics.ui.screens.CadastroSimplesScreen
import br.com.gasparaesthetics.ui.screens.ClientesScreen
import br.com.gasparaesthetics.ui.screens.EstoqueScreen
import br.com.gasparaesthetics.ui.screens.ItemSimples
import br.com.gasparaesthetics.ui.screens.LoginScreen
import br.com.gasparaesthetics.ui.screens.ProdutosScreen
import br.com.gasparaesthetics.ui.screens.VendasScreen
import br.com.gasparaesthetics.ui.screens.VendedoresScreen
import br.com.gasparaesthetics.ui.screens.VisaoGeralScreen
import br.com.gasparaesthetics.ui.theme.CoresPainel
import br.com.gasparaesthetics.ui.theme.GradienteLogo
import br.com.gasparaesthetics.ui.theme.PlayfairDisplay
import kotlinx.coroutines.launch

/** Exclusão aguardando confirmação do usuário. */
private data class ExclusaoPendente(val acao: String, val id: Int, val tipo: String, val nome: String)

/**
 * Raiz do aplicativo: decide entre a tela de login e a área logada,
 * mostra as mensagens (snackbar) e o diálogo do servidor.
 */
@Composable
fun GasparApp(viewModel: GasparViewModel) {
    val snackbar = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    var mostrarServidor by remember { mutableStateOf(false) }
    var ultimaMensagemSucesso by remember { mutableStateOf(true) }

    // Mensagens de sucesso/erro vindas do ViewModel. Sucesso também vibra (feedback tátil).
    LaunchedEffect(Unit) {
        viewModel.eventos.collect { evento ->
            if (evento.sucesso) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            ultimaMensagemSucesso = evento.sucesso
            snackbar.currentSnackbarData?.dismiss()
            launch { snackbar.showSnackbar(evento.mensagem) }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (!viewModel.logado) {
            val escopo = rememberCoroutineScope()
            LoginScreen(
                enderecoServidor = viewModel.enderecoServidor,
                usuarioInicial = viewModel.ultimoUsuario,
                pronto = viewModel.configuracaoCarregada,
                entrando = viewModel.entrando,
                mensagemErro = viewModel.erroLogin,
                aoEntrar = { usuario, senha, lembrar -> viewModel.entrar(usuario, senha, lembrar) },
                aoConfigurarServidor = { mostrarServidor = true },
                aoEsqueciSenha = {
                    escopo.launch {
                        ultimaMensagemSucesso = true
                        snackbar.currentSnackbarData?.dismiss()
                        snackbar.showSnackbar("Entre em contato com o administrador do sistema para redefinir sua senha.")
                    }
                }
            )
        } else {
            AreaLogada(viewModel = viewModel, aoConfigurarServidor = { mostrarServidor = true })
        }

        // Equivale ao .toast do painel: pílula escura na parte de baixo.
        SnackbarHost(
            hostState = snackbar,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(12.dp)
        ) { dados ->
            Snackbar(
                snackbarData = dados,
                shape = RoundedCornerShape(50),
                containerColor = if (ultimaMensagemSucesso) CoresPainel.RoxoLogo else CoresPainel.VermelhoTexto,
                contentColor = Color.White
            )
        }
    }

    if (mostrarServidor) {
        DialogoServidor(
            enderecoAtual = viewModel.enderecoServidor,
            aoCancelar = { mostrarServidor = false },
            aoSalvar = {
                viewModel.salvarServidor(it)
                mostrarServidor = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AreaLogada(viewModel: GasparViewModel, aoConfigurarServidor: () -> Unit) {
    val context = LocalContext.current
    val estadoMenu = rememberDrawerState(DrawerValue.Closed)

    // A barra superior é roxa: deixa os ícones da barra de status do Android brancos.
    val view = LocalView.current
    DisposableEffect(Unit) {
        val janela = (view.context as? Activity)?.window
        val controle = janela?.let { WindowCompat.getInsetsController(it, view) }
        controle?.isAppearanceLightStatusBars = false
        // Antes do Android 15 a barra de status não fica atrás do app: pinta de roxo.
        val corAnterior = janela?.statusBarColor
        if (Build.VERSION.SDK_INT < 35) janela?.statusBarColor = CoresPainel.RoxoLogo.toArgb()
        onDispose {
            controle?.isAppearanceLightStatusBars = true
            if (Build.VERSION.SDK_INT < 35 && corAnterior != null) janela?.statusBarColor = corAnterior
        }
    }
    val escopo = rememberCoroutineScope()
    var exclusao by remember { mutableStateOf<ExclusaoPendente?>(null) }

    // ---------- Permissão de notificação (Android 13+) ----------
    var notificacoesAtivas by remember { mutableStateOf(EstoqueNotificador.permissaoConcedida(context)) }
    val pedirPermissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        notificacoesAtivas = concedida
        if (concedida) viewModel.notificacoesAtivadas()
    }
    fun ativarNotificacoes() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !viewModel.permissaoNotificacaoSolicitada) {
            viewModel.permissaoNotificacaoSolicitada = true
            pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            // Já foi pedida (ou negada): abre as configurações de notificação do app.
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }
    // Pede a permissão uma vez, logo após o login.
    LaunchedEffect(Unit) {
        if (!notificacoesAtivas && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !viewModel.permissaoNotificacaoSolicitada) {
            viewModel.permissaoNotificacaoSolicitada = true
            pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ---------- Botão Voltar do Android ----------
    BackHandler(enabled = estadoMenu.isClosed && viewModel.telaAtual != Tela.VISAO_GERAL) {
        viewModel.abrirTela(Tela.VISAO_GERAL)
    }
    BackHandler(enabled = estadoMenu.isOpen) {
        escopo.launch { estadoMenu.close() }
    }

    ModalNavigationDrawer(
        drawerState = estadoMenu,
        drawerContent = {
            MenuNavegacao(
                telaAtual = viewModel.telaAtual,
                nomeUsuario = viewModel.nomeUsuario,
                aoSelecionar = { tela ->
                    viewModel.abrirTela(tela)
                    escopo.launch { estadoMenu.close() }
                },
                aoConfigurarServidor = {
                    escopo.launch { estadoMenu.close() }
                    aoConfigurarServidor()
                },
                aoSair = { viewModel.sair() }
            )
        }
    ) {
        Scaffold(
            containerColor = CoresPainel.Marfim,
            topBar = {
                // .topo: logo + tag "Painel de Controle" + botão Sair
                TopAppBar(
                    modifier = Modifier.background(Brush.horizontalGradient(GradienteLogo)),
                    navigationIcon = {
                        IconButton(onClick = { escopo.launch { estadoMenu.open() } }) {
                            Icon(Icons.Outlined.Menu, contentDescription = "Abrir menu de navegação", tint = CoresPainel.CremeLogo)
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LogoSelo(tamanho = 32.dp)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    "Gaspar Aesthetics",
                                    fontFamily = PlayfairDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = CoresPainel.CremeLogo,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        "Painel de Controle",
                                        fontSize = 10.sp,
                                        color = CoresPainel.Dourado,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.carregarDados() }, enabled = !viewModel.carregando) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Atualizar dados", tint = CoresPainel.CremeLogo)
                        }
                        BotaoPainel("Sair", onClick = { viewModel.sair() }, modifier = Modifier.padding(end = 8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { espacamento ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(espacamento)
            ) {
                val dados = viewModel.dados
                if (viewModel.carregando && dados != null) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = CoresPainel.Dourado, trackColor = CoresPainel.FundoTag)
                }
                val erro = viewModel.erroCarregamento
                if (erro != null && dados != null) {
                    BannerErro(erro, aoTentarNovamente = { viewModel.carregarDados() }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }

                when {
                    dados != null -> ConteudoDaTela(
                        viewModel = viewModel,
                        notificacoesAtivas = notificacoesAtivas,
                        aoAtivarNotificacoes = { ativarNotificacoes() },
                        aoPedirExclusao = { exclusao = it }
                    )
                    erro != null -> Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Não foi possível carregar os dados", fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(Modifier.height(12.dp))
                        BannerErro(erro, aoTentarNovamente = { viewModel.carregarDados() })
                    }
                    else -> CarregandoTela()
                }
            }
        }
    }

    exclusao?.let { pendente ->
        DialogoConfirmacao(
            titulo = "Excluir ${pendente.tipo.lowercase()}?",
            mensagem = "\"${pendente.nome}\" será removido(a) do banco de dados. Esta ação não pode ser desfeita.",
            textoConfirmar = "Excluir",
            aoConfirmar = {
                viewModel.excluir(pendente.acao, pendente.id, "${pendente.tipo} ${pendente.nome}")
                exclusao = null
            },
            aoCancelar = { exclusao = null }
        )
    }
}

/** Mostra a tela escolhida no menu, ligando cada ação da tela a uma função do ViewModel. */
@Composable
private fun ConteudoDaTela(
    viewModel: GasparViewModel,
    notificacoesAtivas: Boolean,
    aoAtivarNotificacoes: () -> Unit,
    aoPedirExclusao: (ExclusaoPendente) -> Unit
) {
    val dados = viewModel.dados ?: return
    when (viewModel.telaAtual) {
        Tela.VISAO_GERAL -> VisaoGeralScreen(
            dados = dados,
            nomeUsuario = viewModel.nomeUsuario,
            notificacoesAtivas = notificacoesAtivas,
            aoAtivarNotificacoes = aoAtivarNotificacoes,
            aoAbrirEstoque = { viewModel.abrirTela(Tela.ESTOQUE) }
        )
        Tela.CLIENTES -> ClientesScreen(
            clientes = dados.clientes,
            salvando = viewModel.salvando,
            aoCadastrar = { c, limpar -> viewModel.cadastrarCliente(c.nome, c.cpf, c.email, c.aniversario, limpar) },
            aoExcluir = { aoPedirExclusao(ExclusaoPendente("exCliente", it.id, "Cliente", it.nome)) }
        )
        Tela.PRODUTOS -> ProdutosScreen(
            dados = dados,
            salvando = viewModel.salvando,
            aoCadastrar = { p, limpar -> viewModel.cadastrarProduto(p.nome, p.descricao, p.preco, p.estoque, p.idMarca, p.idCategoria, limpar) },
            aoExcluir = { aoPedirExclusao(ExclusaoPendente("exProduto", it.id, "Produto", it.nome)) }
        )
        Tela.ESTOQUE -> EstoqueScreen(
            produtos = dados.produtos,
            estoqueEmEdicao = viewModel.estoqueEmEdicao,
            salvando = viewModel.salvando,
            aoAlterar = { produto, variacao -> viewModel.alterarEstoque(produto, variacao) },
            aoDefinir = { produto, valor -> viewModel.definirEstoque(produto, valor) }
        )
        Tela.MARCAS -> CadastroSimplesScreen(
            titulo = "Marcas",
            subtitulo = "Gerencie as marcas dos cosméticos.",
            rotuloCampo = "Nome da Marca *",
            textoBotao = "Cadastrar Marca",
            tipoItem = "Marca",
            itens = dados.marcas.map { ItemSimples(it.id, it.nome) },
            salvando = viewModel.salvando,
            aoCadastrar = { nome, limpar -> viewModel.cadastrarMarca(nome, limpar) },
            aoExcluir = { aoPedirExclusao(ExclusaoPendente("exMarca", it.id, "Marca", it.nome)) }
        )
        Tela.CATEGORIAS -> CadastroSimplesScreen(
            titulo = "Categorias",
            subtitulo = "Organize o catálogo por categorias.",
            rotuloCampo = "Nome da Categoria *",
            textoBotao = "Cadastrar Categoria",
            tipoItem = "Categoria",
            itens = dados.categorias.map { ItemSimples(it.id, it.nome) },
            salvando = viewModel.salvando,
            aoCadastrar = { nome, limpar -> viewModel.cadastrarCategoria(nome, limpar) },
            aoExcluir = { aoPedirExclusao(ExclusaoPendente("exCategoria", it.id, "Categoria", it.nome)) }
        )
        Tela.VENDEDORES -> VendedoresScreen(
            vendedores = dados.vendedores,
            salvando = viewModel.salvando,
            aoCadastrar = { v, limpar -> viewModel.cadastrarVendedor(v.nome, v.usuario, v.senha, limpar) },
            aoExcluir = { aoPedirExclusao(ExclusaoPendente("exVendedor", it.id, "Vendedor", it.nome)) }
        )
        Tela.VENDAS -> VendasScreen(
            dados = dados,
            salvando = viewModel.salvando,
            aoCadastrarProduto = { p, limpar -> viewModel.cadastrarProduto(p.nome, p.descricao, p.preco, p.estoque, p.idMarca, p.idCategoria, limpar) },
            aoRegistrarVenda = { v, limpar -> viewModel.registrarVenda(v.idProduto, v.quantidade, v.idCliente, v.idVendedor, v.formaDePagamento, limpar) }
        )
    }
}

/** Menu lateral (.menu do painel) com os mesmos itens e ícones da barra "Navegação". */
@Composable
private fun MenuNavegacao(
    telaAtual: Tela,
    nomeUsuario: String?,
    aoSelecionar: (Tela) -> Unit,
    aoConfigurarServidor: () -> Unit,
    aoSair: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Cabeçalho com o roxo da logo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(GradienteLogo))
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LogoSelo(tamanho = 52.dp)
                Text("Navegação", fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = CoresPainel.CremeLogo)
                if (nomeUsuario != null) {
                    Text(
                        "Conectado como $nomeUsuario",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {

            Tela.entries.filter { it.grupoPrincipal }.forEach { ItemMenu(it, it == telaAtual, aoSelecionar) }
            HorizontalDivider(color = CoresPainel.Borda, modifier = Modifier.padding(vertical = 12.dp))
            Tela.entries.filter { !it.grupoPrincipal }.forEach { ItemMenu(it, it == telaAtual, aoSelecionar) }

            HorizontalDivider(color = CoresPainel.Borda, modifier = Modifier.padding(vertical = 12.dp))
            NavigationDrawerItem(
                label = { Text("⚙️  Servidor da API", fontWeight = FontWeight.Medium) },
                selected = false,
                onClick = aoConfigurarServidor,
                shape = RoundedCornerShape(14.dp),
                colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = CoresPainel.TextoSuave)
            )
            NavigationDrawerItem(
                label = { Text("🚪  Sair", fontWeight = FontWeight.Medium) },
                selected = false,
                onClick = aoSair,
                shape = RoundedCornerShape(14.dp),
                colors = NavigationDrawerItemDefaults.colors(unselectedTextColor = CoresPainel.PerigoTexto)
            )
            }
        }
    }
}

/** .item / .item.ativo */
@Composable
private fun ItemMenu(tela: Tela, selecionado: Boolean, aoSelecionar: (Tela) -> Unit) {
    NavigationDrawerItem(
        icon = { Text(tela.emoji, fontSize = 18.sp, modifier = Modifier.clearAndSetSemantics { }) },
        label = { Text(tela.titulo, fontWeight = FontWeight.Medium) },
        selected = selecionado,
        onClick = { aoSelecionar(tela) },
        shape = RoundedCornerShape(14.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = CoresPainel.RoxoLogo,
            selectedTextColor = Color.White,
            unselectedContainerColor = Color.Transparent,
            unselectedTextColor = CoresPainel.TextoSuave
        ),
        modifier = Modifier.padding(vertical = 2.dp)
    )
}
