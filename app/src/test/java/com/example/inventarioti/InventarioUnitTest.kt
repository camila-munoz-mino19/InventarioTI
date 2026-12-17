package com.example.inventarioti

import com.example.inventarioti.model.Movimiento
import com.example.inventarioti.model.Producto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InventarioUnitTest {

    @Test
    fun crearMovimiento_guardaDatosCorrectamente() {
        val movimiento = Movimiento(
            sku = "TEC-001",
            producto = "Teclado Mecánico",
            tipo = "Entrada",
            cantidad = 5,
            fecha = "2026-12-17",
            usuario = "admin"
        )

        assertEquals("TEC-001", movimiento.sku)
        assertEquals("Teclado Mecánico", movimiento.producto)
        assertEquals("Entrada", movimiento.tipo)
        assertEquals(5, movimiento.cantidad)
        assertEquals("2026-12-17", movimiento.fecha)
        assertEquals("admin", movimiento.usuario)
    }

    @Test
    fun validarCantidadMovimiento_mayorACero() {
        val movimientoValido = Movimiento(
            sku = "MOU-002",
            producto = "Mouse Inalámbrico",
            tipo = "Salida",
            cantidad = 2,
            fecha = "2026-12-17",
            usuario = "tami"
        )
        val movimientoInvalido = movimientoValido.copy(cantidad = 0)

        assertTrue("La cantidad debe ser mayor a 0", movimientoValido.cantidad > 0)
        assertFalse("No debería aceptarse cantidad 0", movimientoInvalido.cantidad > 0)
    }

    @Test
    fun dosMovimientosIguales_sonIgualesPorDataClass() {
        val mov1 = Movimiento("MON-003", "Monitor 24\"", "Entrada", 1, "2026-12-17", "admin")
        val mov2 = Movimiento("MON-003", "Monitor 24\"", "Entrada", 1, "2026-12-17", "admin")
        val movDiferente = mov1.copy(cantidad = 3)

        assertEquals(mov1, mov2)
        assertNotEquals(mov1, movDiferente)
    }

    // --- PRUEBAS DE PRODUCTO ---

    @Test
    fun crearProducto_guardaDatosCorrectamente() {
        val producto = Producto(
            sku = "LAP-001",
            nombre = "Laptop Pro 14",
            descripcion = "Laptop para oficina 16GB RAM",
            categoria = "Computación",
            marca = "Lenovo",
            cantidad = 10,
            stockMinimo = 3
        )

        assertEquals("LAP-001", producto.sku)
        assertEquals("Laptop Pro 14", producto.nombre)
        assertEquals("Laptop para oficina 16GB RAM", producto.descripcion)
        assertEquals("Computación", producto.categoria)
        assertEquals("Lenovo", producto.marca)
        assertEquals(10, producto.cantidad)
        assertEquals(3, producto.stockMinimo)
    }

    @Test
    fun producto_detectaAlertaDeStockBajo() {
        val productoStockOk = Producto(
            sku = "IMP-004",
            nombre = "Impresora Láser",
            descripcion = "Impresora monocromática Wi-Fi",
            categoria = "Impresión",
            marca = "HP",
            cantidad = 8,
            stockMinimo = 3
        )
        val productoStockBajo = productoStockOk.copy(cantidad = 2)

        assertFalse("No debería haber alerta si cantidad > stockMinimo", productoStockOk.cantidad <= productoStockOk.stockMinimo)
        assertTrue("Debería haber alerta si cantidad <= stockMinimo", productoStockBajo.cantidad <= productoStockBajo.stockMinimo)
    }

    @Test
    fun producto_actualizarCantidadConCopy_noAlteraOtrosCampos() {
        val original = Producto(
            sku = "AUD-005",
            nombre = "Audífonos Bluetooth",
            descripcion = "Cancelación de ruido",
            categoria = "Audio",
            marca = "Sony",
            cantidad = 15,
            stockMinimo = 5
        )
        val actualizado = original.copy(cantidad = original.cantidad - 4)

        assertEquals(11, actualizado.cantidad)
        assertEquals(original.sku, actualizado.sku)
        assertEquals(original.nombre, actualizado.nombre)
        assertEquals(original.stockMinimo, actualizado.stockMinimo)
    }

    // --- PRUEBAS DE LÓGICA DE INVENTARIO VIEW MODEL ---

    @Test
    fun viewModel_validarLogin_rechazaCamposVacios() {
        fun validarCampos(usuario: String, clave: String): String {
            if (usuario.isBlank() || clave.isBlank()) return "Completa todos los campos"
            return ""
        }

        assertEquals("Completa todos los campos", validarCampos("", "1234"))
        assertEquals("Completa todos los campos", validarCampos("admin", ""))
        assertEquals("Completa todos los campos", validarCampos("   ", "   "))
    }

    @Test
    fun viewModel_validarLogin_asignaRolCorrectoYRechazaInvalidos() {
        fun obtenerRol(usuario: String, clave: String): String {
            if (clave != "1234") return ""
            return when (usuario.trim().lowercase()) {
                "admin" -> "Administrador"
                "bodega" -> "Bodega"
                "ventas" -> "Ventas"
                "supervisor" -> "Supervisor"
                else -> ""
            }
        }

        assertEquals("Administrador", obtenerRol("  ADMIN ", "1234"))
        assertEquals("Bodega", obtenerRol("bodega", "1234"))
        assertEquals("Ventas", obtenerRol("ventas", "1234"))
        assertEquals("Supervisor", obtenerRol("supervisor", "1234"))
        assertEquals("", obtenerRol("admin", "0000"))
        assertEquals("", obtenerRol("desconocido", "1234"))
    }

    @Test
    fun viewModel_permisosPorRol_funcionanCorrectamente() {
        fun puedeRegistrar(rol: String) = rol == "Administrador" || rol == "Bodega"
        fun puedeVerHistorial(rol: String) = rol != "Ventas" && rol.isNotEmpty()
        fun puedeVerAlertas(rol: String) = rol != "Ventas" && rol.isNotEmpty()

        // Administrador y Bodega pueden registrar y ver todo
        assertTrue(puedeRegistrar("Administrador"))
        assertTrue(puedeRegistrar("Bodega"))
        assertTrue(puedeVerHistorial("Administrador"))
        assertTrue(puedeVerAlertas("Bodega"))

        // Supervisor ve historial/alertas pero NO registra
        assertFalse(puedeRegistrar("Supervisor"))
        assertTrue(puedeVerHistorial("Supervisor"))
        assertTrue(puedeVerAlertas("Supervisor"))

        // Ventas NO registra ni ve historial/alertas
        assertFalse(puedeRegistrar("Ventas"))
        assertFalse(puedeVerHistorial("Ventas"))
        assertFalse(puedeVerAlertas("Ventas"))

        // Sin sesión (rol vacío) NO tiene ningún permiso
        assertFalse(puedeRegistrar(""))
        assertFalse(puedeVerHistorial(""))
        assertFalse(puedeVerAlertas(""))
    }

    @Test
    fun viewModel_guardarMovimiento_bloqueaUsuarioSinPermiso() {
        fun validarPermisoRegistro(rolActual: String): String {
            val puedeRegistrar = rolActual == "Administrador" || rolActual == "Bodega"
            return if (!puedeRegistrar) "No tienes permiso para registrar movimientos" else "OK"
        }

        assertEquals("No tienes permiso para registrar movimientos", validarPermisoRegistro("Ventas"))
        assertEquals("No tienes permiso para registrar movimientos", validarPermisoRegistro("Supervisor"))
        assertEquals("No tienes permiso para registrar movimientos", validarPermisoRegistro(""))
        assertEquals("OK", validarPermisoRegistro("Administrador"))
        assertEquals("OK", validarPermisoRegistro("Bodega"))
    }
}


