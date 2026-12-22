package com.example.data.repository

import com.example.data.local.PasswordHasher
import com.example.data.local.SessionPreferences
import com.example.data.local.ShreyankDao
import com.example.data.local.UserAccountEntity
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val profile: UserProfile) : AuthState
}

class AuthRepository(
    private val dao: ShreyankDao,
    private val prefs: SessionPreferences
) {
    val savedProfiles: Flow<List<UserProfile>> = dao.observeAccounts().map { accounts ->
        accounts.map { it.toDomain() }
    }

    val authState: Flow<AuthState> = combine(
        prefs.snapshot,
        dao.observeAccounts()
    ) { snapshot, accounts ->
        val uid = snapshot.activeUserId
        val guestProfile = UserProfile(
            id = GUEST_USER_ID,
            displayName = "Viewer",
            username = "guest",
            isGuest = true
        )
        when {
            uid.isNullOrBlank() || snapshot.isGuest -> AuthState.SignedIn(guestProfile)
            else -> {
                val found = accounts.firstOrNull { it.id == uid }
                if (found != null) {
                    AuthState.SignedIn(found.toDomain())
                } else {
                    AuthState.SignedIn(guestProfile)
                }
            }
        }
    }

    suspend fun signIn(username: String, password: String): Result<UserProfile> {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your username and password."))
        }
        val account = dao.findAccountByUsername(cleanUser)
            ?: return Result.failure(IllegalArgumentException("No local profile found for \"$cleanUser\"."))

        if (!PasswordHasher.verifyPassword(password, account.salt, account.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password or PIN."))
        }

        prefs.setActiveUser(account.id, isGuest = false)
        return Result.success(account.toDomain())
    }

    suspend fun register(
        displayName: String,
        username: String,
        password: String
    ): Result<UserProfile> {
        val cleanDisplay = displayName.trim()
        val cleanUser = username.trim().lowercase()
        if (cleanDisplay.length < 2) {
            return Result.failure(IllegalArgumentException("Display name must be at least 2 characters."))
        }
        if (cleanUser.length < 3 || !USERNAME_REGEX.matches(cleanUser)) {
            return Result.failure(IllegalArgumentException("Username must be 3+ letters, numbers, or underscores."))
        }
        if (password.length < 4) {
            return Result.failure(IllegalArgumentException("Password or PIN must be at least 4 characters."))
        }
        if (dao.findAccountByUsername(cleanUser) != null) {
            return Result.failure(IllegalArgumentException("Username \"$cleanUser\" is already taken."))
        }

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)
        val entity = UserAccountEntity(
            id = UUID.randomUUID().toString(),
            displayName = cleanDisplay,
            username = cleanUser,
            passwordHash = hash,
            salt = salt,
            createdAt = System.currentTimeMillis()
        )
        dao.insertAccount(entity)
        prefs.setActiveUser(entity.id, isGuest = false)
        return Result.success(entity.toDomain())
    }

    suspend fun continueAsGuest(): UserProfile {
        prefs.setActiveUser(GUEST_USER_ID, isGuest = true)
        return UserProfile(
            id = GUEST_USER_ID,
            displayName = "Guest Viewer",
            username = "guest",
            isGuest = true
        )
    }

    suspend fun updateDisplayName(userId: String, newName: String): Result<Unit> {
        val trimmed = newName.trim()
        if (trimmed.length < 2) {
            return Result.failure(IllegalArgumentException("Display name must be at least 2 characters."))
        }
        dao.updateDisplayName(userId, trimmed)
        return Result.success(Unit)
    }

    suspend fun signOut() {
        prefs.clearSession()
    }

    private fun UserAccountEntity.toDomain() = UserProfile(
        id = id,
        displayName = displayName,
        username = username,
        isGuest = false,
        createdAt = createdAt
    )

    companion object {
        const val GUEST_USER_ID = "local_guest"
        private val USERNAME_REGEX = Regex("^[a-z0-9_.-]+$")
    }
}
