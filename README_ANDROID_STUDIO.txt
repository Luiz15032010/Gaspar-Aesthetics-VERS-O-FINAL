GASPAR AESTHETICS MOBILE
Aplicativo Android nativo em Kotlin + Jetpack Compose

============================================================
1. O QUE ESTE PACOTE CONTEM
============================================================
- Projeto Android Studio completo, com app/ e arquivos Gradle.
- Código-fonte Kotlin e interfaces Jetpack Compose.
- Visão Geral com indicadores e últimas cinco vendas reais.
- Produtos: consulta, pesquisa, cadastro e ajuste de estoque.
- Clientes: consulta, pesquisa e cadastro.
- Vendas: registro de venda, histórico e escolha de cliente/vendedor.
- Tela de login: usa o mesmo usuário e senha do painel Gaspar_Aesthetics_Painel_Admin_COM_LOGIN.
- Botão Sair (logout) e retorno automático ao login quando a sessão expira.
- Configuração do endereço da API salva no aparelho com DataStore.
- Integração HTTP com os arquivos PHP do projeto original.
- Feedback tátil do Android ao concluir operações.
- Pasta USBWEBSERVER_ROOT/ com o painel PHP COM LOGIN já adaptado para o app
  (inclui o endpoint api_mobile.php).

O aplicativo não tem uma tela separada de confirmação de pagamento. Ao registrar
uma venda, o sistema grava a compra, o item da compra e atualiza o estoque no MySQL.
A interface apresenta apenas uma mensagem breve de sucesso.

============================================================
2. ABRIR E EXECUTAR NO ANDROID STUDIO
============================================================
1) Extraia o ZIP inteiro para uma pasta local (não execute o projeto de dentro do ZIP).
2) A pasta extraída já é a raiz do projeto. Ela deve mostrar diretamente:
   settings.gradle.kts, build.gradle.kts, gradle.properties e a pasta app.
3) Abra o Android Studio, escolha Open e selecione EXATAMENTE essa pasta extraída.
   Não entre em uma subpasta chamada GasparAestheticsMobile: ela não existe neste ZIP.
4) Aguarde o Gradle Sync terminar.
5) Se o Android Studio solicitar componentes do SDK, instale Android SDK Platform 35
   e as Build-Tools recomendadas pelo próprio Android Studio.
6) Em Settings > Build, Execution, Deployment > Build Tools > Gradle, use o Gradle JDK
   embutido no Android Studio ou outro JDK 17 ou superior.
7) Inicie um emulador ou conecte um aparelho Android com depuração USB ativada.
8) Selecione o dispositivo e clique em Run (triângulo verde).

CONFIGURAÇÃO DE BUILD UTILIZADA
- Android Gradle Plugin: 8.13.0
- Gradle: 8.13
- Kotlin: 2.3.0
- Jetpack Compose BOM: 2025.11.00
- compileSdk / targetSdk: 35
- minSdk: 26
- Java/JVM target: 17

PRIMEIRA SINCRONIZAÇÃO
Os scripts gradlew e gradlew.bat preparam a distribuição oficial Gradle 8.13 no
perfil do usuário, verificando o SHA-256 publicado pelo projeto Gradle antes de
extrair. A primeira sincronização precisa de internet para baixar Gradle, plugins
e bibliotecas AndroidX/Maven. O Android SDK não é incluído no ZIP.

Se o download falhar, confira a conexão e tente novamente. No Windows, o script
usa PowerShell. Não apague gradle.properties nem os arquivos .gradle do projeto.

============================================================
3. PREPARAR O PHP E O MYSQL
============================================================
O app não se conecta diretamente ao MySQL. Ele chama os endpoints PHP, que consultam
e atualizam o banco gaspar_aesthetics. Não coloque credenciais de MySQL no aplicativo.

1) Dentro deste ZIP, abra USBWEBSERVER_ROOT e copie a pasta
   Gaspar_Aesthetics_Painel_Admin_COM_LOGIN diretamente para USBWebserver\root\.
   O caminho final deve terminar em:
   root\Gaspar_Aesthetics_Painel_Admin_COM_LOGIN\api_mobile.php
2) Inicie Apache e MySQL. O conexao.php da pasta pronta usa por padrão:
   Host localhost | Usuário root | Senha usbw | Banco gaspar_aesthetics.
   Se o phpMyAdmin estiver usando credenciais diferentes, ajuste conexao.php.
3) Não reimporte o SQL se o banco atual já contém os dados. O SQL atualizado enviado
   para este projeto também está em database/gaspar_aesthetics.sql.

TESTAR NO NAVEGADOR DO COMPUTADOR
A) http://localhost:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/verificar_banco.php
B) http://localhost:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/api_mobile.php?acao=sessao
   Deve retornar JSON com "ok":true ("logado":false se você ainda não entrou no painel).
C) Entre no painel pelo navegador (login.php) e depois abra:
   http://localhost:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/api_mobile.php?acao=bootstrap
   Deve retornar JSON com "ok":true e os dados. Sem login, retorna "Sessão expirada".
Se der 404, verifique o local da pasta, seu nome e a porta do Apache.
Consulte INSTALAR_USBWEBSERVER.txt para o passo a passo.

============================================================
4. ENDEREÇO DA API NO APLICATIVO
============================================================
EMULADOR ANDROID (servidor no mesmo computador):
http://10.0.2.2:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/

O endereço 10.0.2.2 é usado pelo emulador para acessar o computador que o executa.
Não use localhost no emulador, pois localhost aponta para o próprio Android virtual.

CELULAR FÍSICO:
- Computador e celular devem estar na mesma rede Wi-Fi.
- Descubra o IPv4 local do computador (por exemplo, 192.168.0.25).
- No app, toque na engrenagem no canto superior direito.
- Informe http://IP_DO_COMPUTADOR:8080/Gaspar_Aesthetics_Painel_Admin_COM_LOGIN/
- Libere Apache no firewall do computador, se necessário.

A URL deve apontar para a pasta que contém api_mobile.php e api_admin.php e terminar
com uma barra. O aplicativo salva o endereço localmente com Preferences DataStore.

============================================================
5. FUNCIONALIDADES E INTEGRAÇÃO
============================================================
VISÃO GERAL
- Total de clientes, produtos, itens em estoque e vendas.
- Cinco vendas mais recentes consultadas no MySQL.

PRODUTOS
- Lista e pesquisa por nome, marca ou categoria.
- Cadastro com nome, descrição, preço, estoque inicial, marca e categoria.
- Ajuste de quantidade em estoque.

CLIENTES
- Lista e pesquisa por nome ou CPF.
- Cadastro com nome, CPF, e-mail e aniversário opcional.

VENDAS
- Seleção de produto, quantidade, cliente opcional, vendedor opcional e pagamento.
- Verificação de estoque disponível antes de enviar a operação.
- Registro no PHP e atualização do estoque no banco.
- Histórico de vendas e valores calculados a partir de itemcompra.

LOGIN
- O app abre na tela de login. Use as mesmas credenciais do painel web:
  administrador (usuário admin ou luiz) ou um vendedor cadastrado na tabela Vendedor.
  Nos dados fictícios, os vendedores ana.silva, bruno.costa e carla.mendes usam 123456.
- O app lembra apenas o último usuário digitado; a senha nunca é salva no aparelho.
- O ícone de saída no topo encerra a sessão.
- Se a sessão PHP expirar, o app volta para o login com o aviso "Sessão expirada".
- Ao trocar o endereço do servidor na engrenagem, é preciso entrar novamente.

ENDPOINTS
POST api_mobile.php acao=login (usuario, senha)  -> abre a sessão PHP
POST api_mobile.php acao=logout                  -> encerra a sessão
GET  api_mobile.php?acao=sessao                  -> informa se há sessão ativa
GET  api_mobile.php?acao=bootstrap               -> dados (exige login)
POST api_admin.php com application/x-www-form-urlencoded:
- acao=cadProduto
- acao=cadCliente
- acao=registrarVenda
- acao=setEstoque

Os nomes dos campos seguem os utilizados pelo api_admin.php do painel original.
api_admin.php e api_mobile.php exigem a sessão aberta no login. Sem ela respondem
HTTP 401, e o app volta para a tela de login.

============================================================
6. ARQUITETURA E CRITÉRIOS DO TRABALHO
============================================================
- Kotlin + Jetpack Compose / Material 3 para a interface.
- Separação dos modelos, serviço/repositório HTTP, preferências e camada de UI.
- Retrofit + Gson para GET e POST form-urlencoded.
- Preferences DataStore para persistir a URL do servidor.
- Banco MySQL como persistência principal, acessado somente pelo PHP.
- Feedback tátil do Android ao concluir operações.
- Estados de carregamento, erro, lista vazia, atualização e sucesso.

Esta versão usa o login do painel COM LOGIN: o app envia usuário e senha para
api_mobile.php, o PHP abre a mesma sessão usada pelo painel web e o app reenvia o
cookie de sessão (PHPSESSID) em todas as chamadas. A regra de login fica em um só
lugar (função autenticarUsuario em funcoes.php), usada por login.php e pelo app.
A comunicação é HTTP sem criptografia: use apenas em rede local/de demonstração.
Antes de publicar o servidor, habilite HTTPS.

O projeto original não possui um campo de código de barras no cadastro de produto.
Por isso, a versão mobile não adiciona leitura de código de barras nem altera o modelo.

============================================================
7. SOLUÇÃO DE PROBLEMAS
============================================================
- Gradle Sync falhou: confira internet, Gradle JDK 17+, instale SDK Platform 35 e tente
  Sync Project with Gradle Files novamente.
- Login mostra "Usuário ou senha inválidos": use as mesmas credenciais que funcionam
  no login.php do painel pelo navegador.
- App volta sozinho para o login: a sessão PHP expirou; entre novamente.
- App abre, mas a API não conecta: teste a URL do endpoint no navegador do PC; confira
  Apache, MySQL, porta, nome da pasta e firewall.
- Funciona no emulador, mas não no celular: configure o IP IPv4 do computador na tela
  da engrenagem; não use 10.0.2.2 no aparelho físico.
- API mostra erro de banco: verifique importação do SQL, nome do banco e credenciais
  em conexao.php.
- Não há vendas no painel: o script de dados fictícios cadastra os produtos e clientes,
  mas não cria compras; registre uma venda para preencher o histórico.

OBSERVAÇÃO SOBRE TESTES
Este pacote foi revisado quanto à estrutura da raiz Gradle, integridade do ZIP, XMLs e
sintaxe dos arquivos PHP. Este ambiente não possui Android SDK nem acesso de rede para
baixar Gradle/dependências Android; por isso, não foi possível executar uma compilação
Android real nem abrir o app em emulador. A compilação final deve ser confirmada no
Android Studio do computador do grupo.
