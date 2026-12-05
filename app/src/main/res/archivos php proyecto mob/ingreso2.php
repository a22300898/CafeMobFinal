<?php


header("Content-Type: application/json; charset=UTF-8");

require_once "conexion.php";

$contenido = file_get_contents("php://input");



$datos = json_decode($contenido, true);


if ($datos === null) {
    http_response_code(400);

    echo json_encode([
        "error" => "No se pudo interpretar el JSON"
    ]);

    exit;
}


$usuario = $datos['usr'] ?? '';
$password = $datos['pass'] ?? '';

$sql = "SELECT id, user, password
        FROM cuenta
        WHERE user = ?";

$consulta = $conexion->prepare($sql);
$consulta->execute([$usuario]);

$resultado = $consulta->fetch(PDO::FETCH_ASSOC);


if ($resultado && $password == $resultado['password']) {
    echo json_encode([
        "usr" => (int)$resultado['id'],
        "mensaje" => "Inicio de sesión correcto"
    ]);

} else {

    echo json_encode([
        "usr" => -1,
        "mensaje" => "Usuario o contraseña incorrectos"
    ]);
}

?>