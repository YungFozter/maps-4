package com.example.practico4.data.repository

import com.example.practico4.data.model.LocationPoint
import com.example.practico4.data.model.Route
import com.example.practico4.data.remote.ApiService
import com.example.practico4.data.remote.RetrofitClient

class RoutesRepository(private val api: ApiService = RetrofitClient.api) {

    suspend fun getRoutes(username: String) = api.getRoutesByUser(username)

    suspend fun createRoute(route: Route) = api.insertRoute(route)

    //Editar ruta
    suspend fun updateRoute(id: Int, route: Route) = api.updateRoute(id, route)

    //Eliminar ruta
    suspend fun deleteRoute(id: Int) = api.deleteRoute(id)

    suspend fun getPoints(id: Int) = api.getPoints(id)

    suspend fun addPoint(point: LocationPoint) = api.insertPoint(point)

    suspend fun updatePoint(id: Int, point: LocationPoint) = api.updatePoint(id, point)

    suspend fun deletePoint(id: Int) = api.deletePoint(id)
}
