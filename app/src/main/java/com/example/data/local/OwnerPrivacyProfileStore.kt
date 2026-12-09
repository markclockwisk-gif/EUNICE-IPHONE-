package com.example.data.local

import android.content.Context
import android.util.Base64
import com.example.data.model.OwnerPrivacyProfile
import java.security.MessageDigest
import java.security.SecureRandom

interface OwnerPrivacyProfileStore {
    fun loadProfile(): OwnerPrivacyProfile
    fun saveProfile(profile: OwnerPrivacyProfile)
    fun clearProfile()
    fun hasOwnerPasscode(): Boolean
    fun setOwnerPasscode(passcode: String)
    fun verifyOwnerPasscode(passcode: String): Boolean
}

class SharedPrefsOwnerPrivacyProfileStore(
    context: Context
) : OwnerPrivacyProfileStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadProfile(): OwnerPrivacyProfile {
        if (!prefs.getBoolean(KEY_PROFILE_CONFIGURED, false)) {
            return OwnerPrivacyProfile()
        }
        return OwnerPrivacyProfile(
            name = prefs.getString(KEY_NAME, "") ?: "",
            lastName = prefs.getString(KEY_LAST_NAME, "") ?: "",
            address = prefs.getString(KEY_ADDRESS, "") ?: "",
            contactNumber = prefs.getString(KEY_CONTACT, "") ?: "",
            facebook = prefs.getString(KEY_FACEBOOK, "") ?: "",
            region = prefs.getString(KEY_REGION, "") ?: "",
            country = prefs.getString(KEY_COUNTRY, "") ?: "",
            timezone = prefs.getString(KEY_TIMEZONE, "") ?: "",
            gender = prefs.getString(KEY_GENDER, "") ?: "",
            updatedAtFormatted = prefs.getString(KEY_UPDATED_AT, "") ?: ""
        )
    }

    override fun saveProfile(profile: OwnerPrivacyProfile) {
        prefs.edit().apply {
            putBoolean(KEY_PROFILE_CONFIGURED, true)
            putString(KEY_NAME, profile.name)
            putString(KEY_LAST_NAME, profile.lastName)
            putString(KEY_ADDRESS, profile.address)
            putString(KEY_CONTACT, profile.contactNumber)
            putString(KEY_FACEBOOK, profile.facebook)
            putString(KEY_REGION, profile.region)
            putString(KEY_COUNTRY, profile.country)
            putString(KEY_TIMEZONE, profile.timezone)
            putString(KEY_GENDER, profile.gender)
            putString(KEY_UPDATED_AT, profile.updatedAtFormatted)
            apply()
        }
    }

    override fun clearProfile() {
        prefs.edit().apply {
            putBoolean(KEY_PROFILE_CONFIGURED, false)
            remove(KEY_NAME)
            remove(KEY_LAST_NAME)
            remove(KEY_ADDRESS)
            remove(KEY_CONTACT)
            remove(KEY_FACEBOOK)
            remove(KEY_REGION)
            remove(KEY_COUNTRY)
            remove(KEY_TIMEZONE)
            remove(KEY_GENDER)
            remove(KEY_UPDATED_AT)
            apply()
        }
    }

    override fun hasOwnerPasscode(): Boolean {
        val hash = prefs.getString(KEY_PASSCODE_HASH, null)
        val salt = prefs.getString(KEY_PASSCODE_SALT, null)
        return !hash.isNullOrEmpty() && !salt.isNullOrEmpty()
    }

    override fun setOwnerPasscode(passcode: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = hashPasscode(passcode, salt)
        prefs.edit().apply {
            putString(KEY_PASSCODE_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            putString(KEY_PASSCODE_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            apply()
        }
    }

    override fun verifyOwnerPasscode(passcode: String): Boolean {
        val encodedSalt = prefs.getString(KEY_PASSCODE_SALT, null) ?: return false
        val encodedHash = prefs.getString(KEY_PASSCODE_HASH, null) ?: return false
        val salt = runCatching { Base64.decode(encodedSalt, Base64.NO_WRAP) }.getOrNull() ?: return false
        val expectedHash = runCatching { Base64.decode(encodedHash, Base64.NO_WRAP) }.getOrNull() ?: return false
        val candidateHash = hashPasscode(passcode, salt)
        return MessageDigest.isEqual(expectedHash, candidateHash)
    }

    private fun hashPasscode(passcode: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(passcode.toByteArray(Charsets.UTF_8))
        return digest.digest()
    }

    private companion object {
        const val PREFS_NAME = "eunice_owner_privacy_profile_prefs"
        const val KEY_PROFILE_CONFIGURED = "owner_profile_configured_v2"
        const val KEY_NAME = "owner_name"
        const val KEY_LAST_NAME = "owner_last_name"
        const val KEY_ADDRESS = "owner_address"
        const val KEY_FACEBOOK = "owner_facebook"
        const val KEY_REGION = "owner_region"
        const val KEY_CONTACT = "owner_contact_number"
        const val KEY_COUNTRY = "owner_country"
        const val KEY_TIMEZONE = "owner_timezone"
        const val KEY_GENDER = "owner_gender"
        const val KEY_UPDATED_AT = "owner_profile_updated_at"
        const val KEY_PASSCODE_SALT = "owner_passcode_salt"
        const val KEY_PASSCODE_HASH = "owner_passcode_hash"
    }
}
