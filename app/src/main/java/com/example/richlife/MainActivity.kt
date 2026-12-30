// Made with claudOct by 1982/Hexcode
package com.example.richlife

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier

const val BUILT_BY = "1982/HEXCODE"

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startHorn()
        setContent {
            // İzin yanıtından sonra servis yeniden çağrılır, bildirim görünür.
            val permission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { startHorn() }
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {}
            }
        }
    }

    private fun startHorn() {
        startForegroundService(Intent(this, HornService::class.java))
    }
}
