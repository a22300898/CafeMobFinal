<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "conexion.php";

try {
    $contenido = file_get_contents("php://input");
    $datos = json_decode($contenido, true);

    if (!is_array($datos)) {
        http_response_code(400);
        echo json_encode(["estado" => false, "mensaje" => "JSON inválido"]);
        exit;
    }

    $nombre     = $datos['nombre'] ?? '';
    $correo     = $datos['correo'] ?? '';
    $numerotel  = $datos['numerotel'] ?? '';
    $costo      = $datos['costo'] ?? 0;
    $tipobebida = $datos['tipobebida'] ?? '';
    $llevar     = $datos['llevar'] ?? 0;
    $size       = $datos['size'] ?? '';
    $obser      = $datos['obser'] ?? '';
    $fechpe     = $datos['fechpe'] ?? '';
    $horape     = $datos['horape'] ?? '';

    $nombre_orig = $datos['nombre_orig'] ?? '';
    $fechpe_orig = $datos['fechpe_orig'] ?? '';
    $horape_orig = $datos['horape_orig'] ?? '';

    $sql = "UPDATE pedidos SET 
                nombre = ?, 
                correo = ?, 
                numerotel = ?, 
                costo = ?, 
                tipobebida = ?, 
                llevar = ?, 
                size = ?, 
                obser = ?, 
                fechpe = ?, 
                horape = ? 
            WHERE nombre = ? AND fechpe = ? AND horape = ?";

    $consulta = $conexion->prepare($sql);
    $consulta->execute([
        $nombre, $correo, $numerotel, $costo, $tipobebida,
        $llevar, $size, $obser, $fechpe, $horape,
        $nombre_orig, $fechpe_orig, $horape_orig
    ]);

    echo json_encode([
        "estado" => true,
        "mensaje" => "Pedido modificado correctamente"
    ]);

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "estado" => false,
        "mensaje" => "Error al modificar el pedido",
        "detalle" => $e->getMessage()
    ]);
}
?>