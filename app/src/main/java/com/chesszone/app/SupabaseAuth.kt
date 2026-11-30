
package com.chesszone.app

import android.os.Handler
import android.os.Looper
import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import java.util.concurrent.Executors

object SupabaseAuth {

    private const val BASE_URL =
        "https://tghwydyqcnhikwjdxvgu.supabase.co"

    private const val API_KEY =
        "sb_publishable_axkB3vnnESnumnZhWUIPzQ_MTSfKSbk"

    private const val PREFS = "chesszone_auth"

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    data class User(
        val id: String,
        val email: String,
        val accessToken: String
    )

    private fun saveSession(context: Context, json: JSONObject) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        prefs.edit()
            .putString("access_token", json.optString("access_token"))
            .putString("refresh_token", json.optString("refresh_token"))
            .putString("user_id", json.getJSONObject("user").optString("id"))
            .putString("email", json.getJSONObject("user").optString("email"))
            .apply()
    }

    fun currentUser(context: Context): User? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val token = prefs.getString("access_token", null) ?: return null
        val id = prefs.getString("user_id", null) ?: return null
        val email = prefs.getString("email", null) ?: return null

        return User(id, email, token)
    }

    fun signUp(
        context: Context,
        email: String,
        password: String,
        username: String,
        callback: (Boolean, String) -> Unit
    ) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
            put("data", JSONObject().put("username", username))
        }

        request(context, "/auth/v1/signup", body, callback)
    }

    fun signIn(
        context: Context,
        email: String,
        password: String,
        callback: (Boolean, String) -> Unit
    ) {
        val body = JSONObject().apply {
            put("email", email)
            put("password", password)
        }

        request(
            context,
            "/auth/v1/token?grant_type=password",
            body,
            callback
        )
    }

    private fun request(
        context: Context,
        path: String,
        body: JSONObject,
        callback: (Boolean, String) -> Unit
    ) {
        executor.execute {
            var connection: HttpURLConnection? = null

            try {
                connection = URL(BASE_URL + path)
                    .openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 15000
                connection.readTimeout = 15000
                connection.doOutput = true

                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("apikey", API_KEY)
                connection.setRequestProperty("Authorization", "Bearer $API_KEY")

                OutputStreamWriter(connection.outputStream).use {
                    it.write(body.toString())
                }

                val code = connection.responseCode
                val stream = if (code in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = stream.bufferedReader().use { it.readText() }
                val json = JSONObject(response)

                if (code in 200..299) {
                    if (json.has("access_token") && json.has("user")) {
                        saveSession(context, json)
                        mainHandler.post {
                            callback(true, "Успешный вход!")
                        }
                    } else {
                        mainHandler.post {
                            callback(true, "Регистрация выполнена. Проверь почту для подтверждения.")
                        }
                    }
                } else {
                    val message = json.optString(
                        "msg",
                        json.optString("message", "Ошибка авторизации")
                    )
                    mainHandler.post {
                        callback(false, message)
                    }
                }

            } catch (e: Exception) {
                mainHandler.post {
                    callback(false, "Ошибка соединения: ${e.message}")
                }
            } finally {
                connection?.disconnect()
            }
        }
    }

    fun signOut(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
