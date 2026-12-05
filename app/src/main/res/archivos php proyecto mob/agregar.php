<?php

header("Content-Type: application/json; charset=UTF-8");

require_once "conexion.php";

try {
    $contenido = file_get_contents("php://input");
    $datos = json_decode($contenido, true);

    // Comprobar que el JSON sea válido
    if (!is_array($datos)) {
        http_response_code(400);
        echo json_encode([
            "estado" => false,
            "mensaje" => "No se recibió un JSON válido"
        ]);
        exit;
    }

    // Recibir datos según los nuevos campos
    $nombre     = $datos['nombre'] ?? '';
    $correo     = $datos['correo'] ?? '';
    $numerotel  = $datos['numerotel'] ?? '';
    $costo      = $datos['costo'] ?? 0;
    $tipobebida = $datos['tipobebida'] ?? '';
    $llevar     = $datos['llevar'] ?? 0; // tinyint(1): 1 para true, 0 para false
    $size       = $datos['size'] ?? '';
    $obser      = $datos['obser'] ?? '';
    $fechpe     = $datos['fechpe'] ?? '';
    $horape     = $datos['horape'] ?? '';

    // Consulta SQL adaptada (cambia 'nombre_de_tu_tabla' por el nombre real)
    $sql = "INSERT INTO pedidos
    (
        nombre,
        correo,
        numerotel,
        costo,
        tipobebida,
        llevar,
        size,
        obser,
        fechpe,
        horape
    )
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    $consulta = $conexion->prepare($sql);

    $consulta->execute([
        $nombre,
        $correo,
        $numerotel,
        $costo,
        $tipobebida,
        $llevar,
        $size,
        $obser,
        $fechpe,
        $horape
    ]);

    $id = $conexion->lastInsertId();

    // Respuesta para Android
    echo json_encode([
        "estado" => true,
        "mensaje" => "Pedido agregado correctamente",
        "id" => $id
    ]);

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "estado" => false,
        "mensaje" => "Error al registrar el pedido",
        "detalle" => $e->getMessage()
    ]);
}
?>
