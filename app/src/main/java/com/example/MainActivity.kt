package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BillCollectApp
import com.example.ui.theme.BillCollectTheme
import com.example.viewmodel.BillCollectViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#0B2545")),
            navigationBarStyle = SystemBarStyle.light(
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#FFFFFF")
            )
        )
        setContent {
            BillCollectTheme {
                val vm: BillCollectViewModel = viewModel()
                BillCollectApp(viewModel = vm)
            }
        }
    }
}
