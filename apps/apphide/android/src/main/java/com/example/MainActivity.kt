package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.dexstudio.core.shareddata.CoreRepository
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.example.ui.screen.VaultLoginScreen
import org.koin.android.ext.android.inject
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
  private val repository: CoreRepository by inject()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    var data by mutableStateOf("Loading...")
    lifecycleScope.launch {
        data = repository.getAppConfig()
    }

    setContent {
      DeXStudioTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
          Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
              VaultLoginScreen(onLoginSuccess = {
                  data = "Vault Unlocked!"
              })
          }
        }
      }
    }
  }
}

