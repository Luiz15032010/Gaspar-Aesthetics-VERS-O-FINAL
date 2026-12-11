<?php
session_start();
include 'conexao.php';
include 'funcoes.php';

// Se já estiver logado, vai direto para o painel
if (isset($_SESSION['admin_logado']) && $_SESSION['admin_logado'] === true) {
    header('Location: TelaAdmin.php');
    exit;
}

$erro = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $usuario = isset($_POST['usuario']) ? trim($_POST['usuario']) : '';
    $senha = isset($_POST['senha']) ? $_POST['senha'] : '';

    // A regra de login fica em funcoes.php (autenticarUsuario) e é a mesma usada pelo app mobile.
    $nomeLogado = autenticarUsuario($conn, $usuario, $senha);
    if ($nomeLogado !== null) {
        session_regenerate_id(true);
        $_SESSION['admin_logado'] = true;
        $_SESSION['admin_nome'] = $nomeLogado;
        header('Location: TelaAdmin.php');
        exit;
    }

    $erro = 'Usuário ou senha inválidos. Tente novamente.';
}
?>
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gaspar Aesthetics - Acesso ao Painel</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;700&family=Poppins:wght@300;400;500;600&display=swap" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Poppins', sans-serif;
            background: linear-gradient(135deg, #fdf6f0 0%, #f8e8e0 100%);
            color: #2c2c2c;
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            justify-content: space-between;
        }

        /* ---------- HEADER ---------- */
        header {
            background: rgba(255, 255, 255, 0.95);
            backdrop-filter: blur(10px);
            padding: 1rem 5%;
            box-shadow: 0 2px 20px rgba(0,0,0,0.08);
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .logo {
            font-family: 'Playfair Display', serif;
            font-size: 1.8rem;
            font-weight: 700;
            color: #c9a87c;
            letter-spacing: 1px;
            text-decoration: none;
        }

        .badge-admin {
            font-size: 0.78rem;
            letter-spacing: 2px;
            text-transform: uppercase;
            color: #6f6862;
            font-weight: 600;
            background: #fdf6f0;
            padding: 0.45rem 1rem;
            border-radius: 50px;
            border: 1px solid #eae0d5;
        }

        /* ---------- CONTAINER PRINCIPAL ---------- */
        .auth-container {
            max-width: 450px;
            width: 90%;
            margin: 3rem auto;
            background: #ffffff;
            border-radius: 24px;
            box-shadow: 0 15px 35px rgba(0,0,0,0.08);
            padding: 2.5rem 2rem;
            text-align: center;
        }

        .auth-header h2 {
            font-family: 'Playfair Display', serif;
            font-size: 2.2rem;
            color: #c9a87c;
            margin-bottom: 0.5rem;
        }

        .auth-header p {
            font-size: 0.95rem;
            color: #777;
            margin-bottom: 1.8rem;
        }

        /* ---------- ALERTA DE ERRO ---------- */
        .alert-erro {
            background: #fff0f0;
            border: 1px solid #e5aaaa;
            color: #842020;
            padding: 0.75rem 1rem;
            border-radius: 12px;
            font-size: 0.88rem;
            margin-bottom: 1.2rem;
            text-align: left;
        }

        /* ---------- FORMULÁRIO ---------- */
        .auth-form {
            display: flex;
            flex-direction: column;
            gap: 1.2rem;
            text-align: left;
        }

        .form-group {
            display: flex;
            flex-direction: column;
            gap: 0.4rem;
        }

        .form-group label {
            font-size: 0.88rem;
            font-weight: 500;
            color: #444;
        }

        .form-group input {
            padding: 0.85rem 1.2rem;
            border: 1.5px solid #eae0d5;
            border-radius: 12px;
            font-family: 'Poppins', sans-serif;
            font-size: 0.95rem;
            outline: none;
            background: #faf7f5;
            transition: all 0.3s ease;
        }

        .form-group input:focus {
            border-color: #c9a87c;
            background: #ffffff;
            box-shadow: 0 0 0 3px rgba(201, 168, 124, 0.15);
        }

        .form-options {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 0.85rem;
        }

        .remember-me {
            display: flex;
            align-items: center;
            gap: 0.4rem;
            color: #666;
            cursor: pointer;
        }

        .remember-me input[type="checkbox"] {
            accent-color: #c9a87c;
        }

        .forgot-pass {
            color: #c9a87c;
            text-decoration: none;
            font-weight: 500;
            transition: opacity 0.2s;
        }

        .forgot-pass:hover {
            opacity: 0.8;
        }

        .btn-submit {
            background: #c9a87c;
            color: white;
            border: none;
            padding: 0.9rem;
            border-radius: 50px;
            font-family: 'Poppins', sans-serif;
            font-size: 1rem;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s ease;
            margin-top: 0.5rem;
        }

        .btn-submit:hover {
            background: #b8956a;
            transform: translateY(-2px);
            box-shadow: 0 8px 22px rgba(201, 168, 124, 0.45);
        }

        /* ---------- TOAST ---------- */
        .toast {
            position: fixed;
            bottom: 28px;
            left: 50%;
            transform: translateX(-50%) translateY(120px);
            background: #2c2c2c;
            color: #fff;
            padding: 0.85rem 1.7rem;
            border-radius: 50px;
            font-size: 0.9rem;
            opacity: 0;
            visibility: hidden;
            transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
            z-index: 1300;
            box-shadow: 0 10px 30px rgba(0,0,0,0.25);
            max-width: 90vw;
            text-align: center;
        }

        .toast.show {
            transform: translateX(-50%) translateY(0);
            opacity: 1;
            visibility: visible;
        }

        /* ---------- FOOTER ---------- */
        footer {
            background: #2c2c2c;
            color: white;
            text-align: center;
            padding: 1.5rem;
            margin-top: auto;
        }

        footer p {
            opacity: 0.8;
            font-size: 0.9rem;
        }

        @media (max-width: 480px) {
            .auth-container {
                padding: 2rem 1.3rem;
                margin: 2rem auto;
            }
        }
    </style>
</head>
<body>

    <header>
        <a href="login.php" class="logo">Gaspar Aesthetics</a>
        <span class="badge-admin">Painel Administrativo</span>
    </header>

    <main class="auth-container">
        <div class="auth-header">
            <h2>Bem-vindo(a)</h2>
            <p>Acesse o painel administrativo do sistema</p>
        </div>

        <?php if ($erro !== ''): ?>
            <div class="alert-erro"><?php echo htmlspecialchars($erro, ENT_QUOTES, 'UTF-8'); ?></div>
        <?php endif; ?>

        <form class="auth-form" method="POST" action="login.php">
            <div class="form-group">
                <label for="loginUsuario">Usuário ou Login</label>
                <input type="text" id="loginUsuario" name="usuario" placeholder="Digite seu login" required autofocus>
            </div>
            
            <div class="form-group">
                <label for="loginPassword">Senha</label>
                <input type="password" id="loginPassword" name="senha" placeholder="••••••••" required>
            </div>

            <div class="form-options">
                <label class="remember-me">
                    <input type="checkbox" name="lembrar"> Lembrar de mim
                </label>
                <a href="#" class="forgot-pass" id="forgotPassBtn">Esqueceu a senha?</a>
            </div>

            <button type="submit" class="btn-submit">Entrar no Painel</button>
        </form>
    </main>

    <footer>
        <p>&copy; 2026 Gaspar Aesthetics. Todos os direitos reservados.</p>
    </footer>

    <div class="toast" id="toast"></div>

    <script>
        const toastEl = document.getElementById('toast');
        let toastTimer;

        function showToast(mensagem) {
            toastEl.textContent = mensagem;
            toastEl.classList.add('show');
            clearTimeout(toastTimer);
            toastTimer = setTimeout(() => toastEl.classList.remove('show'), 3200);
        }

        document.getElementById('forgotPassBtn').addEventListener('click', (e) => {
            e.preventDefault();
            showToast('Entre em contato com o administrador do sistema para redefinir sua senha.');
        });
    </script>
</body>
</html>
