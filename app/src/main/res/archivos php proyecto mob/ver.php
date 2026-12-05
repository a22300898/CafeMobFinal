<?php
header("Content-Type: application/json; charset=UTF-8");
require_once "conexion.php";

try {
    $sql = "SELECT nombre, correo, numerotel, costo, tipobebida, llevar, size, obser, fechpe, horape FROM pedidos";
    $consulta = $conexion->prepare($sql);
    $consulta->execute();
    
    $resultados = $consulta->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "estado" => true,
        "pedidos" => $resultados
    ]);

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "estado" => false,
        "mensaje" => "Error al obtener los pedidos",
        "detalle" => $e->getMessage()
    ]);
}
?>