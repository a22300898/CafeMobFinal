<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "conexion.php";

try {
    $contenido = file_get_contents("php://input");
    $datos = json_decode($contenido, true);

    if (!is_array($datos) || !isset($datos['eliminar'])) {
        http_response_code(400);
        echo json_encode(["estado" => false, "mensaje" => "Datos inválidos"]);
        exit;
    }

    $sql = "DELETE FROM pedidos WHERE nombre = ? AND fechpe = ? AND horape = ?";
    $consulta = $conexion->prepare($sql);

    foreach ($datos['eliminar'] as $item) {
        $consulta->execute([
            $item['nombre'] ?? '',
            $item['fechpe'] ?? '',
            $item['horape'] ?? ''
        ]);
    }

    echo json_encode([
        "estado" => true,
        "mensaje" => "Pedidos eliminados correctamente"
    ]);

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "estado" => false,
        "mensaje" => "Error al eliminar",
        "detalle" => $e->getMessage()
    ]);
}
?>