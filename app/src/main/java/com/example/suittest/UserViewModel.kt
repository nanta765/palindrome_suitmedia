package com.example.suittest

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class UiState(
    val users: List<User> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null
)

class UserViewModel(app: Application) : AndroidViewModel(app) {
    val state = MutableLiveData(UiState())
    private var page = 0
    private var totalPages = 1
    private var job: Job? = null

    init { refresh() }

    fun refresh() {
        job?.cancel()
        load(1)
    }

    fun loadNext() {
        if (job?.isActive != true && page < totalPages) load(page + 1)
    }

    // data contoh dari assets/users.json, hanya berisi halaman 1
    private fun sample(): UserResponse =
        getApplication<Application>().assets.open("users.json").bufferedReader().use {
            Gson().fromJson(it, UserResponse::class.java)
        }.copy(totalPages = 1)

    private fun load(target: Int) {
        val old = state.value!!.users
        state.value = UiState(old, loading = true)
        job = viewModelScope.launch {
            try {
                val res = if (BuildConfig.API_KEY.isEmpty()) sample() else Api.instance.users(target)
                page = res.page
                totalPages = res.totalPages
                state.value = UiState(if (target == 1) res.data else old + res.data)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.value = UiState(old, error = "Gagal memuat data: ${e.message}")
            }
        }
    }
}
