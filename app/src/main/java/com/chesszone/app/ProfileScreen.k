
package com.chesszone.app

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
import androidx.compose.ui.platform.LocalContext
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

private const val PROFILE_URL =
    "https://tghwydyqcnhikwjdxvgu.supabase.co"

private const val PROFILE_KEY =
    "sb_publishable_axkB3vnnESnumnZhWUIPzQ_MTSfKSbk"

private val profileExecutor = Executors.newSingleThreadExecutor()

data class PlayerProfile(
    val username: String,
    val rating: Int,
    val wins: Int,
    val losses: Int,
    val avatar: String,
    val title: String
)

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val user = remember { SupabaseAuth.currentUser(context) }

    var profile by remember { mutableStateOf<PlayerProfile?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(user?.id) {
        if (user == null) {
            loading = false
            error = "Не удалось получить аккаунт"
            return@LaunchedEffect
        }

        profileExecutor.execute {
            var connection: HttpURLConnection? = null

            try {
                val url = URL(
                    "$PROFILE_URL/rest/v1/profiles" +
                    "?id=eq.${user.id}" +
                    "&select=username,rating,wins,losses,avatar_emoji,title"
                )

                connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.setRequestProperty("apikey", PROFILE_KEY)
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer ${user.accessToken}"
                )

                val code = connection.responseCode
                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use { it.readText() }

                if (code !in 200..299) {
                    throw Exception("Ошибка загрузки профиля: $code")
                }

                val array = JSONArray(response)

                if (array.length() == 0) {
                    throw Exception("Профиль пока не найден в базе данных")
                }

                val item = array.getJSONObject(0)

                val result = PlayerProfile(
                    username = item.optString("username", "Игрок"),
                    rating = item.optInt("rating", 1000),
                    wins = item.optInt("wins", 0),
                    losses = item.optInt("losses", 0),
                    avatar = item.optString("avatar_emoji", "♟️"),
                    title = item.optString("title", "")
                )

                Handler(Looper.getMainLooper()).post {
                    profile = result
                    loading = false
                }
            } catch (e: Exception) {
                Handler(Looper.getMainLooper()).post {
                    error = e.message ?: "Неизвестная ошибка"
                    loading = false
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101019))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Профиль игрока",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(28.dp))

        when {
            loading -> {
                CircularProgressIndicator(color = Color(0xFF8065D9))
                Text("Загружаем профиль...", color = Color.LightGray)
            }

            error.isNotEmpty() -> {
                Text(error, color = Color(0xFFFF7777))
            }

            profile != null -> {
                val p = profile!!

                Text(p.avatar, fontSize = 64.sp)

                Spacer(Modifier.height(12.dp))

                Text(
                    p.username,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                if (p.title.isNotBlank()) {
                    Text(p.title, color = Color(0xFFB69AFF))
                }

                Spacer(Modifier.height(24.dp))

                ProfileStat("Рейтинг", p.rating.toString())
                ProfileStat("Победы", p.wins.toString())
                ProfileStat("Поражения", p.losses.toString())
            }
        }
    }
}

@Composable
fun ProfileStat(label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1C1B2B)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color.LightGray)
            Text(
                value,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
