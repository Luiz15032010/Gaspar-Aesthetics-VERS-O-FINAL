# Gaspar Aesthetics Mobile

Aplicativo Android (Kotlin + Jetpack Compose) do sistema **Gaspar Aesthetics**, loja de cosméticos do Trabalho Interdisciplinar. O app é a interface móvel do mesmo sistema usado no painel web: consome a API PHP do painel **Gaspar_Aesthetics_Painel_Admin_COM_LOGIN** e trabalha com os dados reais do banco MySQL `gaspar_aesthetics`.

## Funcionalidades

| Tela | O que faz | Integração |
|---|---|---|
| Login | Entrar com o mesmo usuário do painel web; "Lembrar de mim" | `POST api_mobile.php` (`login`) |
| 📊 Visão Geral | Indicadores, últimas 5 vendas, alertas de estoque | `GET api_mobile.php?acao=bootstrap` |
| 👥 Clientes | Cadastrar, buscar e excluir clientes | `POST api_admin.php` (`cadCliente`, `exCliente`) |
| 🧴 Produtos | Cadastrar, buscar e excluir produtos | `cadProduto`, `exProduto` |
| 📦 Estoque | Status (Disponível/Baixo/Sem estoque) e ajuste com − / + | `setEstoque` |
| 🏷️ Marcas | Cadastrar e excluir marcas | `cadMarca`, `exMarca` |
| 📑 Categorias | Cadastrar e excluir categorias | `cadCategoria`, `exCategoria` |
| 💼 Vendedores | Cadastrar e excluir vendedores (senha com hash no servidor) | `cadVendedor`, `exVendedor` |
| 🛒 Histórico de Vendas | Registrar venda (baixa o estoque) e ver o histórico | `registrarVenda` |

As telas seguem o visual do painel web (fontes Playfair Display e Poppins, cards, selos de status e textos), com a logo oficial da loja no ícone do app, no login, na barra superior e no menu, e o roxo da logo como cor de identidade.

## Recurso do dispositivo

- **Notificação de estoque baixo**: quando um produto fica com 5 unidades ou menos (mesmo limite do painel), o Android mostra uma notificação. Tocar nela abre a tela Estoque.
- **Permissão em tempo de execução**: no Android 13+ o app pede `POST_NOTIFICATIONS` após o login. Se for negada, o botão "Ativar notificações" na Visão Geral abre as configurações do sistema.
- **Feedback tátil**: o celular vibra ao concluir uma operação com sucesso.

## Persistência

| Dado | Onde fica | Por quê |
|---|---|---|
| Clientes, produtos, vendas, etc. | MySQL, pelo back-end PHP | Dado compartilhado com o painel web; o app nunca acessa o MySQL direto |
| Endereço da API e último usuário | Preferences DataStore (no aparelho) | Configuração local; a senha **não** é salva |
| Sessão | Cookie `PHPSESSID` em memória | Mesma sessão PHP do painel; some ao fechar o app |

## Tecnologias

Kotlin 2.3 · Jetpack Compose (Material 3) · ViewModel · Retrofit 2 + Gson · OkHttp (CookieJar) · Preferences DataStore · Coroutines · minSdk 26 / targetSdk 35.

## Estrutura do código

```
app/src/main/java/br/com/gasparaesthetics/
├── MainActivity.kt              ponto de entrada; abre a tela Estoque pela notificação
├── data/                        comunicação com a API (não depende das telas)
│   ├── ApiService.kt            endpoints Retrofit, repositório, CookieJar da sessão
│   ├── Models.kt                classes que recebem o JSON da API
│   └── SettingsStore.kt         Preferences DataStore (URL e último usuário)
├── notificacoes/
│   └── EstoqueNotificador.kt    canal e notificação de estoque baixo
└── ui/
    ├── GasparViewModel.kt       estado do app e chamadas à API
    ├── GasparApp.kt             login x área logada, menu lateral, barra superior
    ├── Tela.kt                  lista das telas (mesmas do menu do painel)
    ├── components/              cards, botões, selos, campos e formatadores reutilizáveis
    ├── screens/                 uma tela por arquivo
    └── theme/Theme.kt           cores e fontes do painel
```

## Como executar

### 1. Back-end (USBWebserver)

1. Copie a pasta `USBWEBSERVER_ROOT/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN` para dentro de `USBWebserver\root\`.
2. Inicie Apache e MySQL. O `conexao.php` usa: host `localhost`, usuário `root`, senha `usbw`, banco `gaspar_aesthetics`.
3. Teste no navegador: `http://localhost:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/api_mobile.php?acao=sessao` deve responder `{"ok":true,...}`.

### 2. Aplicativo (Android Studio)

1. Abra esta pasta no Android Studio (**File > Open**) e aguarde o Gradle Sync.
2. Rode no emulador (botão ▶).
3. Endereço da API (já é o padrão no emulador):
   `http://10.0.2.2:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/`
4. Em um celular físico, toque na engrenagem da tela de login e troque `10.0.2.2` pelo IP do computador (mesma rede Wi-Fi).

### Credenciais de demonstração

| Usuário | Senha | Observação |
|---|---|---|
| `ana.silva` | `123456` | Vendedora dos dados fictícios (`DADOS_FICTICIOS_MODELO_FISICO.sql`) |
| `bruno.costa` | `123456` | Vendedor dos dados fictícios |
| `admin` | definida em `funcoes.php` | Administrador do painel |

## Endpoints usados

| Funcionalidade | Método | Endpoint | Envia | Recebe |
|---|---|---|---|---|
| Login | POST | `api_mobile.php` | `acao=login`, `usuario`, `senha` | `ok`, `nome` + cookie de sessão |
| Logout | POST | `api_mobile.php` | `acao=logout` | `ok` |
| Carregar dados | GET | `api_mobile.php?acao=bootstrap` | — | `dashboard`, `produtos`, `clientes`, `marcas`, `categorias`, `vendedores`, `vendas`, `ultimasVendas` |
| Cadastros, exclusões, estoque e vendas | POST | `api_admin.php` | `acao` + campos do formulário | `ok` ou `erro` |

Sem sessão válida, a API responde **HTTP 401** e o app volta para o login.

## Git / GitHub

```bash
git init
git add .
git commit -m "Gaspar Aesthetics Mobile: app Android integrado ao painel COM_LOGIN"
git branch -M main
git remote add origin https://github.com/USUARIO/gaspar-aesthetics-mobile.git
git push -u origin main
```

Cada integrante deve fazer os próprios commits (com o próprio usuário do Git) nas partes em que trabalhou.
