<?php
// Define o fuso horario para evitar warnings em date() e strtotime() no USBWebserver.
date_default_timezone_set('America/Sao_Paulo');

define('DB_HOST', 'localhost');
define('DB_USER', 'root');
define('DB_PASS', 'usbw');
define('DB_NAME', 'gaspar_aesthetics');

// Evita que o mysqli lance exceção (padrão do PHP 8.1+) antes da mensagem abaixo.
mysqli_report(MYSQLI_REPORT_OFF);

$conn = @new mysqli(DB_HOST, DB_USER, DB_PASS, DB_NAME);

if ($conn->connect_error) {
    $mensagem = 'Erro de conexão com o banco: ' . $conn->connect_error .
        '. Confira se o MySQL do USBWebserver está iniciado e se os dados em conexao.php estão corretos.';

    // O aplicativo mobile e o painel (via fetch) precisam receber JSON para mostrar a mensagem.
    $scriptAtual = isset($_SERVER['SCRIPT_NAME']) ? basename($_SERVER['SCRIPT_NAME']) : '';
    if ($scriptAtual === 'api_mobile.php' || $scriptAtual === 'api_admin.php') {
        http_response_code(500);
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode(array('ok' => false, 'erro' => $mensagem), JSON_UNESCAPED_UNICODE);
        exit;
    }

    die("<div style='color:red; padding:20px; font-family:sans-serif;'>" .
        htmlspecialchars($mensagem, ENT_QUOTES, 'UTF-8') . "</div>");
}

$conn->set_charset("utf8mb4");
?>
