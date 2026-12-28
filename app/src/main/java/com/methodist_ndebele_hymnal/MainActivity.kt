package com.methodist_ndebele_hymnal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.methodist_ndebele_hymnal.ui.navigation.MainApp
import com.methodist_ndebele_hymnal.ui.theme.NdebeleHymnalTheme
import com.methodist_ndebele_hymnal.ui.viewmodel.HymnViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: HymnViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences by viewModel.readerPreferences.collectAsStateWithLifecycle()

            NdebeleHymnalTheme(themeMode = preferences.themeMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainApp(viewModel = viewModel)
                }
            }
        }
    }
}
