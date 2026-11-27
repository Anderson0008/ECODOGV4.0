package com.universidadsanmateo.ecodog.data

import android.content.Context
import androidx.core.content.edit
import com.universidadsanmateo.ecodog.data.local.EcodogDao
import com.universidadsanmateo.ecodog.data.local.Usuario
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Acceso a datos. Usuarios, pedidos y donaciones van en Room (SQLite);
 * la sesión y el carrito, en SharedPreferences.
 */
class Repositorio(context: Context, val dao: EcodogDao) {

    private val prefs = context.getSharedPreferences("EcoPrefs", Context.MODE_PRIVATE)

    var usuarioId: Long
        get() = prefs.getLong("usuarioId", SIN_SESION)
        set(valor) = prefs.edit { putLong("usuarioId", valor) }

    /** Devuelve false si el correo ya existe. La contraseña no se guarda en texto plano. */
    suspend fun registrar(nombre: String, correo: String, telefono: String, clave: String): Boolean {
        val correoNormal = correo.trim().lowercase()
        if (dao.usuarioPorCorreo(correoNormal) != null) return false
        val sal = ByteArray(16).also { SecureRandom().nextBytes(it) }.aHex()
        dao.insertarUsuario(
            Usuario(
                nombre = nombre.trim(), correo = correoNormal, telefono = telefono,
                sal = sal, hash = huella(clave, sal)
            )
        )
        return true
    }

    suspend fun ingresar(correo: String, clave: String): Boolean {
        val usuario = dao.usuarioPorCorreo(correo.trim().lowercase()) ?: return false
        if (huella(clave, usuario.sal) != usuario.hash) return false
        usuarioId = usuario.id
        return true
    }

    private fun huella(clave: String, sal: String): String =
        MessageDigest.getInstance("SHA-256").digest((sal + clave).toByteArray()).aHex()

    private fun ByteArray.aHex(): String = joinToString("") { "%02x".format(it) }

    // El carrito es de cada usuario
    fun leerCarrito(): List<ItemCarrito> {
        val arreglo = JSONArray(prefs.getString("carrito_$usuarioId", "[]"))
        return (0 until arreglo.length()).mapNotNull { i ->
            val o = arreglo.getJSONObject(i)
            Catalogo.porId(o.getInt("id"))?.let { ItemCarrito(it, o.getInt("cantidad")) }
        }
    }

    fun guardarCarrito(items: List<ItemCarrito>) {
        val arreglo = JSONArray()
        items.forEach { arreglo.put(JSONObject().put("id", it.producto.id).put("cantidad", it.cantidad)) }
        prefs.edit { putString("carrito_$usuarioId", arreglo.toString()) }
    }

    companion object {
        const val SIN_SESION = -1L
    }
}
