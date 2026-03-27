package com.gitjot.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

/**
 * Manages authentication tokens and user preferences securely using EncryptedSharedPreferences.
 *
 * Note: Migrating from DataStore to EncryptedSharedPreferences will cause existing users
 * to be logged out as the storage location changes. This is a security improvement.
 */
class TokenManager(private val context: Context) {
    
    companion object {
        internal const val PREFS_NAME = "secure_auth_prefs"
        private const val TOKEN_KEY = "github_token"
        private const val USER_ID_KEY = "user_id"
        private const val ONBOARDING_COMPLETE_KEY = "onboarding_complete"
    }

    // Lazy initialization prevents immediate crash on startup if Keystore is unavailable
    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    private val sharedPreferences: SharedPreferences by lazy {
        try {
            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            // Propagate exception with context so it can be debugged,
            // but wrapped to indicate it's a crypto/storage init failure.
            throw IllegalStateException("Failed to initialize encrypted storage", e)
        }
    }
    
    suspend fun saveToken(token: String) {
        withContext(Dispatchers.IO) {
            // Use commit() for synchronous write to ensure data is persisted and encrypted before returning
            sharedPreferences.edit().putString(TOKEN_KEY, token).commit()
        }
    }
    
    suspend fun saveUserId(userId: String) {
        withContext(Dispatchers.IO) {
            sharedPreferences.edit().putString(USER_ID_KEY, userId).commit()
        }
    }
    
    fun getTokenFlow(): Flow<String?> = callbackFlow {
        val prefs = try {
            sharedPreferences
        } catch (e: Exception) {
            // If we can't get prefs, we can't emit anything. Close the flow with error.
            close(e)
            return@callbackFlow
        }

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, key ->
            if (key == TOKEN_KEY) {
                trySend(p.getString(TOKEN_KEY, null))
            }
        }

        // Emit initial value
        trySend(prefs.getString(TOKEN_KEY, null))

        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.flowOn(Dispatchers.IO)

    fun getOnboardingCompleteFlow(): Flow<Boolean> = callbackFlow {
        val prefs = try {
            sharedPreferences
        } catch (e: Exception) {
            close(e)
            return@callbackFlow
        }

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { p, key ->
            if (key == ONBOARDING_COMPLETE_KEY) {
                trySend(p.getBoolean(ONBOARDING_COMPLETE_KEY, false))
            }
        }

        // Emit initial value
        trySend(prefs.getBoolean(ONBOARDING_COMPLETE_KEY, false))

        prefs.registerOnSharedPreferenceChangeListener(listener)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }.flowOn(Dispatchers.IO)

    suspend fun setOnboardingComplete(isComplete: Boolean) {
        withContext(Dispatchers.IO) {
            sharedPreferences.edit().putBoolean(ONBOARDING_COMPLETE_KEY, isComplete).commit()
        }
    }
    
    fun getToken(): String? {
        return try {
            sharedPreferences.getString(TOKEN_KEY, null)
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun clearToken() {
        withContext(Dispatchers.IO) {
            try {
                sharedPreferences.edit()
                    .remove(TOKEN_KEY)
                    .remove(USER_ID_KEY)
                    .commit()
            } catch (e: Exception) {
                // Ignore clean-up errors
            }
        }
    }
}
