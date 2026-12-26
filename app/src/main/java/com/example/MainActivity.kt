package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.IslaDinamicaRoot
import com.example.ui.theme.IslaDinamicaTheme
import com.example.ui.viewmodel.IslandViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val app = application as IslaDinamicaApp
        val viewModel = ViewModelProvider(
            this,
            IslandViewModel.factory(app.repository, app.deviceController)
        )[IslandViewModel::class.java]

        setContent {
            IslaDinamicaTheme {
                IslaDinamicaRoot(viewModel = viewModel)
            }
        }
    }
}
