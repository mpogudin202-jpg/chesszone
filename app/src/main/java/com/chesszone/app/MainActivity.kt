package com.chesszone.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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

private val Bg = Color(0xFF101018)
private val CardBg = Color(0xFF201D30)
private val Purple = Color(0xFF9670F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var page by remember { mutableStateOf("Главная") }

            MaterialTheme {
                Scaffold(
                    containerColor = Bg,
                    bottomBar = {
                        NavigationBar(
                            containerColor = CardBg
                        ) {
                            listOf(
                                "Главная", "Играть", "Онлайн",
                                "Обучение", "Профиль"
                            ).forEach { name ->
                                NavigationBarItem(
                                    selected = page == name,
                                    onClick = { page = name },
                                    icon = {
                                        Text(
                                            when (name) {
                                                "Главная" -> "⌂"
                                                "Играть" -> "♟"
                                                "Онлайн" -> "🌐"
                                                "Обучение" -> "📚"
                                                else -> "👤"
                                            }
                                        )
                                    },
                                    label = { Text(name) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Purple,
                                        selectedTextColor = Purple,
                                        indicatorColor = Color(0xFF352A50),
                                        unselectedTextColor = Color.LightGray
                                    )
                                )
                            }
                        }
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(20.dp)
                    ) {
                        Text(
                            "ChessZone ♟",
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Spacer(Modifier.height(24.dp))

                        when (page) {
                            "Главная" -> {
                                Text(
                                    "Добро пожаловать!",
                                    color = Color.White,
                                    fontSize = 23.sp
                                )
                                Spacer(Modifier.height(18.dp))
                                MenuCard("Играть в шахматы") {
                                    page = "Играть"
                                }
                                MenuCard("Играть онлайн") {
                                    page = "Онлайн"
                                }
                                MenuCard("Изучать шахматы") {
                                    page = "Обучение"
                                }
                                MenuCard("Мой профиль") {
                                    page = "Профиль"
                                }
                            }

                            "Играть" -> Section(
                                "Игра",
                                "Здесь будет шахматная доска и игра с компьютером."
                            )

                            "Онлайн" -> Section(
                                "Онлайн",
                                "Здесь появятся комнаты и игры с другими игроками."
                            )

                            "Обучение" -> Section(
                                "Обучение",
                                "Здесь появятся уроки, правила и задачи."
                            )

                            "Профиль" -> Section(
                                "Профиль",
                                "Здесь будут аватар, рейтинг, победы и статистика."
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MenuCard(
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBg
        )
    ) {
        Text(
            title,
            modifier = Modifier.padding(20.dp),
            color = Color.White,
            fontSize = 17.sp
        )
    }
}

@Composable
fun Section(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            title,
            color = Color.White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        Text(
            description,
            color = Color.LightGray,
            fontSize = 16.sp
        )
    }
}
