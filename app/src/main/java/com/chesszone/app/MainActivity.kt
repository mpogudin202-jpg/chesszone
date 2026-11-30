package com.chesszone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF101018)
private val Purple = Color(0xFF8B5CF6)
private val CardColor = Color(0xFF1D1B2B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var selected by remember { mutableStateOf("Главная") }

            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                    ) {
                        Text(
                            "ChessZone ♟",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            "Твоя шахматная площадка",
                            color = Color.LightGray
                        )

                        Spacer(Modifier.height(32.dp))

                        Text(
                            selected,
                            fontSize = 25.sp,
                            color = Color.White
                        )

                        Spacer(Modifier.height(20.dp))

                        listOf(
                            "Играть онлайн",
                            "Играть с компьютером",
                            "Обучение",
                            "Профиль"
                        ).forEach { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = CardColor
                                ),
                                onClick = { selected = item }
                            ) {
                                Text(
                                    item,
                                    modifier = Modifier.padding(20.dp),
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                            }
                        }

                        Spacer(Modifier.weight(1f))

                        Text(
                            "ChessZone • Version 1.0",
                            color = Purple,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}
