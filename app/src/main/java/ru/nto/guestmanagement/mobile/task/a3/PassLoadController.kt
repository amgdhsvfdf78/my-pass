package ru.nto.guestmanagement.mobile.task.a3
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState


class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope
) {

    private val _state = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = _state

    private var loadJob: Job? = null
    private var firstLoadStarted = false

    fun start() {
        if (firstLoadStarted || loadJob != null) {
            return
        }

        firstLoadStarted = true
        load()
    }

    fun refresh() {
        val current = _state.value

        if (current !is PassScreenState.Content || loadJob != null) {
            return
        }

        _state.value = current.copy(isRefreshing = true)
        load()
    }

    fun retry() {
        val current = _state.value

        if (current !is PassScreenState.InitialError || loadJob != null) {
            return
        }

        _state.value = PassScreenState.InitialLoading
        load()
    }

    private fun load() {
        loadJob = scope.launch {
            try {
                val result = repository.load()

                if (result.isSuccess) {
                    val data = result.getOrNull()

                    _state.value = if (data != null) {
                        PassScreenState.Content(
                            data = data,
                            isRefreshing = false,
                            isOffline = false
                        )
                    } else {
                        PassScreenState.InitialError(
                            message = "Не удалось загрузить пропуск"
                        )
                    }
                } else {
                    val message = result.exceptionOrNull()?.message
                        ?: "Не удалось загрузить пропуск"

                    val previous = _state.value

                    _state.value = if (previous is PassScreenState.Content) {
                        previous.copy(
                            isRefreshing = false,
                            isOffline = true
                        )
                    } else {
                        PassScreenState.InitialError(message)
                    }
                }
            } catch (e: Exception) {
                val previous = _state.value

                _state.value = if (previous is PassScreenState.Content) {
                    previous.copy(
                        isRefreshing = false,
                        isOffline = true
                    )
                } else {
                    PassScreenState.InitialError(
                        e.message ?: "Не удалось загрузить пропуск"
                    )
                }
            } finally {
                loadJob = null
            }
        }
    }
}