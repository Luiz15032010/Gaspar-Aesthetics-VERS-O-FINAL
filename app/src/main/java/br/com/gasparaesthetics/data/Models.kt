package br.com.gasparaesthetics.data

import com.google.gson.annotations.SerializedName

data class DashboardDto(
    @SerializedName(value = "totalCustomers", alternate = ["totalClientes"]) val totalClientes: Int = 0,
    @SerializedName(value = "totalProducts", alternate = ["totalProdutos"]) val totalProdutos: Int = 0,
    @SerializedName(value = "totalStock", alternate = ["totalEstoque"]) val totalEstoque: Int = 0,
    @SerializedName(value = "totalSales", alternate = ["totalVendas"]) val totalVendas: Int = 0
)

data class ProductDto(
    @SerializedName(value = "idProduct", alternate = ["idProduto"]) val id: Int = 0,
    @SerializedName(value = "name", alternate = ["nome"]) val nome: String = "",
    @SerializedName(value = "description", alternate = ["descricao"]) val descricao: String? = null,
    @SerializedName(value = "price", alternate = ["preco"]) val preco: Double = 0.0,
    @SerializedName(value = "stock", alternate = ["estoque"]) val estoque: Int = 0,
    @SerializedName(value = "idBrand", alternate = ["idMarca"]) val idMarca: Int? = null,
    @SerializedName(value = "nameBrand", alternate = ["nomeMarca"]) val nomeMarca: String? = null,
    @SerializedName(value = "idCategory", alternate = ["idCategoria"]) val idCategoria: Int? = null,
    @SerializedName(value = "nameCategory", alternate = ["nomeCategoria"]) val nomeCategoria: String? = null
)

data class ClientDto(
    @SerializedName(value = "idClient", alternate = ["idCliente"]) val id: Int = 0,
    @SerializedName("cpf") val cpf: String = "",
    @SerializedName(value = "name", alternate = ["nome"]) val nome: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName(value = "birthday", alternate = ["aniversario"]) val aniversario: String? = null
)

data class BrandDto(
    @SerializedName(value = "idBrand", alternate = ["idMarca"]) val id: Int = 0,
    @SerializedName(value = "name", alternate = ["nome"]) val nome: String = ""
)

data class CategoryDto(
    @SerializedName(value = "idCategory", alternate = ["idCategoria"]) val id: Int = 0,
    @SerializedName(value = "nameCategory", alternate = ["nomeCategoria"]) val nome: String = ""
)

data class SellerDto(
    @SerializedName(value = "vendorID", alternate = ["idVendedor"]) val id: Int = 0,
    @SerializedName(value = "name", alternate = ["nome"]) val nome: String = "",
    @SerializedName(value = "user", alternate = ["usuario"]) val usuario: String = ""
)

data class SaleDto(
    @SerializedName(value = "idSale", alternate = ["idCompra"]) val id: Int = 0,
    @SerializedName(value = "saleDate", alternate = ["dataCompra"]) val dataCompra: String = "",
    @SerializedName(value = "paymentMethod", alternate = ["formaDePagamento"]) val formaDePagamento: String = "",
    @SerializedName(value = "clientName", alternate = ["nomeCliente"]) val nomeCliente: String? = null,
    @SerializedName(value = "sellerName", alternate = ["nomeVendedor"]) val nomeVendedor: String? = null,
    @SerializedName(value = "saleItems", alternate = ["itensVenda"]) val itensVenda: String? = null,
    @SerializedName(value = "saleTotal", alternate = ["totalVenda"]) val totalVenda: Double = 0.0
)

data class BootstrapResponse(
    @SerializedName("ok") val ok: Boolean = false,
    @SerializedName(value = "error", alternate = ["erro"]) val erro: String? = null,
    @SerializedName("usuario") val usuarioLogado: String? = null,
    @SerializedName("dashboard") val dashboard: DashboardDto = DashboardDto(),
    @SerializedName(value = "products", alternate = ["produtos"]) val produtos: List<ProductDto> = emptyList(),
    @SerializedName(value = "clients", alternate = ["clientes"]) val clientes: List<ClientDto> = emptyList(),
    @SerializedName(value = "brands", alternate = ["marcas"]) val marcas: List<BrandDto> = emptyList(),
    @SerializedName(value = "categories", alternate = ["categorias"]) val categorias: List<CategoryDto> = emptyList(),
    @SerializedName(value = "vendors", alternate = ["vendedores"]) val vendedores: List<SellerDto> = emptyList(),
    @SerializedName(value = "sales", alternate = ["vendas"]) val vendas: List<SaleDto> = emptyList(),
    @SerializedName(value = "lastSales", alternate = ["ultimasVendas"]) val ultimasVendas: List<SaleDto> = emptyList()
)

data class ActionResponse(
    @SerializedName("ok") val ok: Boolean = false,
    @SerializedName(value = "error", alternate = ["erro"]) val erro: String? = null,
    @SerializedName(value = "idSale", alternate = ["idCompra"]) val idCompra: Int? = null
)

data class LoginResponse(
    @SerializedName("ok") val ok: Boolean = false,
    @SerializedName(value = "error", alternate = ["erro"]) val erro: String? = null,
    @SerializedName("nome") val nome: String? = null
)
