# Gaspar Aesthetics Mobile — Documentação técnica

## Objetivo

Aplicativo Android em Kotlin e Jetpack Compose para apresentar, no celular, os principais fluxos do painel administrativo Gaspar Aesthetics. O aplicativo consome a API PHP e utiliza o mesmo banco MySQL do projeto interdisciplinar.

## Funcionalidades implementadas

O app reproduz as 8 seções do menu "Navegação" do painel web (TelaAdmin.php), com o mesmo visual (cores do admin.css, fontes Playfair Display e Poppins, cards, selos e textos).

| Tela | Funcionalidade | Persistência |
|---|---|---|
| Login | Acesso com as credenciais do painel; "Lembrar de mim" | POST `api_mobile.php` (`login`) + sessão PHP; usuário no DataStore |
| Visão Geral | Indicadores, últimas 5 vendas, alertas de estoque | GET `bootstrap` |
| Clientes | Cadastro, busca e exclusão | POST `cadCliente`, `exCliente` |
| Produtos | Cadastro, busca e exclusão | POST `cadProduto`, `exProduto` |
| Estoque | Status e ajuste com − / + (ou valor exato) | POST `setEstoque` |
| Marcas | Cadastro e exclusão | POST `cadMarca`, `exMarca` |
| Categorias | Cadastro e exclusão | POST `cadCategoria`, `exCategoria` |
| Vendedores | Cadastro e exclusão | POST `cadVendedor`, `exVendedor` |
| Histórico de Vendas | Cadastrar produto, registrar venda, histórico | POST `registrarVenda` |
| Configuração | Endereço do servidor | Preferences DataStore |

A tela não solicita pagamento nem abre confirmação separada. A forma de pagamento é apenas um dado do registro da venda, tal como no banco de dados do projeto original.

## Arquitetura

- `MainActivity.kt`: ponto de entrada; cria o ViewModel e trata o toque na notificação.
- `data/`: comunicação com a API (Retrofit, modelos JSON, CookieJar da sessão, DataStore). Não depende das telas.
- `notificacoes/EstoqueNotificador.kt`: canal e notificação de estoque baixo.
- `ui/GasparViewModel.kt`: estado do app (sessão, dados, carregamento, erros) e todas as chamadas à API.
- `ui/GasparApp.kt`: decide entre login e área logada; menu lateral, barra superior, mensagens.
- `ui/screens/`: uma tela por arquivo; recebem dados e funções (não chamam a API diretamente).
- `ui/components/`: componentes reutilizáveis (cards, botões, selos, campos, formatadores).
- `ui/theme/Theme.kt`: cores e fontes copiadas do painel web.

## Comunicação com o Back-End

O back-end é o painel `Gaspar_Aesthetics_Painel_Admin_COM_LOGIN`. Todas as rotas de dados exigem a sessão PHP criada no login (`$_SESSION['admin_logado']`); sem ela respondem HTTP 401 e o app volta para a tela de login.

### Autenticação

- `POST api_mobile.php` com `acao=login`, `usuario`, `senha` → `{"ok":true,"nome":"..."}` e cookie de sessão.
- `POST api_mobile.php` com `acao=logout` → encerra a sessão.
- `GET api_mobile.php?acao=sessao` → `{"ok":true,"logado":true|false}`.

A validação de usuário e senha é a função `autenticarUsuario()` em `funcoes.php`, usada também pelo `login.php` do painel web.

### Leitura

`GET api_mobile.php?acao=bootstrap`

Retorna um objeto JSON com `ok`, `usuario`, `dashboard`, `produtos`, `clientes`, `marcas`, `categorias`, `vendedores`, `vendas` e `ultimasVendas`.

### Escrita

`POST api_admin.php` com corpo `application/x-www-form-urlencoded`:

- `acao=cadProduto`: nome, desc, preco, estoque, idMarca, idCategoria.
- `acao=cadCliente`: nome, cpf, email, nasc.
- `acao=registrarVenda`: idProduto, quantidade, idCliente, idVendedor, formaDePagamento.
- `acao=setEstoque`: id, v.
- `acao=cadMarca` / `acao=cadCategoria`: nome.
- `acao=cadVendedor`: nome, usuario, senha (o PHP grava a senha com hash).
- `acao=exCliente`, `exProduto`, `exMarca`, `exCategoria`, `exVendedor`: id (o app pede confirmação antes).

O endpoint `api_admin.php` é o original do painel entregue pelo grupo. Ele cria os registros de venda e diminui o estoque dentro de uma transação MySQL.

## Recursos Android

- Notificação de estoque baixo (canal próprio, permissão `POST_NOTIFICATIONS` no Android 13+, toque abre a tela Estoque).
- Feedback tátil via `LocalHapticFeedback` ao concluir ações.
- Botão Voltar do Android: fecha o menu ou volta para a Visão Geral.
- Seletor de data nativo (Material 3) no cadastro de clientes.
- Preferências locais via Preferences DataStore.
- Interface responsiva em Compose com estados de carregamento, erro e lista vazia.

## Decisões e limites do modelo

O banco fornecido não contém coluna de código de barras. O app não adiciona esse recurso porque isso exigiria alterar o modelo de dados e o cadastro PHP. O acesso usa o login real do painel COM LOGIN; a senha não é armazenada no aparelho.

## Segurança

A configuração HTTP sem TLS foi habilitada para permitir teste local com o servidor PHP do grupo. O servidor deve permanecer em rede local e não deve ser publicado na internet sem HTTPS, pois usuário e senha trafegam sem criptografia em HTTP. As credenciais MySQL ficam exclusivamente no arquivo PHP do servidor, nunca dentro do aplicativo.

## Versões do projeto

- Android Gradle Plugin 8.13.0
- Gradle 8.13
- Kotlin 2.3.0
- Compose BOM 2025.11.00
- compileSdk 35 / targetSdk 35 / minSdk 26
- Java/JVM 17
