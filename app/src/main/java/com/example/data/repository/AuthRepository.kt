package com.example.data.repository

import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.local.UserPreferencesDataStore
import com.example.domain.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

sealed interface AuthResult {
    data class Success(val user: UserEntity) : AuthResult
    data class Error(val message: String) : AuthResult
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AuthRepository(
    private val userDao: UserDao,
    private val preferences: UserPreferencesDataStore
) {
    val currentUser: Flow<UserEntity?> = preferences.preferencesFlow.flatMapLatest { prefs ->
        val uid = prefs.activeUserId
        if (uid.isNullOrBlank()) flowOf(null) else userDao.observeById(uid)
    }

    suspend fun ensureGuestOrSession(): UserEntity? {
        val prefs = preferences.preferencesFlow.first()
        val uid = prefs.activeUserId
        return if (!uid.isNullOrBlank()) userDao.getById(uid) else null
    }

    suspend fun register(
        usernameRaw: String,
        displayNameRaw: String,
        passwordRaw: String
    ): AuthResult {
        val username = usernameRaw.trim().lowercase()
        val displayName = displayNameRaw.trim()
        if (username.length < 3 || !username.all { it.isLetterOrDigit() || it == '_' }) {
            return AuthResult.Error("Username minimal 3 karakter (huruf, angka, atau garis bawah).")
        }
        if (displayName.length < 2) {
            return AuthResult.Error("Nama lengkap minimal 2 karakter.")
        }
        if (passwordRaw.length < 6) {
            return AuthResult.Error("Kata sandi minimal 6 karakter.")
        }
        if (userDao.getByUsername(username) != null) {
            return AuthResult.Error("Username '$username' sudah terdaftar. Silakan pilih username lain.")
        }

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(passwordRaw, salt)
        val user = UserEntity(
            id = UUID.randomUUID().toString(),
            username = username,
            displayName = displayName,
            passwordHash = hash,
            salt = salt
        )
        userDao.insert(user)
        preferences.setActiveUserId(user.id)
        return AuthResult.Success(user)
    }

    suspend fun login(usernameRaw: String, passwordRaw: String): AuthResult {
        val username = usernameRaw.trim().lowercase()
        if (username.isBlank() || passwordRaw.isBlank()) {
            return AuthResult.Error("Masukkan username dan kata sandi.")
        }
        val user = userDao.getByUsername(username)
            ?: return AuthResult.Error("Akun dengan username '$username' tidak ditemukan.")
        val valid = PasswordHasher.verifyPassword(passwordRaw, user.salt, user.passwordHash)
        if (!valid) {
            return AuthResult.Error("Kata sandi salah. Silakan periksa kembali.")
        }
        preferences.setActiveUserId(user.id)
        return AuthResult.Success(user)
    }

    suspend fun continueAsGuest(): UserEntity {
        val guestUsername = "sahabat_tamu"
        val existing = userDao.getByUsername(guestUsername)
        val user = if (existing != null) {
            existing
        } else {
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword("sahlim_guest_local", salt)
            UserEntity(
                id = "guest_local_sahlim",
                username = guestUsername,
                displayName = "Sahabat Muslim",
                passwordHash = hash,
                salt = salt
            ).also { userDao.insert(it) }
        }
        preferences.setActiveUserId(user.id)
        return user
    }

    suspend fun logout() {
        preferences.setActiveUserId(null)
    }

    suspend fun updateDisplayName(userId: String, newName: String): Result<Unit> {
        val trimmed = newName.trim()
        if (trimmed.length < 2) return Result.failure(IllegalArgumentException("Nama minimal 2 karakter."))
        userDao.updateDisplayName(userId, trimmed)
        return Result.success(Unit)
    }

    suspend fun updateAvatar(userId: String, uri: String?) {
        userDao.updateAvatar(userId, uri)
    }

    suspend fun updateUserLocation(userId: String, city: String, lat: Double, lon: Double) {
        userDao.updateLocation(userId, city, lat, lon)
    }
}
