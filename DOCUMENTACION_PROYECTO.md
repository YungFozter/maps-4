# 📱 Documentación del Proyecto - Aplicación de Gestión de Rutas

## 📋 Índice
1. [Descripción General](#descripción-general)
2. [Arquitectura del Proyecto](#arquitectura-del-proyecto)
3. [Pantallas de la Aplicación](#pantallas-de-la-aplicación)
4. [Funcionalidades CRUD](#funcionalidades-crud)
5. [Integración con Google Maps](#integración-con-google-maps)
6. [Conexión con la API REST](#conexión-con-la-api-rest)
7. [Flujo de Datos](#flujo-de-datos)
8. [Guía de Estudio](#guía-de-estudio)

---

## 🎯 Descripción General

Aplicación Android desarrollada en **Kotlin** con **Jetpack Compose** que permite a los usuarios crear, editar y eliminar rutas geográficas con múltiples puntos de ubicación. La aplicación se conecta a una API REST para persistir los datos y utiliza Google Maps para la visualización y gestión de ubicaciones.

### Características Principales:
- ✅ Sistema de autenticación por usuario
- ✅ Gestión completa de rutas (CRUD)
- ✅ Gestión completa de puntos de ubicación (CRUD)
- ✅ Visualización interactiva en Google Maps
- ✅ Interfaz moderna con Material Design 3
- ✅ Animaciones fluidas y transiciones

---

## 🏗️ Arquitectura del Proyecto

### Patrón Arquitectónico: **MVVM (Model-View-ViewModel)**

```
┌─────────────────────────────────────────────────────┐
│                    UI Layer (View)                   │
│  - SplashScreen, RoutesScreen, MapScreen            │
│  - Compose Components                                │
└────────────────┬────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────┐
│              ViewModel Layer                         │
│  - MapViewModel, RoutesViewModel                    │
│  - State Management (MutableState)                   │
│  - Coroutines (viewModelScope)                       │
└────────────────┬────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────┐
│              Repository Layer                        │
│  - RoutesRepository                                  │
│  - Business Logic                                    │
└────────────────┬────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────┐
│              Data Layer                              │
│  - ApiService (Retrofit)                            │
│  - Data Models (Route, LocationPoint)               │
└─────────────────────────────────────────────────────┘
```

### Estructura de Carpetas:
```
app/src/main/java/com/example/practico4/
├── data/
│   ├── model/
│   │   ├── LocationPoint.kt
│   │   └── Route.kt
│   ├── remote/
│   │   ├── ApiService.kt
│   │   └── RetrofitClient.kt
│   └── repository/
│       └── RoutesRepository.kt
├── ui/
│   ├── navigation/
│   │   └── NavGraph.kt
│   └── screens/
│       ├── map/
│       │   └── MapScreen.kt
│       ├── routes/
│       │   └── RoutesScreen.kt
│       └── splash/
│           └── SplashScreen.kt
├── viewmodel/
│   ├── MapViewModel.kt
│   └── RoutesViewModel.kt
└── MainActivity.kt
```

---

## 📱 Pantallas de la Aplicación

### 1. **Splash Screen (Pantalla de Inicio y Login)**

**Ubicación:** `ui/screens/splash/SplashScreen.kt`

**Funcionalidad:**
- Muestra el logo de la aplicación (📍)
- Texto "TU MARCA - TU DESTINO"
- Animación de carga (1.8 segundos)
- Transición suave a formulario de login
- Input de usuario con diseño minimalista (caja transparente con borde negro)
- Botón "INGRESAR" siempre visible

**Características de Diseño:**
- Fondo blanco limpio
- Animación de escala en el logo
- Fade in/out para transiciones
- Color azul (#0D47A1) para elementos interactivos

**Código clave:**
```kotlin
LaunchedEffect(Unit) {
    delay(2200) // Duración del splash
    showLoading = false
    delay(200)
    showLogin = true
}
```

---

### 2. **Routes Screen (Pantalla de Rutas)**

**Ubicación:** `ui/screens/routes/RoutesScreen.kt`

**Funcionalidad:**
- Lista todas las rutas del usuario
- Permite crear nuevas rutas
- Editar nombre de rutas existentes
- Eliminar rutas
- Navegación a MapScreen al seleccionar una ruta

**Diseño Clásico y Relajado:**
- Fondo beige suave (#F5F5F0)
- Tarjetas blancas con sombras sutiles
- Encabezado con "Mis Rutas" y mensaje de bienvenida
- Botón "✚ Crear Nueva Ruta" en la parte inferior
- Cada tarjeta muestra:
  - Icono 📍
  - Nombre de la ruta
  - Botones "Editar" y "Eliminar" (verticales, a la derecha)

**Componentes:**
```kotlin
// Tarjeta de ruta
Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
) {
    Row {
        Text("📍")
        Text(route.name)
        Column {
            Text("Editar", color = Color(0xFF4A6FA5))
            Text("Eliminar", color = Color(0xFFD32F2F))
        }
    }
}
```

**Diálogo de Edición:**
- Título: "Editar ruta"
- Campo de texto con borde sutil
- Botones: "Guardar" (azul) y "Cancelar" (gris)

---

### 3. **Map Screen (Pantalla de Mapa)**

**Ubicación:** `ui/screens/map/MapScreen.kt`

**Funcionalidad Principal:**
- Visualización de Google Maps
- Mostrar todos los puntos de una ruta
- Agregar nuevos puntos
- Editar ubicación de puntos existentes
- Eliminar puntos
- Dibujar Polyline conectando los puntos

**Modos de Operación:**

#### **Modo Normal:**
1. Clic en el mapa → Muestra marcador temporal (semitransparente)
2. Aparece botón flotante "✚ AGREGAR PUNTO"
3. Usuario confirma o cancela
4. Clic en marcador existente → Muestra diálogo de opciones

#### **Modo Edición:**
1. Usuario selecciona "Editar" en un punto
2. Aparece card azul arriba: "Modo Edición"
3. Instrucción: "Toca el mapa para la nueva ubicación"
4. Clic en mapa → Actualiza posición del punto
5. Modo edición se cancela automáticamente

**Elementos Visuales:**
- Marcadores numerados ("Punto 1", "Punto 2", etc.)
- Polyline azul conectando puntos en orden
- Marcador temporal con opacidad 60%
- Cards flotantes con instrucciones

**Código clave:**
```kotlin
GoogleMap(
    onMapClick = { latLng ->
        if (isEditMode && editingPointId != null) {
            viewModel.updatePoint(editingPointId, routeId, lat, lng)
        } else {
            pendingLocation = latLng // Guardar ubicación temporal
        }
    }
)
```

---

## 🔄 Funcionalidades CRUD

### **RUTAS (Routes)**

#### **CREATE - Crear Ruta**
**Flujo:**
1. Usuario presiona "✚ Crear Nueva Ruta" en RoutesScreen
2. Se llama a `RoutesViewModel.createRoute(name, username)`
3. ViewModel invoca `RoutesRepository.createRoute(route)`
4. Repository hace POST a la API: `api/routes`
5. Se recarga la lista automáticamente

**Código:**
```kotlin
fun createRoute(name: String, username: String) {
    viewModelScope.launch {
        try {
            repository.createRoute(Route(name = name, username = username))
            loadRoutes(username)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
```

#### **READ - Leer Rutas**
**Flujo:**
1. Al entrar a RoutesScreen, se ejecuta `LaunchedEffect`
2. Se llama a `viewModel.loadRoutes(username)`
3. GET a la API: `api/routes/{username}`
4. Se actualiza el estado `routes` (observable)
5. La UI se recompone automáticamente

#### **UPDATE - Actualizar Ruta**
**Flujo:**
1. Usuario presiona "Editar" en una tarjeta
2. Aparece diálogo con el nombre actual
3. Usuario modifica el nombre y presiona "Guardar"
4. Se llama a `viewModel.updateRoute(id, newName, username)`
5. PUT a la API: `api/routes/{id}`
6. Se recarga la lista

**Código:**
```kotlin
fun updateRoute(id: Int, newName: String, username: String) {
    viewModelScope.launch {
        try {
            val route = routes.find { it.id == id }
            if (route != null) {
                repository.updateRoute(id, route.copy(name = newName))
                loadRoutes(username)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
```

#### **DELETE - Eliminar Ruta**
**Flujo:**
1. Usuario presiona "Eliminar" en una tarjeta
2. Se llama a `viewModel.deleteRoute(id, username)`
3. DELETE a la API: `api/routes/{id}`
4. Se recarga la lista

---

### **PUNTOS DE UBICACIÓN (LocationPoints)**

#### **CREATE - Agregar Punto**
**Flujo:**
1. Usuario hace clic en el mapa (modo normal)
2. Aparece marcador temporal + botón "AGREGAR PUNTO"
3. Usuario presiona el botón
4. Se llama a `viewModel.addPoint(routeId, lat, lng)`
5. POST a la API: `api/locations`
6. Se recargan los puntos de la ruta

**Código:**
```kotlin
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
```

#### **READ - Leer Puntos**
**Flujo:**
1. Al entrar a MapScreen con un routeId
2. `LaunchedEffect` ejecuta `viewModel.loadPoints(routeId)`
3. GET a la API: `api/routes/{routeId}/locations`
4. Se actualiza el estado `points`
5. Los marcadores aparecen en el mapa

#### **UPDATE - Actualizar Punto**
**Flujo:**
1. Usuario presiona un marcador → Diálogo de opciones
2. Usuario presiona "Editar"
3. Se activa modo edición (`isEditMode = true`)
4. Usuario hace clic en nueva ubicación en el mapa
5. Se llama a `viewModel.updatePoint(pointId, routeId, lat, lng)`
6. PUT a la API: `api/locations/{id}`
7. Se actualiza localmente y se recarga desde el servidor
8. Modo edición se cancela automáticamente

**Código con Optimización Local:**
```kotlin
fun updatePoint(pointId: Int, routeId: Int, lat: Double, lng: Double) {
    viewModelScope.launch {
        try {
            val updatedPoint = repository.updatePoint(
                pointId,
                LocationPoint(id = pointId, latitude = lat, longitude = lng, route_id = routeId)
            )
            // Actualización local inmediata (optimistic update)
            points = points.map { if (it.id == pointId) updatedPoint else it }
            cancelEditMode()
            loadPoints(routeId) // Confirmación desde servidor
        } catch (e: Exception) {
            e.printStackTrace()
            cancelEditMode()
        }
    }
}
```

#### **DELETE - Eliminar Punto**
**Flujo:**
1. Usuario presiona un marcador → Diálogo de opciones
2. Usuario presiona "Eliminar"
3. Se llama a `viewModel.deletePoint(pointId, routeId)`
4. DELETE a la API: `api/locations/{id}`
5. Se recargan los puntos

---

## 🗺️ Integración con Google Maps

### **Configuración Inicial**

#### **1. Dependencias en `build.gradle.kts`:**
```kotlin
dependencies {
    // Google Maps Compose
    implementation("com.google.maps.android:maps-compose:4.3.2")
    implementation("com.google.android.gms:play-services-maps:18.1.0")
}
```

#### **2. API Key en `AndroidManifest.xml`:**
```xml
<application>
    <meta-data
        android:name="com.google.android.geo.API_KEY"
        android:value="TU_API_KEY_AQUI" />
</application>
```

#### **3. Permisos:**
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

### **Componentes de Google Maps Compose**

#### **GoogleMap:**
```kotlin
GoogleMap(
    modifier = Modifier.fillMaxSize(),
    onMapClick = { latLng -> /* Manejar clic */ }
) {
    // Contenido del mapa
}
```

#### **Marker (Marcador):**
```kotlin
Marker(
    state = MarkerState(position = LatLng(lat, lng)),
    title = "Punto 1",
    onClick = { /* Manejar clic en marcador */ }
)
```

#### **Polyline (Línea conectando puntos):**
```kotlin
Polyline(
    points = listOf(
        LatLng(lat1, lng1),
        LatLng(lat2, lng2),
        LatLng(lat3, lng3)
    ),
    color = Color.Blue,
    width = 5f
)
```

### **Gestión de Estado en el Mapa**

```kotlin
@Composable
fun MapScreen(routeId: Int, viewModel: MapViewModel = viewModel()) {
    val points = viewModel.points  // Estado observable
    val isEditMode = viewModel.isEditMode
    
    GoogleMap {
        points.forEachIndexed { index, point ->
            Marker(
                state = MarkerState(position = LatLng(point.latitude, point.longitude)),
                title = "Punto ${index + 1}"
            )
        }
        
        Polyline(points = points.map { LatLng(it.latitude, it.longitude) })
    }
}
```

---

## 🌐 Conexión con la API REST

### **Configuración de Retrofit**

#### **RetrofitClient.kt:**
```kotlin
object RetrofitClient {
    private const val BASE_URL = "http://TU_SERVIDOR:PUERTO/"
    
    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
```

### **Definición de Endpoints - ApiService.kt**

```kotlin
interface ApiService {
    // RUTAS
    @GET("api/routes/{username}")
    suspend fun getRoutesByUser(@Path("username") username: String): List<Route>
    
    @POST("api/routes")
    suspend fun insertRoute(@Body route: Route): Route
    
    @PUT("api/routes/{id}")
    suspend fun updateRoute(@Path("id") id: Int, @Body route: Route): Route
    
    @DELETE("api/routes/{id}")
    suspend fun deleteRoute(@Path("id") id: Int)
    
    // PUNTOS DE UBICACIÓN
    @GET("api/routes/{routeId}/locations")
    suspend fun getPoints(@Path("routeId") routeId: Int): List<LocationPoint>
    
    @POST("api/locations")
    suspend fun insertPoint(@Body point: LocationPoint): LocationPoint
    
    @PUT("api/locations/{id}")
    suspend fun updatePoint(@Path("id") id: Int, @Body point: LocationPoint): LocationPoint
    
    @DELETE("api/locations/{id}")
    suspend fun deletePoint(@Path("id") id: Int)
}
```

### **Modelos de Datos**

#### **Route.kt:**
```kotlin
data class Route(
    val id: Int = 0,
    val name: String,
    val username: String
)
```

#### **LocationPoint.kt:**
```kotlin
data class LocationPoint(
    val id: Int = 0,
    val latitude: Double,
    val longitude: Double,
    val route_id: Int
)
```

### **Repositorio - Capa de Abstracción**

**RoutesRepository.kt:**
```kotlin
class RoutesRepository(private val api: ApiService = RetrofitClient.api) {
    
    suspend fun getRoutes(username: String) = api.getRoutesByUser(username)
    suspend fun createRoute(route: Route) = api.insertRoute(route)
    suspend fun updateRoute(id: Int, route: Route) = api.updateRoute(id, route)
    suspend fun deleteRoute(id: Int) = api.deleteRoute(id)
    
    suspend fun getPoints(id: Int) = api.getPoints(id)
    suspend fun addPoint(point: LocationPoint) = api.insertPoint(point)
    suspend fun updatePoint(id: Int, point: LocationPoint) = api.updatePoint(id, point)
    suspend fun deletePoint(id: Int) = api.deletePoint(id)
}
```

---

## 🔄 Flujo de Datos

### **Arquitectura Unidireccional**

```
┌──────────────────────────────────────────────────┐
│                   UI (View)                       │
│  - Usuario interactúa (clic, input, etc.)        │
└────────────────┬─────────────────────────────────┘
                 │ Acción/Evento
                 ▼
┌──────────────────────────────────────────────────┐
│                 ViewModel                         │
│  - Recibe evento                                  │
│  - Ejecuta lógica de negocio                     │
│  - Lanza corrutina (viewModelScope)              │
└────────────────┬─────────────────────────────────┘
                 │ Llamada suspend
                 ▼
┌──────────────────────────────────────────────────┐
│                Repository                         │
│  - Coordina fuentes de datos                     │
│  - Transforma datos si es necesario              │
└────────────────┬─────────────────────────────────┘
                 │ Llamada HTTP
                 ▼
┌──────────────────────────────────────────────────┐
│              API REST (Retrofit)                  │
│  - GET, POST, PUT, DELETE                        │
│  - Serialización JSON (Gson)                     │
└────────────────┬─────────────────────────────────┘
                 │ Respuesta HTTP
                 ▼
┌──────────────────────────────────────────────────┐
│                 ViewModel                         │
│  - Actualiza estado (mutableStateOf)             │
└────────────────┬─────────────────────────────────┘
                 │ Recomposición
                 ▼
┌──────────────────────────────────────────────────┐
│                   UI (View)                       │
│  - Se actualiza automáticamente                  │
└──────────────────────────────────────────────────┘
```

### **Ejemplo Completo: Agregar Ruta**

1. **UI**: Usuario presiona "Crear Nueva Ruta"
   ```kotlin
   Button(onClick = { viewModel.createRoute("Nueva ruta", username) })
   ```

2. **ViewModel**: Recibe el evento y ejecuta corrutina
   ```kotlin
   fun createRoute(name: String, username: String) {
       viewModelScope.launch {
           repository.createRoute(Route(name = name, username = username))
           loadRoutes(username)
       }
   }
   ```

3. **Repository**: Llama a la API
   ```kotlin
   suspend fun createRoute(route: Route) = api.insertRoute(route)
   ```

4. **API**: Retrofit hace POST
   ```kotlin
   @POST("api/routes")
   suspend fun insertRoute(@Body route: Route): Route
   ```

5. **ViewModel**: Recarga datos
   ```kotlin
   suspend fun loadRoutes(username: String) {
       routes = repository.getRoutes(username)
   }
   ```

6. **UI**: Se recompone automáticamente mostrando la nueva ruta

---

## 📚 Guía de Estudio

### **🔥 Conceptos Clave para Estudiar**

#### **1. Jetpack Compose**

**¿Qué es?**
- Framework moderno de UI declarativa para Android
- Reemplaza el sistema tradicional de XML
- Basado en funciones `@Composable`

**Conceptos importantes:**
```kotlin
// Función Composable
@Composable
fun MiPantalla() {
    // La UI se describe como funciones
    Text("Hola")
    Button(onClick = { /* acción */ }) {
        Text("Clic aquí")
    }
}

// Estado observable - Recomposición automática
var count by remember { mutableStateOf(0) }
Text("Contador: $count")
Button(onClick = { count++ }) { Text("+") }
```

**Recomposición:**
- Cuando el estado cambia, Compose redibuja automáticamente solo las partes afectadas
- Es eficiente y optimizado

**LaunchedEffect:**
```kotlin
LaunchedEffect(key) {
    // Se ejecuta cuando se monta el componente
    // o cuando 'key' cambia
    viewModel.loadData()
}
```

---

#### **2. MVVM (Model-View-ViewModel)**

**Model:**
- Datos y lógica de negocio
- Clases de datos: `Route`, `LocationPoint`
- Repository: `RoutesRepository`

**View:**
- UI visible al usuario
- Pantallas Composable: `SplashScreen`, `RoutesScreen`, `MapScreen`
- No contiene lógica de negocio

**ViewModel:**
- Intermedio entre View y Model
- Gestiona estado de la UI
- Ejecuta operaciones asíncronas
- Sobrevive a cambios de configuración (rotación)

```kotlin
class RoutesViewModel : ViewModel() {
    var routes by mutableStateOf<List<Route>>(emptyList())
    
    fun loadRoutes(username: String) {
        viewModelScope.launch {
            routes = repository.getRoutes(username)
        }
    }
}
```

---

#### **3. Kotlin Coroutines**

**¿Qué son?**
- Sistema de programación asíncrona de Kotlin
- Reemplazan callbacks y threads
- Son suspendibles y no bloquean el hilo principal

**Conceptos clave:**
```kotlin
// Función suspend - puede ser pausada y reanudada
suspend fun fetchData(): List<Route> {
    return api.getRoutes("user")
}

// viewModelScope - se cancela automáticamente cuando el ViewModel se destruye
viewModelScope.launch {
    val data = fetchData() // Suspende aquí hasta obtener respuesta
    routes = data // Continúa aquí
}

// try-catch para manejo de errores
viewModelScope.launch {
    try {
        val data = repository.getData()
        state = data
    } catch (e: Exception) {
        error = e.message
    }
}
```

**Dispatchers:**
- `Dispatchers.Main`: Hilo principal (UI)
- `Dispatchers.IO`: Operaciones de red/disco
- `Dispatchers.Default`: Tareas computacionales

---

#### **4. Retrofit + REST API**

**¿Qué es Retrofit?**
- Biblioteca para consumir APIs REST
- Convierte métodos de Kotlin en llamadas HTTP
- Maneja serialización/deserialización automática

**Anotaciones importantes:**
```kotlin
@GET("api/routes/{username}")     // HTTP GET
@POST("api/routes")                // HTTP POST
@PUT("api/routes/{id}")            // HTTP PUT
@DELETE("api/routes/{id}")         // HTTP DELETE

@Path("id")                        // Parámetro en la URL
@Body                              // Cuerpo de la petición
@Query("page")                     // Query parameter (?page=1)
```

**Ejemplo completo:**
```kotlin
interface ApiService {
    @GET("api/routes/{username}")
    suspend fun getRoutes(
        @Path("username") user: String
    ): List<Route>
    
    @POST("api/routes")
    suspend fun createRoute(
        @Body route: Route
    ): Route
}
```

---

#### **5. Navigation Compose**

**Sistema de navegación declarativo:**
```kotlin
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen { user ->
                navController.navigate("routes/$user")
            }
        }
        
        composable("routes/{user}") { backStackEntry ->
            val user = backStackEntry.arguments?.getString("user")
            RoutesScreen(username = user)
        }
    }
}
```

**Navegación con parámetros:**
```kotlin
// Definir ruta
sealed class Screen(val route: String) {
    object Routes : Screen("routes/{user}") {
        fun go(user: String) = "routes/$user"
    }
}

// Navegar
navController.navigate(Screen.Routes.go("Juan"))
```

---

#### **6. Estado en Compose**

**remember:**
```kotlin
var text by remember { mutableStateOf("") }
// 'text' persiste durante recomposiciones
// pero se pierde al destruir el componente
```

**rememberSaveable:**
```kotlin
var text by rememberSaveable { mutableStateOf("") }
// Persiste incluso al rotar el dispositivo
```

**Estado en ViewModel:**
```kotlin
class MyViewModel : ViewModel() {
    var data by mutableStateOf<List<String>>(emptyList())
    // Persiste durante toda la vida del ViewModel
    // Sobrevive a cambios de configuración
}
```

---

#### **7. Google Maps en Compose**

**Componentes principales:**

1. **GoogleMap**: Contenedor del mapa
2. **Marker**: Marcador en el mapa
3. **Polyline**: Línea conectando puntos
4. **MarkerState**: Estado del marcador

**Interacciones:**
```kotlin
GoogleMap(
    onMapClick = { latLng ->
        // Usuario hizo clic en el mapa
    }
) {
    Marker(
        state = MarkerState(position = LatLng(lat, lng)),
        onClick = {
            // Usuario hizo clic en el marcador
            true // Consumir evento
        }
    )
}
```

---

### **🎓 Temas para Examen/Entrevista**

#### **Preguntas Conceptuales:**

1. **¿Qué es Jetpack Compose y cuáles son sus ventajas?**
   - UI declarativa, menos código, recomposición automática

2. **¿Explica el patrón MVVM?**
   - Separación de responsabilidades: View (UI), ViewModel (lógica), Model (datos)

3. **¿Qué son las corrutinas de Kotlin?**
   - Programación asíncrona sin bloquear hilos

4. **¿Cómo funciona Retrofit?**
   - Convierte interfaces en llamadas HTTP, maneja JSON automáticamente

5. **¿Qué es un estado observable en Compose?**
   - Variable que al cambiar dispara recomposición de la UI

#### **Preguntas Técnicas:**

1. **¿Cómo se hace una petición HTTP en este proyecto?**
   ```kotlin
   viewModelScope.launch {
       val data = repository.getData()
       state = data
   }
   ```

2. **¿Cómo se pasa información entre pantallas?**
   - Navigation Compose con argumentos en rutas

3. **¿Dónde se define la API Key de Google Maps?**
   - En `AndroidManifest.xml` con `<meta-data>`

4. **¿Cómo se maneja el estado en el ViewModel?**
   ```kotlin
   var data by mutableStateOf<List<Item>>(emptyList())
   ```

5. **¿Qué hace `LaunchedEffect`?**
   - Ejecuta código cuando se monta el composable o cambia una key

---

### **💡 Tips para el Proyecto**

#### **Buenas Prácticas:**
1. ✅ Siempre usar corrutinas para operaciones de red
2. ✅ Manejar errores con try-catch
3. ✅ Separar responsabilidades (MVVM)
4. ✅ Estado en ViewModel, no en Composables
5. ✅ Usar `remember` para estado local temporal

#### **Errores Comunes:**
1. ❌ Hacer llamadas HTTP en el hilo principal
2. ❌ No cancelar corrutinas (usar `viewModelScope`)
3. ❌ Estado mutable sin `mutableStateOf`
4. ❌ No manejar errores de red
5. ❌ Olvidar permisos en el Manifest

---

### **🔍 Debugging y Logs**

**Logs implementados en el proyecto:**
```kotlin
println("DEBUG: Iniciando modo edición para punto ID=$pointId")
println("DEBUG: Actualizando punto ID=$pointId con lat=$lat, lng=$lng")
println("DEBUG: Punto actualizado exitosamente: $updatedPoint")
println("DEBUG: Error al actualizar punto: ${e.message}")
```

**Ver logs en Android Studio:**
- Logcat → Filtrar por "DEBUG"
- Ayuda a rastrear el flujo de ejecución

---

### **📖 Recursos Adicionales para Estudiar**

1. **Jetpack Compose:** [developer.android.com/jetpack/compose](https://developer.android.com/jetpack/compose)
2. **Kotlin Coroutines:** [kotlinlang.org/docs/coroutines-guide.html](https://kotlinlang.org/docs/coroutines-guide.html)
3. **Retrofit:** [square.github.io/retrofit](https://square.github.io/retrofit/)
4. **Google Maps Compose:** [github.com/googlemaps/android-maps-compose](https://github.com/googlemaps/android-maps-compose)
5. **MVVM Pattern:** [developer.android.com/topic/architecture](https://developer.android.com/topic/architecture)

---

## 🎯 Resumen Ejecutivo

### **Tecnologías Utilizadas:**
- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material Design 3
- **Arquitectura:** MVVM
- **Asincronía:** Kotlin Coroutines
- **Networking:** Retrofit + Gson
- **Mapas:** Google Maps SDK + Maps Compose
- **Navegación:** Navigation Compose

### **Funcionalidades Principales:**
1. Sistema de login simple por usuario
2. CRUD completo de rutas
3. CRUD completo de puntos de ubicación
4. Visualización interactiva en Google Maps
5. Modo de edición con confirmación visual
6. Diseño clásico y relajado
7. Persistencia en API REST

### **Características de Calidad:**
- ✅ Código limpio y organizado
- ✅ Manejo de errores robusto
- ✅ UI responsive y moderna
- ✅ Logs de depuración
- ✅ Optimistic updates (actualización local + servidor)
- ✅ Animaciones fluidas

---

**Fecha de documentación:** Noviembre 2025
**Versión:** 1.0
**Autor:** Sistema de Gestión de Rutas

