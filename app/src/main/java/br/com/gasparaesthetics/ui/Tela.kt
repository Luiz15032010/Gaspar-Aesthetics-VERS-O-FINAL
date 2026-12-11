package br.com.gasparaesthetics.ui

/**
 * Telas do aplicativo. São as mesmas seções do menu "Navegação" do painel web
 * (TelaAdmin.php), na mesma ordem e com os mesmos ícones.
 */
enum class Tela(val titulo: String, val emoji: String, val grupoPrincipal: Boolean) {
    VISAO_GERAL("Visão Geral", "📊", true),
    CLIENTES("Clientes", "👥", true),
    PRODUTOS("Produtos", "🧴", true),
    ESTOQUE("Estoque", "📦", true),
    MARCAS("Marcas", "🏷️", false),
    CATEGORIAS("Categorias", "📑", false),
    VENDEDORES("Vendedores", "💼", false),
    VENDAS("Histórico de Vendas", "🛒", false)
}
