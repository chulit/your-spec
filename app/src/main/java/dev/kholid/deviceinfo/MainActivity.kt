package dev.kholid.deviceinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.kholid.deviceinfo.ui.MainScreen
import dev.kholid.deviceinfo.ui.theme.DeviceInfoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val repository = (application as DeviceInfoApp).container.deviceRepository

        setContent {
            DeviceInfoTheme {
                MainScreen(repository = repository)
            }
        }
    }
}
