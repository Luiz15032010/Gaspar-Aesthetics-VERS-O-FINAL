package br.com.gasparaesthetics.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.gasparDataStore by preferencesDataStore(name = "gaspar_mobile_settings")

class SettingsStore(private val context: Context) {
    private val baseUrlKey = stringPreferencesKey("api_base_url")
    private val ultimoUsuarioKey = stringPreferencesKey("ultimo_usuario")

    suspend fun lerEnderecoApi(): String {
        val salvo = context.gasparDataStore.data.first()[baseUrlKey]
        // Instalações antigas apontavam para a pasta do painel sem login; migra automaticamente.
        if (salvo != null && salvo.contains(PASTA_ANTIGA)) {
            val migrado = salvo.replace(PASTA_ANTIGA, GasparRepository.PASTA_PAINEL)
            salvarEnderecoApi(migrado)
            return migrado
        }
        return salvo ?: DEFAULT_API_URL
    }

    suspend fun salvarEnderecoApi(url: String) {
        context.gasparDataStore.edit { preferences ->
            preferences[baseUrlKey] = url.trim()
        }
    }

    /** Apenas o nome de usuário é lembrado; a senha nunca é gravada no aparelho. */
    suspend fun lerUltimoUsuario(): String {
        return context.gasparDataStore.data.first()[ultimoUsuarioKey] ?: ""
    }

    suspend fun salvarUltimoUsuario(usuario: String) {
        context.gasparDataStore.edit { preferences ->
            preferences[ultimoUsuarioKey] = usuario.trim()
        }
    }

    companion object {
        const val DEFAULT_API_URL = "http://10.0.2.2:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/"
        private const val PASTA_ANTIGA = "Gaspar_Aesthetics_Painel_Admin_DADOS_CORRIGIDO"
    }
}
