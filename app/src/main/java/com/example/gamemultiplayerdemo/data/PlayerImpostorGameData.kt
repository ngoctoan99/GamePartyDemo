package com.example.gamemultiplayerdemo.data


enum class PlayerType {
    NORMAL,
    IMPOSTOR
}

data class PlayerImpostorGameData(
    val playerName: String,
    val hint: String,
    val playerType: PlayerType
)

