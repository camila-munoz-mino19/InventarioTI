
package com.example.inventarioti.screens

import android.os.Handler
import android.os.Looper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.inventarioti.data.ApiProductos
import com.example.inventarioti.data.ProductoApi
import com.example.inventarioti.ui.theme.BordeLavanda
import com.example.inventarioti.ui.theme.FondoClaro
import com.example.inventarioti.ui.theme.Lavanda
import com.example.inventarioti.ui.theme.LavandaSuave
import com.example.inventarioti.ui.theme.MoradoBoton
import com.example.inventarioti.ui.theme.MoradoPrincipal
import com.example.inventarioti.ui.theme.TextoMorado
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.URL

@Composable
fun PantallaApiProductos(onVolver: () -> Unit) {

    var clave by remember {
        mutableStateOf("")
    }

    var productos by remember {
        mutableStateOf<List<ProductoApi>>(emptyList())
    }

    var mensaje by remember {
        mutableStateOf("Selecciona una API para consultar productos")
    }

    var cargando by remember {
        mutableStateOf(false)
    }

    var origen by remember {
        mutableStateOf("")
    }

    BackHandler {
        onVolver()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoClaro)
            .padding(16.dp)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Consulta de productos",
                style = MaterialTheme.typography.headlineSmall,
                color = MoradoPrincipal
            )

            Text(
                text = "Consulta productos desde AWS o una API externa",
                style = MaterialTheme.typography.bodyMedium,
                color = TextoMorado
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LavandaSuave
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Nuestra API de AWS",
                        style = MaterialTheme.typography.titleMedium,
                        color = MoradoPrincipal
                    )

                    Text(
                        text = "Consulta los productos almacenados en DynamoDB.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoMorado
                    )

                    OutlinedTextField(
                        value = clave,
                        onValueChange = {
                            clave = it
                        },
                        label = {
                            Text("Clave de acceso AWS")
                        },
                        placeholder = {
                            Text("Ingresa tu clave")
                        },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MoradoPrincipal,
                            focusedLabelColor = MoradoPrincipal
                        )
                    )

                    Button(
                        onClick = {

                            if (clave.isBlank()) {

                                productos = emptyList()
                                mensaje = "Debes ingresar la clave de AWS"

                            } else {

                                cargando = true
                                productos = emptyList()
                                origen = "AWS"
                                mensaje = "Consultando productos AWS..."

                                ApiProductos.consultarProductos(
                                    clave = clave
                                ) { lista, error ->

                                    cargando = false

                                    productos = if (error == null) {
                                        lista
                                    } else {
                                        emptyList()
                                    }

                                    mensaje = when {

                                        error != null -> error

                                        lista.isEmpty() ->
                                            "No hay productos en AWS"

                                        else ->
                                            "Productos encontrados en AWS: ${lista.size}"
                                    }
                                }
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoradoBoton,
                            contentColor = Color.White
                        )
                    ) {

                        Text(
                            text = if (cargando && origen == "AWS") {
                                "Consultando AWS..."
                            } else {
                                "Consultar productos AWS"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LavandaSuave
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "API externa DummyJSON",
                        style = MaterialTheme.typography.titleMedium,
                        color = MoradoPrincipal
                    )

                    Text(
                        text = "Consulta productos desde una API pública sin contraseña. Estos datos no modifican nuestro inventario.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextoMorado
                    )

                    Button(
                        onClick = {

                            cargando = true
                            productos = emptyList()
                            origen = "DummyJSON"
                            mensaje = "Consultando API externa..."

                            consultarProductosExternos { lista, error ->

                                cargando = false

                                productos = if (error == null) {
                                    lista
                                } else {
                                    emptyList()
                                }

                                mensaje = when {

                                    error != null -> error

                                    lista.isEmpty() ->
                                        "La API externa no devolvió productos"

                                    else ->
                                        "Productos externos encontrados: ${lista.size}"
                                }
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MoradoBoton,
                            contentColor = Color.White
                        )
                    ) {

                        Text(
                            text = if (cargando && origen == "DummyJSON") {
                                "Consultando API externa..."
                            } else {
                                "Consultar API externa"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            if (cargando) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {

                    CircularProgressIndicator(
                        color = MoradoBoton
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Lavanda
                )
            ) {

                Text(
                    text = mensaje,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoMorado
                )
            }

            if (productos.isNotEmpty()) {

                Text(
                    text = if (origen == "AWS") {
                        "Productos desde AWS"
                    } else {
                        "Productos desde DummyJSON"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MoradoPrincipal
                )
            }

            productos.forEach { producto ->

                TarjetaProductoApi(producto)
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BordeLavanda),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Lavanda,
                contentColor = MoradoPrincipal
            )
        ) {

            Text(
                text = "Volver al menú",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

private fun consultarProductosExternos(
    onResultado: (List<ProductoApi>, String?) -> Unit
) {

    Thread {

        var conexion: HttpURLConnection? = null

        val manejador = Handler(
            Looper.getMainLooper()
        )

        try {

            conexion = URL(
                "https://dummyjson.com/products?limit=6"
            ).openConnection() as HttpURLConnection

            conexion.requestMethod = "GET"
            conexion.connectTimeout = 10000
            conexion.readTimeout = 10000

            conexion.setRequestProperty(
                "Accept",
                "application/json"
            )

            val codigo = conexion.responseCode

            if (codigo != 200) {

                throw Exception(
                    "La API respondió con error $codigo"
                )
            }

            val respuesta = conexion.inputStream
                .bufferedReader()
                .use {
                    it.readText()
                }

            val datos = JSONObject(respuesta)

            val lista = datos.getJSONArray("products")

            val productos = mutableListOf<ProductoApi>()

            for (i in 0 until lista.length()) {

                val producto = lista.getJSONObject(i)

                productos.add(
                    ProductoApi(
                        nombre = producto.getString("title"),
                        stock = producto.getInt("stock")
                    )
                )
            }

            manejador.post {

                onResultado(productos, null)
            }

        } catch (e: UnknownHostException) {

            manejador.post {

                onResultado(
                    emptyList(),
                    "Sin conexión a internet. Comprueba tu conexión"
                )
            }

        } catch (e: SocketTimeoutException) {

            manejador.post {

                onResultado(
                    emptyList(),
                    "La API externa tardó demasiado en responder"
                )
            }

        } catch (e: Exception) {

            manejador.post {

                onResultado(
                    emptyList(),
                    "No se pudo consultar la API externa"
                )
            }

        } finally {

            conexion?.disconnect()
        }

    }.start()
}

@Composable
fun TarjetaProductoApi(producto: ProductoApi) {

    var mostrar by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(Unit) {
        mostrar = true
    }

    AnimatedVisibility(
        visible = mostrar,
        enter = fadeIn(
            animationSpec = tween(450)
        ) + slideInVertically(
            initialOffsetY = { it / 6 },
            animationSpec = tween(450)
        )
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    color = MoradoPrincipal
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                HorizontalDivider(
                    color = BordeLavanda
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = LavandaSuave
                    )
                ) {

                    Text(
                        text = "Stock disponible: ${producto.stock}",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MoradoPrincipal
                    )
                }
            }
        }
    }
}
