package br.com.gasparaesthetics.data

import com.google.gson.Gson
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Field
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

private data class ApiErrorPayload(
    val erro: String? = null,
    val error: String? = null,
    val message: String? = null
)

/** Lançada quando o servidor responde HTTP 401: o usuário precisa entrar novamente. */
class SessaoExpiradaException(mensagem: String) : IOException(mensagem)

/**
 * Guarda em memória o cookie de sessão do PHP (PHPSESSID).
 * O painel COM_LOGIN controla o acesso por $_SESSION, então todas as chamadas
 * precisam reenviar o mesmo cookie recebido no login.
 */
object SessaoCookieJar : CookieJar {
    private val cookies = mutableMapOf<String, MutableList<Cookie>>()

    @Synchronized
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val lista = this.cookies.getOrPut(url.host) { mutableListOf() }
        cookies.forEach { novo ->
            lista.removeAll { it.name == novo.name && it.path == novo.path }
            if (novo.expiresAt > System.currentTimeMillis()) lista.add(novo)
        }
    }

    @Synchronized
    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val agora = System.currentTimeMillis()
        val lista = cookies[url.host] ?: return emptyList()
        lista.removeAll { it.expiresAt <= agora }
        return lista.filter { it.matches(url) }
    }

    @Synchronized
    fun limpar() {
        cookies.clear()
    }
}

interface GasparApiService {
    @FormUrlEncoded
    @POST("api_mobile.php")
    suspend fun login(
        @Field("usuario") usuario: String,
        @Field("senha") senha: String,
        @Field("acao") acao: String = "login"
    ): Response<LoginResponse>

    @FormUrlEncoded
    @POST("api_mobile.php")
    suspend fun logout(
        @Field("acao") acao: String = "logout"
    ): Response<ActionResponse>

    @GET("api_mobile.php")
    suspend fun carregarDados(
        @Query("acao") acao: String = "bootstrap"
    ): Response<BootstrapResponse>

    @FormUrlEncoded
    @POST("api_admin.php")
    suspend fun executarAcao(
        @FieldMap campos: Map<String, String>
    ): Response<ActionResponse>
}

class GasparRepository(baseUrl: String) {
    private val service: GasparApiService
    private val gson = Gson()

    init {
        val url = baseUrl.trim().let {
            if (it.endsWith("/")) it else "$it/"
        }
        require(url.startsWith("http://") || url.startsWith("https://")) {
            "Informe um endereço iniciado por http:// ou https://."
        }

        service = Retrofit.Builder()
            .baseUrl(url)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(GasparApiService::class.java)
    }

    suspend fun login(usuario: String, senha: String): LoginResponse {
        val resposta = validarResposta(
            service.login(usuario.trim(), senha),
            "Não foi possível fazer login.",
            "api_mobile.php",
            respostaLogin = true
        )
        if (!resposta.ok) {
            throw IOException(resposta.erro ?: "Usuário ou senha inválidos.")
        }
        return resposta
    }

    suspend fun logout() {
        try {
            service.logout()
        } catch (_: Exception) {
            // Mesmo sem resposta do servidor, a sessão local é descartada.
        } finally {
            SessaoCookieJar.limpar()
        }
    }

    suspend fun carregarDados(): BootstrapResponse {
        val resposta = validarResposta(
            service.carregarDados(),
            "Não foi possível carregar os dados do servidor.",
            "api_mobile.php"
        )
        if (!resposta.ok) {
            throw IOException(resposta.erro ?: "A API não conseguiu carregar os dados.")
        }
        return resposta
    }

    suspend fun executarAcao(campos: Map<String, String>): ActionResponse {
        val resposta = validarResposta(
            service.executarAcao(campos),
            "A operação não foi concluída.",
            "api_admin.php"
        )
        if (!resposta.ok) {
            throw IOException(resposta.erro ?: "A operação não foi concluída.")
        }
        return resposta
    }

    private fun <T> validarResposta(
        response: Response<T>,
        mensagemPadrao: String,
        endpoint: String,
        respostaLogin: Boolean = false
    ): T {
        if (!response.isSuccessful) {
            val corpo = response.errorBody()?.string()
            val mensagemApi = try {
                corpo?.let { gson.fromJson(it, ApiErrorPayload::class.java) }
                    ?.let { it.erro ?: it.error ?: it.message }
            } catch (_: Exception) {
                null
            }

            // No login, 401 significa usuário/senha incorretos; nas demais chamadas, sessão expirada.
            if (response.code() == 401 && !respostaLogin) {
                SessaoCookieJar.limpar()
                throw SessaoExpiradaException(mensagemApi ?: "Sessão expirada. Faça login novamente.")
            }

            val mensagemStatus = when (response.code()) {
                401 -> "Usuário ou senha inválidos."
                404 -> "HTTP 404: o USBWebserver não encontrou $endpoint. Copie a pasta " +
                    "$PASTA_PAINEL para dentro da pasta root do USBWebserver e confira se o " +
                    "endereço termina com essa pasta/."
                500 -> "HTTP 500: o servidor PHP encontrou um erro ao executar $endpoint. " +
                    "Confira conexao.php e os logs do Apache/PHP."
                403 -> "HTTP 403: o servidor bloqueou o acesso a $endpoint. Confira as permissões do Apache."
                else -> "$mensagemPadrao (HTTP ${response.code()})."
            }
            throw IOException(mensagemApi ?: mensagemStatus)
        }

        return response.body() ?: throw IOException("O servidor retornou uma resposta vazia.")
    }

    companion object {
        const val PASTA_PAINEL = "Gaspar_Aesthetics_Painel_Admin_COM_LOGIN"

        // Cliente único para que o cookie de sessão seja compartilhado por todas as chamadas.
        private val httpClient: OkHttpClient = OkHttpClient.Builder()
            .cookieJar(SessaoCookieJar)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }
}
