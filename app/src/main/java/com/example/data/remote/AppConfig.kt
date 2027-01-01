package com.example.data.remote

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig

object AppConfig {
    private fun String.cleanSecret(): String {
        val trimmed = trim().trim('"')
        return if (trimmed.isEmpty() || trimmed.startsWith("YOUR_")) "" else trimmed
    }

    val supabaseUrl: String
        get() = BuildConfig.SUPABASE_URL.cleanSecret()
            .trimEnd('/')
            .removeSuffix("/rest/v1")
            .trimEnd('/')

    val supabaseAnonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.cleanSecret()

    val zenoPayApiKey: String
        get() = BuildConfig.ZENOPAY_API_KEY.cleanSecret()

    val adminAllowedEmails: Set<String>
        get() = BuildConfig.ADMIN_ALLOWED_EMAILS.cleanSecret()
            .split(',')
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()

    val isSupabaseConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") && supabaseAnonKey.isNotEmpty()

    val isZenoPayConfigured: Boolean
        get() = zenoPayApiKey.isNotEmpty()

    fun publicBearerHeader(): String? {
        val key = supabaseAnonKey
        if (key.isEmpty() || key.startsWith("sb_publishable_")) return null
        return "Bearer $key"
    }

    fun supabaseBaseUrlWithSlash(): String = "$supabaseUrl/"

    fun isSafeExternalUrl(rawUrl: String?): Boolean {
        if (rawUrl.isNullOrBlank()) return false
        val uri = try {
            Uri.parse(rawUrl.trim())
        } catch (_: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase() ?: return false
        return (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
    }

    fun openSafeExternalUrl(context: Context, rawUrl: String?): Boolean {
        if (!isSafeExternalUrl(rawUrl)) return false
        val uri = Uri.parse(rawUrl!!.trim())
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun isAdminEmailAllowed(email: String): Boolean {
        val allowlist = adminAllowedEmails
        if (allowlist.isEmpty()) return true
        return email.trim().lowercase() in allowlist
    }
}
