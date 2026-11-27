package com.universidadsanmateo.ecodog.data

object Catalogo {
    const val CASAS = "Casas para perro"
    const val ECO = "Productos ecológicos"

    val categorias = listOf(CASAS, ECO)

    // Los precios de las casas son de ejemplo
    val productos = listOf(
        Producto(101, "Casa pequeña", "Madera plástica reciclada, para perros hasta 10 kg", 90000, CASAS),
        Producto(102, "Casa mediana", "Madera plástica reciclada, para perros de 10 a 25 kg", 140000, CASAS),
        Producto(103, "Casa grande", "Madera plástica reciclada, para perros de más de 25 kg", 210000, CASAS),
        Producto(1, "Bolsas biodegradables x50", "Resistentes, compostables, 60 L", 18000, ECO),
        Producto(2, "Caneca de reciclaje 3 en 1", "Papel, plástico y orgánicos", 85000, ECO),
        Producto(3, "Compostera doméstica", "Convierte tus residuos en abono", 120000, ECO),
        Producto(4, "Kit guantes y tapabocas", "Para manejo seguro de residuos", 25000, ECO),
        Producto(5, "Recolección mensual", "4 visitas al mes a tu hogar", 60000, ECO),
        Producto(6, "Bolsa reutilizable de tela", "Algodón orgánico", 12000, ECO)
    )

    fun porId(id: Int): Producto? = productos.find { it.id == id }
}
