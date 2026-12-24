package com.wave.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Profile(val id: Int, val name: String)

class ProfileSession(context: Context, val id: Int) {
    private val suffix = if (id == FIRST_PROFILE_ID) "" else "_$id"
    val settings = SettingsStore(context, "wave_settings$suffix")
    val repository by lazy { WaveRepository(WaveDatabase.create(context, "wave$suffix.db")) }
}

class ProfileManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("wave_profiles", Context.MODE_PRIVATE)
    private val mutableSessions = MutableStateFlow(loadSessions())
    private val mutableActive = MutableStateFlow(
        mutableSessions.value.firstOrNull { it.id == prefs.getInt(KEY_ACTIVE, FIRST_PROFILE_ID) }
            ?: mutableSessions.value.first()
    )
    val sessions: StateFlow<List<ProfileSession>> = mutableSessions.asStateFlow()
    val active: StateFlow<ProfileSession> = mutableActive.asStateFlow()

    private fun loadSessions(): List<ProfileSession> {
        val ids = prefs.getString(KEY_IDS, null)?.split(",")?.mapNotNull { it.toIntOrNull() }.orEmpty()
        return ids.ifEmpty { listOf(FIRST_PROFILE_ID) }.map { ProfileSession(context, it) }
    }

    fun create(name: String) {
        val id = prefs.getInt(KEY_NEXT_ID, FIRST_PROFILE_ID + 1)
        prefs.edit().putInt(KEY_NEXT_ID, id + 1).apply()
        val session = ProfileSession(context, id)
        session.settings.setNickname(name)
        update(mutableSessions.value + session, session)
    }

    fun switchTo(id: Int) {
        val session = mutableSessions.value.firstOrNull { it.id == id } ?: return
        update(mutableSessions.value, session)
    }

    suspend fun deleteActive() {
        val deleted = mutableActive.value
        val remaining = mutableSessions.value - deleted
        if (remaining.isEmpty()) return
        update(remaining, remaining.first())
        deleted.repository.clearAll()
        deleted.settings.reset()
    }

    private fun update(sessions: List<ProfileSession>, active: ProfileSession) {
        prefs.edit()
            .putString(KEY_IDS, sessions.joinToString(",") { it.id.toString() })
            .putInt(KEY_ACTIVE, active.id)
            .apply()
        mutableSessions.value = sessions
        mutableActive.value = active
    }

    private companion object {
        const val KEY_IDS = "profile_ids"
        const val KEY_ACTIVE = "active_profile"
        const val KEY_NEXT_ID = "next_profile_id"
    }
}

private const val FIRST_PROFILE_ID = 1
