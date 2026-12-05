data class datos(
    val nombre: String,
    val correo: String,
    val numerotel: String,
    val costo: Double,
    val tipobebida: String,
    val llevar: Boolean = false,
    val size: String,
    val obser: String,
    val fechpe: String,
    val horape: String
)
{
    var marcado: Boolean = false
}
