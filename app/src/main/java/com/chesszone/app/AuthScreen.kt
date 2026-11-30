
package com.chesszone.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthScreen(onSuccess: () -> Unit) {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var isRegister by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101019))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "ChessZone ♟",
            color = Color.White,
            fontSize = 32.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            if (isRegister) "Создать аккаунт" else "С возвращением!",
            color = Color.White,
            fontSize = 23.sp
        )

        Spacer(Modifier.height(24.dp))

        if (isRegister) {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Имя игрока") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank() ||
                    (isRegister && username.isBlank())
                ) {
                    message = "Заполни все поля"
                    return@Button
                }

                loading = true
                message = ""

                val callback: (Boolean, String) -> Unit = { success, text ->
                    loading = false
                    message = text

                    if (success && !isRegister) {
                        onSuccess()
                    }
                }

                if (isRegister) {
                    SupabaseAuth.signUp(
                        context, email.trim(), password, username.trim(), callback
                    )
                } else {
                    SupabaseAuth.signIn(
                        context, email.trim(), password, callback
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF8065D9)
            )
        ) {
            Text(
                if (loading) "Подождите..." 
                else if (isRegister) "Зарегистрироваться" else "Войти"
            )
        }

        TextButton(
            onClick = {
                isRegister = !isRegister
                message = ""
            }
        ) {
            Text(
                if (isRegister) "Уже есть аккаунт? Войти"
                else "Нет аккаунта? Регистрация",
                color = Color(0xFFB69AFF)
            )
        }

        if (message.isNotBlank()) {
            Text(message, color = Color.White)
        }
    }
}
