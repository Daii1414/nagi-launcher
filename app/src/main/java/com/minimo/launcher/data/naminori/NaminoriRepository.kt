package com.minimo.launcher.data.naminori

import android.os.SystemClock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps the last Naminori stats in memory and refreshes them at most once per interval. */
@Singleton
class NaminoriRepository @Inject constructor(
    private val client: NaminoriClient
) {
    private val _state = MutableStateFlow<NaminoriState>(NaminoriState.Idle)
    val state: StateFlow<NaminoriState> = _state.asStateFlow()

    private var cached: NaminoriData? = null
    private var cachedToken: String? = null
    private var fetchedAtElapsedMillis = 0L

    fun isFresh(token: String): Boolean =
        cached != null && cachedToken == token &&
                SystemClock.elapsedRealtime() - fetchedAtElapsedMillis < REFRESH_INTERVAL_MILLIS

    suspend fun refresh(token: String) {
        if (token != cachedToken) {
            cached = null
            cachedToken = token
            _state.value = NaminoriState.Idle
        }
        if (cached == null) _state.value = NaminoriState.Loading
        try {
            val data = client.fetch(token)
            cached = data
            fetchedAtElapsedMillis = SystemClock.elapsedRealtime()
            _state.value = NaminoriState.Ready(data)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            Timber.w(error, "Naminori refresh failed")
            // With older data shown, a failed refresh keeps it.
            if (cached == null) _state.value = NaminoriState.Error
        }
    }

    companion object {
        /** New study time can appear at any moment; five minutes keeps the widget current. */
        private const val REFRESH_INTERVAL_MILLIS = 5 * 60 * 1000L
    }
}
