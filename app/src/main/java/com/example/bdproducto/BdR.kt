package com.example.bdproducto


import android.content.ContentValues
import android.content.Context

data class Product(
    val id: Int = 0,
    val nombre: String,
    val precio: Double,
    val descripcion: String
)

class BdR(context: Context) {
    private val dbHelper = ProductDatabaseHelper(context)

    fun insertarProducto(producto: Product) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("nombre", producto.nombre)
            put("precio", producto.precio)
            put("descripcion", producto.descripcion)
        }
        db.insert("productos", null, values)
        db.close()
    }

    fun obtenerProductos(): List<Product> {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM productos", null)
        val productos = mutableListOf<Product>()

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
            val precio = cursor.getDouble(cursor.getColumnIndexOrThrow("precio"))
            val descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
            productos.add(Product(id, nombre, precio, descripcion))
        }

        cursor.close()
        db.close()
        return productos
    }
}