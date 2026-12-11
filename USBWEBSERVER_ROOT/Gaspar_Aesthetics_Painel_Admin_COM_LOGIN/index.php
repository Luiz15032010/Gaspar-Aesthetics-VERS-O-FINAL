<?php
session_start();
if (isset($_SESSION['admin_logado']) && $_SESSION['admin_logado'] === true) {
    header('Location: TelaAdmin.php');
} else {
    header('Location: login.php');
}
exit;
?>
