package com.example.practico4.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practico4.data.model.LocationPoint
import com.example.practico4.data.repository.RoutesRepository
import kotlinx.coroutines.launch

class MapViewModel(
    private val repository: RoutesRepository = RoutesRepository()
) : ViewModel() {

    var points by mutableStateOf<List<LocationPoint>>(emptyList())
    var isEditMode by mutableStateOf(false)
    var editingPointId by mutableStateOf<Int?>(null)

    fun loadPoints(routeId: Int) {
        viewModelScope.launch {
            try {
                points = repository.getPoints(routeId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addPoint(routeId: Int, lat: Double, lng: Double) {
        viewModelScope.launch {
            try {
                repository.addPoint(
                    LocationPoint(
                        latitude = lat,
                        longitude = lng,
                        route_id = routeId
                    )
                )
                loadPoints(routeId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updatePoint(pointId: Int, routeId: Int, lat: Double, lng: Double) {
        viewModelScope.launch {
            try {
                println("DEBUG: Actualizando punto ID=$pointId con lat=$lat, lng=$lng")
                val updatedPoint = repository.updatePoint(
                    pointId,
                    LocationPoint(
                        id = pointId,
                        latitude = lat,
                        longitude = lng,
                        route_id = routeId
                    )
                )
                println("DEBUG: Punto actualizado exitosamente: $updatedPoint")
                // Primero actualizar la lista de puntos localmente
                points = points.map {
                    if (it.id == pointId) updatedPoint else it
                }
                // Luego cancelar el modo edición
                cancelEditMode()
                // Finalmente recargar desde el servidor
                loadPoints(routeId)
            } catch (e: Exception) {
                println("DEBUG: Error al actualizar punto: ${e.message}")
                e.printStackTrace()
                cancelEditMode()
            }
        }
    }

    fun deletePoint(pointId: Int, routeId: Int) {
        viewModelScope.launch {
            try {
                println("DEBUG: Eliminando punto ID=$pointId")
                repository.deletePoint(pointId)
                loadPoints(routeId)
            } catch (e: Exception) {
                println("DEBUG: Error al eliminar punto: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    fun startEditMode(pointId: Int) {
        println("DEBUG: Iniciando modo edición para punto ID=$pointId")
        isEditMode = true
        editingPointId = pointId
    }

    fun cancelEditMode() {
        println("DEBUG: Cancelando modo edición")
        isEditMode = false
        editingPointId = null
    }
}

