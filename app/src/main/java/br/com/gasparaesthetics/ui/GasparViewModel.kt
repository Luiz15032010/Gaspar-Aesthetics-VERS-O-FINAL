package br.com.gasparaesthetics.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.gasparaesthetics.data.BootstrapResponse
import br.com.gasparaesthetics.data.GasparRepository
import br.com.gasparaesthetics.data.ProductDto
import br.com.gasparaesthetics.data.SessaoExpiradaException
import br.com.gasparaesthetics.data.SettingsStore
import br.com.gasparaesthetics.notificacoes.EstoqueNotificador
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Mensagem curta exibida na parte de baixo da tela (equivale ao "toast" do painel web). */
data class EventoUi(val mensagem: String, val sucesso: Boolean)

/**
 * Guarda o estado do aplicativo e faz as chamadas à API.
 * As telas (pasta ui/screens) apenas mostram esse estado e chamam as funções abaixo.
 * Por ser um ViewModel, o estado sobrevive a mudanças de configuração do Android.
 */
class GasparViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencias = SettingsStore(application)
    private val notificador = EstoqueNotificador(application)

    // ---------- Configuração (Preferences DataStore) ----------
    var enderecoServidor by mutableStateOf(SettingsStore.DEFAULT_API_URL)
        private set
    var configuracaoCarregada by mutableStateOf(false)
        private set
    var ultimoUsuario by mutableStateOf("")
        private set

    // ---------- Sessão ----------
    var logado by mutableStateOf(false)
        private set
    var nomeUsuario by mutableStateOf<String?>(null)
        private set
    var entrando by mutableStateOf(false)
        private set
    var erroLogin by mutableStateOf<String?>(null)
        private set

    // ---------- Dados vindos da API ----------
    var dados by mutableStateOf<BootstrapResponse?>(null)
        private set
    var carregando by mutableStateOf(false)
        private set
    var salvando by mutableStateOf(false)
        private set
    var erroCarregamento by mutableStateOf<String?>(null)
        private set

    // ---------- Navegação ----------
    var telaAtual by mutableStateOf(Tela.VISAO_GERAL)
        private set
    private var telaAposLogin: Tela? = null

    /** Valores de estoque alterados nos botões − / + ainda não confirmados pelo servidor. */
    val estoqueEmEdicao = mutableStateMapOf<Int, Int>()
    private val envioEstoque = mutableMapOf<Int, Job>()

    /** Evita pedir a permissão de notificação mais de uma vez por execução do app. */
    var permissaoNotificacaoSolicitada = false

    private val canalEventos = Channel<EventoUi>(Channel.BUFFERED)
    val eventos: Flow<EventoUi> = canalEventos.receiveAsFlow()

    init {
        viewModelScope.launch {
            enderecoServidor = preferencias.lerEnderecoApi()
            ultimoUsuario = preferencias.lerUltimoUsuario()
            configuracaoCarregada = true
        }
    }

    private fun repositorio() = GasparRepository(enderecoServidor)

    private fun avisar(mensagem: String, sucesso: Boolean) {
        canalEventos.trySend(EventoUi(mensagem, sucesso))
    }

    // ======================= NAVEGAÇÃO =======================

    fun abrirTela(tela: Tela) {
        telaAtual = tela
    }

    /** Usado pela notificação: abre a tela agora ou logo depois do login. */
    fun abrirTelaQuandoPossivel(tela: Tela) {
        if (logado) telaAtual = tela else telaAposLogin = tela
    }

    // ======================= LOGIN / LOGOUT =======================

    fun entrar(usuario: String, senha: String, lembrarUsuario: Boolean) {
        if (entrando) return
        viewModelScope.launch {
            entrando = true
            erroLogin = null
            try {
                val resposta = repositorio().login(usuario, senha)
                val usuarioSalvo = if (lembrarUsuario) usuario.trim() else ""
                preferencias.salvarUltimoUsuario(usuarioSalvo)
                ultimoUsuario = usuarioSalvo
                nomeUsuario = resposta.nome ?: usuario.trim()
                telaAtual = telaAposLogin ?: Tela.VISAO_GERAL
                telaAposLogin = null
                logado = true
                atualizarDados()
            } catch (erro: Exception) {
                erroLogin = erro.message ?: "Não foi possível conectar ao servidor."
            } finally {
                entrando = false
            }
        }
    }

    fun sair() {
        viewModelScope.launch {
            try {
                repositorio().logout()
            } catch (_: Exception) {
                // Endereço inválido: a sessão local é encerrada mesmo assim.
            }
            encerrarSessao(null)
        }
    }

    private fun encerrarSessao(mensagem: String?) {
        envioEstoque.values.forEach { it.cancel() }
        envioEstoque.clear()
        estoqueEmEdicao.clear()
        logado = false
        nomeUsuario = null
        dados = null
        erroCarregamento = null
        telaAtual = Tela.VISAO_GERAL
        erroLogin = mensagem
    }

    // ======================= SERVIDOR =======================

    fun salvarServidor(url: String) {
        viewModelScope.launch {
            try {
                val novoEndereco = url.trim().let { if (it.endsWith("/")) it else "$it/" }
                preferencias.salvarEnderecoApi(novoEndereco)
                val mudou = novoEndereco != enderecoServidor
                if (mudou && logado) {
                    // A sessão pertence ao servidor anterior.
                    try { repositorio().logout() } catch (_: Exception) { }
                    encerrarSessao("Endereço do servidor alterado. Faça login novamente.")
                }
                enderecoServidor = novoEndereco
                avisar("Endereço do servidor salvo.", true)
            } catch (erro: Exception) {
                avisar("Não foi possível salvar o endereço: ${erro.message}", false)
            }
        }
    }

    // ======================= LEITURA (GET bootstrap) =======================

    fun carregarDados() {
        if (!logado) return
        viewModelScope.launch { atualizarDados() }
    }

    private suspend fun atualizarDados(): Boolean {
        carregando = true
        erroCarregamento = null
        return try {
            val resposta = repositorio().carregarDados()
            dados = resposta
            resposta.usuarioLogado?.let { nomeUsuario = it }
            notificador.verificar(resposta.produtos)
            true
        } catch (erro: SessaoExpiradaException) {
            encerrarSessao(erro.message)
            false
        } catch (erro: Exception) {
            erroCarregamento = erro.message ?: "Não foi possível conectar à API."
            false
        } finally {
            carregando = false
        }
    }

    // ======================= ESCRITA (POST api_admin.php) =======================

    /**
     * Envia uma ação ao api_admin.php. Em caso de sucesso, limpa o formulário
     * (aoConcluir), mostra a mensagem e recarrega os dados do servidor.
     */
    private fun executar(campos: Map<String, String>, mensagemSucesso: String, aoConcluir: () -> Unit = {}) {
        if (salvando) return
        viewModelScope.launch {
            salvando = true
            try {
                repositorio().executarAcao(campos)
                aoConcluir()
                avisar(mensagemSucesso, true)
                atualizarDados()
            } catch (erro: SessaoExpiradaException) {
                encerrarSessao(erro.message)
            } catch (erro: Exception) {
                avisar(erro.message ?: "Não foi possível concluir a operação.", false)
            } finally {
                salvando = false
            }
        }
    }

    fun cadastrarCliente(nome: String, cpf: String, email: String, aniversario: String, aoConcluir: () -> Unit) =
        executar(
            mapOf("acao" to "cadCliente", "nome" to nome, "cpf" to cpf, "email" to email, "nasc" to aniversario),
            "Cliente cadastrado com sucesso!", aoConcluir
        )

    fun cadastrarProduto(
        nome: String, descricao: String, preco: String, estoque: String,
        idMarca: String, idCategoria: String, aoConcluir: () -> Unit
    ) = executar(
        mapOf(
            "acao" to "cadProduto", "nome" to nome, "desc" to descricao, "preco" to preco,
            "estoque" to estoque, "idMarca" to idMarca, "idCategoria" to idCategoria
        ),
        "Produto cadastrado no catálogo!", aoConcluir
    )

    fun registrarVenda(
        idProduto: String, quantidade: String, idCliente: String,
        idVendedor: String, formaDePagamento: String, aoConcluir: () -> Unit
    ) = executar(
        mapOf(
            "acao" to "registrarVenda", "idProduto" to idProduto, "quantidade" to quantidade,
            "idCliente" to idCliente, "idVendedor" to idVendedor, "formaDePagamento" to formaDePagamento
        ),
        "Venda registrada! O estoque foi atualizado.", aoConcluir
    )

    fun cadastrarMarca(nome: String, aoConcluir: () -> Unit) =
        executar(mapOf("acao" to "cadMarca", "nome" to nome), "Marca cadastrada!", aoConcluir)

    fun cadastrarCategoria(nome: String, aoConcluir: () -> Unit) =
        executar(mapOf("acao" to "cadCategoria", "nome" to nome), "Categoria cadastrada!", aoConcluir)

    fun cadastrarVendedor(nome: String, usuario: String, senha: String, aoConcluir: () -> Unit) =
        executar(
            mapOf("acao" to "cadVendedor", "nome" to nome, "usuario" to usuario, "senha" to senha),
            "Vendedor cadastrado!", aoConcluir
        )

    /** acao: exCliente, exProduto, exMarca, exCategoria ou exVendedor (mesmas ações do painel). */
    fun excluir(acao: String, id: Int, descricao: String) =
        executar(mapOf("acao" to acao, "id" to id.toString()), "$descricao excluído(a).")

    fun definirEstoque(produto: ProductDto, quantidade: Int) {
        envioEstoque.remove(produto.id)?.cancel()
        estoqueEmEdicao.remove(produto.id)
        executar(
            mapOf("acao" to "setEstoque", "id" to produto.id.toString(), "v" to quantidade.toString()),
            "Estoque de ${produto.nome}: $quantidade un."
        )
    }

    /**
     * Botões − / + da tela Estoque. Assim como no painel web, o número muda na hora;
     * o envio ao servidor espera 0,6 s sem novos toques para mandar só o valor final.
     */
    fun alterarEstoque(produto: ProductDto, variacao: Int) {
        val atual = estoqueEmEdicao[produto.id] ?: produto.estoque
        val novo = (atual + variacao).coerceAtLeast(0)
        if (novo == atual) return
        estoqueEmEdicao[produto.id] = novo

        envioEstoque[produto.id]?.cancel()
        envioEstoque[produto.id] = viewModelScope.launch {
            delay(600)
            try {
                repositorio().executarAcao(
                    mapOf("acao" to "setEstoque", "id" to produto.id.toString(), "v" to novo.toString())
                )
                avisar("Estoque de ${produto.nome}: $novo un.", true)
                atualizarDados()
            } catch (cancelado: CancellationException) {
                // Um novo toque substituiu este envio: não é erro.
                throw cancelado
            } catch (erro: SessaoExpiradaException) {
                encerrarSessao(erro.message)
            } catch (erro: Exception) {
                avisar(erro.message ?: "Não foi possível atualizar o estoque.", false)
            } finally {
                // Depois de recarregar, a lista já mostra o valor real do banco.
                if (estoqueEmEdicao[produto.id] == novo) estoqueEmEdicao.remove(produto.id)
                if (envioEstoque[produto.id] == coroutineContext[Job]) envioEstoque.remove(produto.id)
            }
        }
    }

    // ======================= NOTIFICAÇÕES =======================

    /** Chamado quando o usuário concede a permissão: avisa na hora se já houver estoque baixo. */
    fun notificacoesAtivadas() {
        notificador.reiniciar()
        dados?.let { notificador.verificar(it.produtos) }
    }
}
