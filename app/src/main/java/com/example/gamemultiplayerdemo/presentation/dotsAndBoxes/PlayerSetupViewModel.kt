package com.example.gamemultiplayerdemo.presentation.dotsAndBoxes


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamemultiplayerdemo.component.Avatar
import com.example.gamemultiplayerdemo.component.availableAvatars
import com.example.gamemultiplayerdemo.data.PlayerData
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.launch

enum class PlayerSetupState {
    PLAYER1_INPUT,
    PLAYER2_INPUT
}

class PlayerSetupViewModel : ViewModel() {

    var setupState by mutableStateOf(PlayerSetupState.PLAYER1_INPUT)
        private set

    var player1 by mutableStateOf(PlayerData(name = "Player 1", avatar = availableAvatars[0]))
        private set

    var player2 by mutableStateOf(PlayerData(name = "Player 2", avatar = availableAvatars[0]))
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun updateName(newName: String) {
        when (setupState) {
            PlayerSetupState.PLAYER1_INPUT -> player1 = player1.copy(name = newName)
            PlayerSetupState.PLAYER2_INPUT -> player2 = player2.copy(name = newName)
        }
    }

    fun updateAvatar(newAvatar: Avatar) {
        when (setupState) {
            PlayerSetupState.PLAYER1_INPUT -> player1 = player1.copy(avatar = newAvatar)
            PlayerSetupState.PLAYER2_INPUT -> player2 = player2.copy(avatar = newAvatar)
        }
    }

    fun nextStep() {
        if (setupState == PlayerSetupState.PLAYER1_INPUT) {
            setupState = PlayerSetupState.PLAYER2_INPUT
        }
    }



    fun startGame(onNavigate: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            awaitFrame()
            onNavigate()
        }
    }

    fun onGameScreenReady() {
        isLoading = false
        if (setupState == PlayerSetupState.PLAYER2_INPUT) {
            setupState = PlayerSetupState.PLAYER1_INPUT
        }
    }
    fun initPlayer(){
        player1 = player1.copy(name = "Player 1", avatar = availableAvatars[0])
        player2 = player2.copy(name = "Player 2", avatar = availableAvatars[0])
    }
}
