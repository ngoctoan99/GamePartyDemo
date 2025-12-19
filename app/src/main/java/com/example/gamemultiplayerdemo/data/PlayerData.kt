package com.example.gamemultiplayerdemo.data

import com.example.gamemultiplayerdemo.component.Avatar
import com.example.gamemultiplayerdemo.component.availableAvatars

data class PlayerData(
    val name: String = "Player",
    val avatar: Avatar = availableAvatars[0]
)