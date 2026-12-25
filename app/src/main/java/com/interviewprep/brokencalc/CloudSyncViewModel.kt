package com.interviewprep.brokencalc

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class CloudSyncUiState(
    val signedIn: Boolean = false,
    val isLoading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val serverEntries: List<String>? = null
)

class CloudSyncViewModel : ViewModel() {

    private val _state = MutableStateFlow(CloudSyncUiState())
    val state: StateFlow<CloudSyncUiState> = _state

    fun signIn() = load {
        CloudSync.signIn()
        _state.update { it.copy(signedIn = true, message = "Signed in as demo") }
    }

    fun signOut() {
        Session.clear()
        _state.value = CloudSyncUiState()
    }

    fun upload() = load {
        val result = CloudSync.upload(HistoryManager.items.toList())
        _state.update { it.copy(message = "Uploaded " + result.saved + " entries. The server now has " + result.total + ".") }
    }

    fun download() = load {
        val entries = CloudSync.download()
        _state.update { it.copy(message = "The server has " + entries.size + " entries", serverEntries = entries) }
    }

    fun checkAccount() = load {
        val info = CloudSync.accountInfo()
        _state.update { it.copy(message = info.name + ": " + info.devices + " devices, " + info.entries + " entries") }
    }

    private fun load(block: suspend () -> Unit) {
        _state.update { it.copy(isLoading = true, message = null, error = null, serverEntries = null) }
        viewModelScope.launch {
            try {
                block()
            } catch (e: SessionEndedException) {
                Log.w("CloudSync", "Session ended, signing out")
                Session.clear()
                _state.update { it.copy(signedIn = false, error = "You've been signed out. Please sign in again.") }
            } catch (e: HttpException) {
                Log.e("CloudSync", "Request failed: " + e.code())
                _state.update { it.copy(error = "Something went wrong (" + e.code() + ")") }
            } catch (e: IOException) {
                Log.e("CloudSync", "Request failed: " + e)
                _state.update { it.copy(error = "Can't reach the server") }
            }
            _state.update { it.copy(isLoading = false) }
        }
    }
}
