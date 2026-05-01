package com.program.pawntoking.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.program.pawntoking.data.GameRepository
import com.program.pawntoking.data.local.entities.UserEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: GameRepository) : ViewModel() {

    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeUser: StateFlow<UserEntity?> = repository.getActiveUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun createUser(name: String) {
        viewModelScope.launch {
            repository.createUser(name)
        }
    }

    fun switchUser(userId: Int) {
        viewModelScope.launch {
            repository.switchUser(userId)
        }
    }
}
