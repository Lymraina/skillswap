package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.SkillSwapDatabase
import com.example.data.repository.SkillSwapRepository
import com.example.ui.SkillSwapApp
import com.example.ui.theme.SkillSwapTheme
import com.example.ui.viewmodel.SkillSwapViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = SkillSwapDatabase.getInstance(applicationContext)
        val repository = SkillSwapRepository(
            skillPostDao = database.skillPostDao(),
            swapRequestDao = database.swapRequestDao(),
            userProfileDao = database.userProfileDao()
        )

        setContent {
            SkillSwapTheme {
                val skillSwapViewModel: SkillSwapViewModel = viewModel(
                    factory = SkillSwapViewModel.factory(repository)
                )
                SkillSwapApp(viewModel = skillSwapViewModel)
            }
        }
    }
}
