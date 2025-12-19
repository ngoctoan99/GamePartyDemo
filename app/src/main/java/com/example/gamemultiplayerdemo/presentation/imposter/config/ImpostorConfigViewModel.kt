package com.example.gamemultiplayerdemo.presentation.imposter.config


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gamemultiplayerdemo.data.PlayerImpostorGameData
import com.example.gamemultiplayerdemo.data.PlayerType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ImpostorConfigState(
    val players: List<PlayerImpostorGameData> = listOf(
        PlayerImpostorGameData("Player 1", "", PlayerType.NORMAL),
        PlayerImpostorGameData("Player 2", "", PlayerType.NORMAL),
        PlayerImpostorGameData("Player 3", "", PlayerType.NORMAL)
    ),
    val impostorCount: Int = 1,
    val discussionTimeInSeconds: Int = 60,
    val enableDuration : Boolean = false,
    val enableHintImpostor : Boolean = false,
)

class ImpostorConfigViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ImpostorConfigState())
    val uiState = _uiState.asStateFlow()

    private val hintList = listOf(
        "FROG", "CAT", "DOG", "SUN", "MOON", "STAR", "RIVER", "MOUNTAIN",
        "APPLE", "BANANA", "CAR", "BIKE", "HOUSE", "SCHOOL", "BOOK", "PEN"
    )


    fun assignRolesAndGetTurns(): List<PlayerImpostorGameData> {
        val currentState = _uiState.value
        val players = currentState.players
        val impostorCount = currentState.impostorCount


        val commonHint = hintList.random()

        val roles = List(impostorCount) { PlayerType.IMPOSTOR } +
                List(players.size - impostorCount) { PlayerType.NORMAL }

        val shuffledRoles = roles.shuffled()

        return players.mapIndexed { index, player ->
            val assignedRole = shuffledRoles[index]
            val assignedHint = if (assignedRole == PlayerType.NORMAL) {
                commonHint
            } else {
                "???"
            }
            player.copy(
                playerType = assignedRole,
                hint = assignedHint
            )
        }
    }


    fun addPlayer() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                val newPlayerNumber = currentState.players.size + 1
                val newPlayer = PlayerImpostorGameData(
                    playerName = "Player $newPlayerNumber",
                    hint = "",
                    playerType = PlayerType.NORMAL
                )
                currentState.copy(players = currentState.players + newPlayer)
            }
        }
    }

    fun removePlayer(player: PlayerImpostorGameData) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                if (currentState.players.size > 3) {
                    currentState.copy(players = currentState.players - player)
                } else {
                    currentState
                }
            }
        }
    }

    fun updatePlayerName(playerToUpdate: PlayerImpostorGameData, newName: String) {
        if (newName.isBlank() || playerToUpdate.playerName == newName) return

        viewModelScope.launch {
            _uiState.update { currentState ->
                val updatedPlayers = currentState.players.map { player ->
                    if (player == playerToUpdate) {
                        player.copy(playerName = newName)
                    } else {
                        player
                    }
                }
                currentState.copy(players = updatedPlayers)
            }
        }
    }


    fun setImpostorCount(count: Int) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                val maxImpostors = (currentState.players.size - 1) / 2
                val newCount = count.coerceIn(1, maxImpostors.coerceAtLeast(1))
                currentState.copy(impostorCount = newCount)
            }
        }
    }

    fun setDiscussionTime(seconds: Int) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                if (seconds >= 15) {
                    currentState.copy(discussionTimeInSeconds = seconds)
                } else {
                    currentState
                }
            }
        }
    }

    fun setEnableDuration(enable: Boolean) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(enableDuration = enable)

            }
        }
    }

    fun setEnableHintImpostor(enable: Boolean) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(enableHintImpostor = enable)

            }
        }
    }
}
