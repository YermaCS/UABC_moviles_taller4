package com.example.taller4

import com.example.taller4.Model.data.AppDatabase
import com.example.taller4.ViewModel.JugadoresViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import com.example.taller4.View.JugadoresScreen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(applicationContext)
        val dao = db.jugadorDao()

        setContent {
            val mViewModel: JugadoresViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return JugadoresViewModel(dao) as T
                    }
                }
            )
            JugadoresScreen(mViewModel)
        }
    }
}