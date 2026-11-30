package com.chesszone.app

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun AuthGate() {
    val context = LocalContext.current

    var authenticated by remember {
        mutableStateOf(SupabaseAuth.currentUser(context) != null)
    }

    if (authenticated) {
        ChessZoneApp()
    } else {
        AuthScreen(
            onSuccess = {
                authenticated = true
            }
        )
    }
}
