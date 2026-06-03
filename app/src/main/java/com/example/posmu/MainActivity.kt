package com.example.posmu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.posmu.data.local.database.PosMuDatabase
import com.example.posmu.data.repository.PosMuRepository
import com.example.posmu.ui.cashier.CashierViewModel
import com.example.posmu.ui.theme.PosMuTheme
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.posmu.core.util.DummyData
import com.example.posmu.ui.navigation.MainContainer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = PosMuDatabase.getDatabase(this)
        val repository = PosMuRepository(database.productDao())

        // Seed dummy data if needed (for demo purposes)
        lifecycleScope.launch {
            if (repository.allProducts.first().isEmpty()) {
                DummyData.products.forEach { product ->
                    repository.insertProduct(product)
                }
            }
        }

        setContent {
            PosMuTheme {
                val navController = rememberNavController()
                val viewModel: CashierViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return CashierViewModel(repository) as T
                        }
                    }
                )
                
                MainContainer(
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}
