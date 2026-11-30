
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
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

private val Background = Color(0xFF101019)
private val Panel = Color(0xFF1C1B2B)
private val Purple = Color(0xFF8065D9)
private val LightSquare = Color(0xFFE0D9CF)
private val DarkSquare = Color(0xFF76658F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                ChessZoneApp()
            }
        }
    }
}

@Composable
fun ChessZoneApp() {
    var page by remember { mutableStateOf("Главная") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "ChessZone ♟",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            when (page) {
                "Игра" -> ChessScreen(
                    onBack = { page = "Главная" }
                )

                "Онлайн" -> PlaceholderScreen(
                    "Онлайн",
                    "Скоро здесь появятся онлайн-партии"
                )

                "Обучение" -> PlaceholderScreen(
                    "Обучение",
                    "Уроки и задания добавим позже"
                )

                "Профиль" -> PlaceholderScreen(
                    "Профиль",
                    "Подключим твой аккаунт ChessZone"
                )

                else -> {
                    Text(
                        "Добро пожаловать!",
                        color = Color.White,
                        fontSize = 21.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    HomeButton("Играть") { page = "Игра" }
                    HomeButton("Онлайн") { page = "Онлайн" }
                    HomeButton("Обучение") { page = "Обучение" }
                    HomeButton("Профиль") { page = "Профиль" }
                }
            }
        }
    }
}

@Composable
fun HomeButton(text: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 18.sp,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
fun PlaceholderScreen(title: String, description: String) {
    Text(
        title,
        color = Color.White,
        fontSize = 23.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(12.dp))
    Text(description, color = Color.LightGray)
}

@Composable
fun ChessScreen(onBack: () -> Unit) {
    val board = remember { Board() }
    var selected by remember { mutableStateOf<Square?>(null) }
    var refresh by remember { mutableIntStateOf(0) }

    val legalMoves = board.legalMoves()
    val targets = if (selected != null) {
        legalMoves
            .filter { it.getFrom() == selected }
            .map { it.getTo() }
            .toSet()
    } else {
        emptySet()
    }

    val status = when {
        board.isMated() -> "Мат! Партия окончена"
        board.isStaleMate() -> "Пат! Ничья"
        board.isDraw() -> "Ничья"
        board.isKingAttacked() -> "Шах!"
        board.getSideToMove() == Side.WHITE -> "Ход белых"
        else -> "Ход чёрных"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← Назад", color = Color.White)
            }

            Text(
                status,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            for (rank in 8 downTo 1) {
                Row {
                    for (file in 'A'..'H') {
                        val square = Square.valueOf("${file}${rank}")
                        val piece = board.getPiece(square)
                        val isLight = (file.code - 'A'.code + rank) % 2 == 0
                        val isSelected = selected == square
                        val isTarget = square in targets

                        val squareColor = when {
                            isSelected -> Color(0xFFB69A43)
                            isTarget -> Color(0xFF78A86B)
                            isLight -> LightSquare
                            else -> DarkSquare
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(squareColor)
                                .clickable {
                                    if (board.isMated() ||
                                        board.isStaleMate() ||
                                        board.isDraw()
                                    ) {
                                        return@clickable
                                    }

                                    val current = selected

                                    if (current == null) {
                                        if (piece != Piece.NONE &&
                                            piece.pieceSide == board.getSideToMove()
                                        ) {
                                            selected = square
                                        }
                                    } else {
                                        val move = legalMoves.firstOrNull {
                                            it.getFrom() == current &&
                                            it.getTo() == square &&
                                            (
                                                it.getPromotion() == Piece.NONE ||
                                                it.getPromotion().toString().endsWith("QUEEN")
                                            )
                                        }

                                        if (move != null) {
                                            board.doMove(move, true)
                                            selected = null
                                            refresh++
                                        } else if (
                                            piece != Piece.NONE &&
                                            piece.pieceSide == board.getSideToMove()
                                        ) {
                                            selected = square
                                        } else {
                                            selected = null
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pieceSymbol(piece),
                                fontSize = 30.sp,
                                color = if (
                                    piece != Piece.NONE &&
                                    piece.pieceSide == Side.WHITE
                                ) Color.White else Color(0xFF17131D)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (board.backup.isNotEmpty()) {
                        board.undoMove()
                        selected = null
                        refresh++
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple
                )
            ) {
                Text("Отменить")
            }

            Button(
                onClick = {
                    board.loadFromFen(
                        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
                    )
                    selected = null
                    refresh++
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Panel
                )
            ) {
                Text("Заново", color = Color.White)
            }
        }
    }
}

fun pieceSymbol(piece: Piece): String {
    return when (piece.toString()) {
        "WHITE_KING" -> "♔"
        "WHITE_QUEEN" -> "♕"
        "WHITE_ROOK" -> "♖"
        "WHITE_BISHOP" -> "♗"
        "WHITE_KNIGHT" -> "♘"
        "WHITE_PAWN" -> "♙"
        "BLACK_KING" -> "♚"
        "BLACK_QUEEN" -> "♛"
        "BLACK_ROOK" -> "♜"
        "BLACK_BISHOP" -> "♝"
        "BLACK_KNIGHT" -> "♞"
        "BLACK_PAWN" -> "♟"
        else -> ""
    }
}
