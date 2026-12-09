package com.evmap.mobileapp.app

import android.os.Bundle
import android.content.Context
import android.content.res.Configuration
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.evmap.mobileapp.core.data.session.TokenStore
import dagger.hilt.android.AndroidEntryPoint
import feature.auth.AuthFeature
import feature.feed.FeedFeature
import javax.inject.Inject
import core.designsystem.AppTheme
import core.designsystem.EveningColors

/** Tworzy ekran i graf nawigacji odpowiedni dla bieżącego stanu sesji Androida. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var tokenStore: TokenStore

    /** Ustawia angielską lokalizację zasobów używanych przez aktywność. */
    override fun attachBaseContext(newBase: Context) {
        val configuration = Configuration(newBase.resources.configuration)
        configuration.setLocale(Locale.ENGLISH)
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    /** Inicjuje ekran i obserwację sesji po utworzeniu aktywności. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(EveningColors.Background.toArgb()),
        )
        setContent {
            AppTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = EveningColors.Background) {
                    val session by tokenStore.sessions.collectAsStateWithLifecycle()
                    key(session?.userId) {
                        val startDestination = if (session == null) AuthFeature.route else FeedFeature.route
                        app.NavGraph(navController = rememberNavController(), startDestination = startDestination)
                    }
                }
            }
        }
    }
}
