package com.example.practico4.ui.screens.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
// Caja de texto minimalista sin borde externo visible (el borde lo da el contenedor negro)
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle

@Composable
fun SplashScreen(onLogin: (String) -> Unit) {
    var showLogin by remember { mutableStateOf(false) }
    var showLoading by remember { mutableStateOf(true) }
    var user by remember { mutableStateOf("") }

    // Animación de escala para logo
    val scale by animateFloatAsState(
        targetValue = if (showLogin) 0.8f else 1f,
        animationSpec = tween(durationMillis = 800),
        label = "logoScale"
    )

    // Animación de opacidad para el logo durante la carga
    val logoAlpha by animateFloatAsState(
        targetValue = if (showLoading) 1f else 0.9f,
        animationSpec = tween(durationMillis = 600),
        label = "logoAlpha"
    )

    LaunchedEffect(Unit) {
        // Simulación de carga progresiva
        delay(2200) // Duración del splash con animación de carga
        showLoading = false
        delay(200)
        showLogin = true
    }

    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo marcador de ubicación estilo Maps (placeholder).
        Box(
            modifier = Modifier
                .size(120.dp)
                .scale(scale)
                .alpha(logoAlpha),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "📍",
                fontSize = 72.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))


        AnimatedVisibility(
            visible = showLoading,
            exit = fadeOut(animationSpec = tween(durationMillis = 400))
        ) {
            Text(
                text = "TU MARCA - TU DESTINO",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0D47A1),
                letterSpacing = 1.5.sp
            )
        }

        // Formulario de login
        AnimatedVisibility(
            visible = showLogin,
            enter = fadeIn(animationSpec = tween(durationMillis = 600)) +
                    slideInVertically(
                        initialOffsetY = { it / 4 },
                        animationSpec = tween(durationMillis = 600)
                    )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Text(
                    text = "CREANDO RUTAS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1A1A),
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Caja de texto transparente con borde negro
                Box(
                    modifier = Modifier
                        .size(width = 280.dp, height = 60.dp)
                        .background(Color.Transparent, RoundedCornerShape(16.dp))
                        .border(2.dp, Color.Black, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.CenterStart
                ) {
                    SimpleTextInput(
                        value = user,
                        onChange = { user = it },
                        placeholder = "Ingresar usuario."
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = { onLogin(user) },
                    modifier = Modifier
                        .size(width = 280.dp, height = 56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1)),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 8.dp
                    )
                ) {
                    Text(
                        text = "INGRESAR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun SimpleTextInput(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String
) {
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(
            color = Color.Black,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        ),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = Color(0xFF888888),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
                inner()
            }
        }
    )
}
