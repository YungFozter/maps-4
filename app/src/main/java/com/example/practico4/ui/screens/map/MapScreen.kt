package com.example.practico4.ui.screens.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practico4.data.model.LocationPoint
import com.example.practico4.viewmodel.MapViewModel
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline

@Composable
fun MapScreen(
    routeId: Int,
    viewModel: MapViewModel = viewModel()
) {
    val points = viewModel.points
    val isEditMode = viewModel.isEditMode
    val editingPointId = viewModel.editingPointId
    var selectedPoint by remember { mutableStateOf<LocationPoint?>(null) }
    var showOptionsDialog by remember { mutableStateOf(false) }
    var pendingLocation by remember { mutableStateOf<LatLng?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadPoints(routeId)
    }

    // Debug: Observar cambios de estado
    LaunchedEffect(isEditMode, editingPointId) {
        println("DEBUG MapScreen: Estado cambió - isEditMode=$isEditMode, editingPointId=$editingPointId")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            onMapClick = { latLng ->
                println("DEBUG MapScreen: onMapClick - isEditMode=$isEditMode, editingPointId=$editingPointId")
                if (isEditMode && editingPointId != null) {
                    // Modo edición: actualizar punto existente
                    println("DEBUG MapScreen: Llamando updatePoint con ID=$editingPointId")
                    viewModel.updatePoint(editingPointId, routeId, latLng.latitude, latLng.longitude)
                    pendingLocation = null
                } else {
                    // Modo normal: guardar ubicación pendiente
                    println("DEBUG MapScreen: Ubicación pendiente guardada")
                    pendingLocation = latLng
                }
            }
        ) {
            points.forEachIndexed { index, point ->
                Marker(
                    state = MarkerState(
                        position = LatLng(point.latitude, point.longitude)
                    ),
                    title = "Punto ${index + 1}",
                    onClick = {
                        if (!isEditMode) {
                            selectedPoint = point
                            showOptionsDialog = true
                        }
                        true
                    }
                )
            }

            // Marcador temporal para ubicación pendiente
            pendingLocation?.let { location ->
                Marker(
                    state = MarkerState(position = location),
                    title = "Nueva ubicación",
                    alpha = 0.6f
                )
            }

            Polyline(
                points = points.map { LatLng(it.latitude, it.longitude) }
            )
        }

        // Botón "Agregar Punto" cuando hay una ubicación pendiente
        if (pendingLocation != null && !isEditMode) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4A6FA5)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TextButton(
                        onClick = {
                            pendingLocation?.let { location ->
                                viewModel.addPoint(routeId, location.latitude, location.longitude)
                                pendingLocation = null
                            }
                        }
                    ) {
                        Text(
                            text = "✚ AGREGAR PUNTO",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = { pendingLocation = null }
                    ) {
                        Text(
                            text = "Cancelar",
                            color = Color.White,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Indicador visual de modo edición
        if (isEditMode) {
            Card(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4A6FA5)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Modo Edición",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Toca el mapa para la nueva ubicación",
                        fontSize = 13.sp,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    TextButton(
                        onClick = { viewModel.cancelEditMode() },
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            text = "Cancelar",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    // Diálogo de opciones (Editar o Eliminar)
    if (showOptionsDialog && selectedPoint != null) {
        PointOptionsDialog(
            pointIndex = points.indexOf(selectedPoint!!) + 1,
            onEdit = {
                viewModel.startEditMode(selectedPoint!!.id)
                showOptionsDialog = false
                selectedPoint = null
            },
            onDelete = {
                viewModel.deletePoint(selectedPoint!!.id, routeId)
                showOptionsDialog = false
                selectedPoint = null
            },
            onDismiss = {
                showOptionsDialog = false
                selectedPoint = null
            }
        )
    }
}

@Composable
private fun PointOptionsDialog(
    pointIndex: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Punto $pointIndex",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2C2C2C)
            )
        },
        text = {
            Text(
                text = "¿Qué deseas hacer con este punto?",
                fontSize = 14.sp,
                color = Color(0xFF666666)
            )
        },
        confirmButton = {
            TextButton(onClick = onEdit) {
                Text("Editar", color = Color(0xFF4A6FA5), fontSize = 14.sp)
            }
        },
        dismissButton = {
            Column {
                TextButton(onClick = onDelete) {
                    Text("Eliminar", color = Color(0xFFD32F2F), fontSize = 14.sp)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar", color = Color(0xFF888888), fontSize = 14.sp)
                }
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(12.dp)
    )
}
