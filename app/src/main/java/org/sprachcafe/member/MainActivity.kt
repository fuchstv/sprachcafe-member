package org.sprachcafe.member

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import org.sprachcafe.member.data.MemberPreferences
import org.sprachcafe.member.data.MemberProfile
import org.sprachcafe.member.ui.LoginScreen
import org.sprachcafe.member.ui.MemberCardScreen
import org.sprachcafe.member.ui.theme.SprachCafeMemberTheme

class MainActivity : ComponentActivity() {

    private lateinit var prefs: MemberPreferences
    private var currentProfile by mutableStateOf<MemberProfile?>(null)
    private var deepLinkToken by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = AndroidColor.TRANSPARENT,
                darkScrim = AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = AndroidColor.TRANSPARENT,
                darkScrim = AndroidColor.TRANSPARENT
            )
        )
        super.onCreate(savedInstanceState)

        prefs = MemberPreferences.getInstance(this)
        currentProfile = prefs.getProfile()
        deepLinkToken = extractTokenFromIntent(intent)

        checkForUpdates()

        setContent {
            SprachCafeMemberTheme {
                val activeProfile = currentProfile
                if (activeProfile != null) {
                    MemberCardScreen(
                        profile = activeProfile,
                        onProfileUpdated = { currentProfile = it },
                        onLogout = {
                            deepLinkToken = null
                            currentProfile = null
                        }
                    )
                } else {
                    LoginScreen(
                        initialToken = deepLinkToken,
                        onLoginSuccess = {
                            deepLinkToken = null
                            currentProfile = it
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val token = extractTokenFromIntent(intent)
        if (!token.isNullOrBlank()) {
            deepLinkToken = token
            currentProfile = null
        }
    }

    private fun extractTokenFromIntent(intent: Intent?): String? {
        val uri = intent?.data ?: return null
        return uri.getQueryParameter("token")
            ?: uri.lastPathSegment?.takeIf { it != "activate" }
    }

    private fun checkForUpdates() {
        try {
            val appUpdateManager = AppUpdateManagerFactory.create(this)
            val appUpdateInfoTask = appUpdateManager.appUpdateInfo
            appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                ) {
                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        AppUpdateType.IMMEDIATE,
                        this,
                        9001
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to check for updates", e)
        }
    }
    companion object {
        private const val TAG = "MainActivity"
    }
}
