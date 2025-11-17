package com.example.practico4.ui.screens.routes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practico4.data.model.Route
import com.example.practico4.viewmodel.RoutesViewModel

@Composable
fun RoutesScreen(
    username: String,
    onOpenRoute: (Route) -> Unit,
    viewModel: RoutesViewModel = viewModel()
) {

    var showEditDialog by remember { mutableStateOf(false) }
    var editingRoute by remember { mutableStateOf<Route?>(null) }
    var editedName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadRoutes(username)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F0)) // Fondo beige suave
            .padding(16.dp)
    ) {

        // Encabezado elegante
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Mis Rutas",
                fontSize = 28.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF2C2C2C),
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(4.dp))

            //Bienvenida al usuario
            Text(
                text = "Bienvenido, $username",
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                color = Color(0xFF666666)
            )
        }

        Divider(
            color = Color(0xFFD0D0C8),
            thickness = 1.dp,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Lista de rutas
        LazyColumn(
            Modifier
                .weight(1f)
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.routes) { route ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenRoute(route) },
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 4.dp
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Icono y nombre de la ruta
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "📍",
                                fontSize = 20.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Text(
                                text = route.name,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF2C2C2C)
                            )
                        }

                        // Botones de acción en el borde derecho (vertical)
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Editar",
                                fontSize = 13.sp,
                                color = Color(0xFF4A6FA5),
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier.clickable {
                                    editingRoute = route
                                    editedName = route.name
                                    showEditDialog = true
                                }
                            )

                            Text(
                                text = "Eliminar",
                                fontSize = 13.sp,
                                color = Color(0xFFD32F2F),
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier.clickable {
                                    viewModel.deleteRoute(route.id, username)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Botón Crear Ruta abajo con estilo clásico
        Button(
            onClick = { viewModel.createRoute("Nueva ruta", username) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4A6FA5) // Azul más suave y clásico
            ),
            shape = RoundedCornerShape(12.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp,
                pressedElevation = 4.dp
            )
        ) {
            Text(
                text = "✚  Crear Nueva Ruta",
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                letterSpacing = 0.3.sp,
                color = Color.White
            )
        }
    }

    // Diálogo de edición
    if (showEditDialog && editingRoute != null) {
        EditRouteDialog(
            routeName = editedName,
            onNameChange = { editedName = it },
            onDismiss = {
                showEditDialog = false
                editingRoute = null
            },
            onConfirm = {
                editingRoute?.let { route ->
                    viewModel.updateRoute(route.id, editedName, username)
                }
                showEditDialog = false
                editingRoute = null
            }
        )
    }
}

@Composable
private fun EditRouteDialog(
    routeName: String,
    onNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Editar ruta",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2C2C2C)
            )
        },
        text = {
            // Caja de texto simple
            BasicTextField(
                value = routeName,
                onValueChange = onNameChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.Black,
                    fontSize = 16.sp
                ),
                decorationBox = { innerTextField ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFD0D0C8), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            innerTextField()
                        }
                    }
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Guardar",
                    color = Color(0xFF4A6FA5),
                    fontSize = 14.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = Color(0xFF888888),
                    fontSize = 14.sp
                )
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}
