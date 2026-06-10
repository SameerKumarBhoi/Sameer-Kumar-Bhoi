package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.calculator.data.AppDatabase
import com.example.calculator.data.CalculationRepository
import com.example.calculator.ui.HistoryBottomSheet
import com.example.calculator.ui.ScientificCalculatorScreen
import com.example.calculator.ui.SolversScreen
import com.example.calculator.ui.UnitConverterScreen
import com.example.calculator.viewmodel.CalculatorViewModel
import com.example.calculator.viewmodel.CalculatorViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core Database & Repository setups
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = CalculationRepository(database.calculationDao())
        
        // Safe factory-backed ViewModel retrieval
        val viewModel = ViewModelProvider(
            this,
            CalculatorViewModelFactory(application, repository)
        )[CalculatorViewModel::class.java]

        setContent {
            MyApplicationTheme {
                var selectedTab by remember { mutableStateOf(0) }
                var showHistorySheet by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("main_bottom_nav_bar")
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Calculate,
                                        contentDescription = "Scientific Calculator View"
                                    )
                                },
                                label = { Text("Calculator", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("tab_calculator")
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Sync,
                                        contentDescription = "Unit Converter View"
                                    )
                                },
                                label = { Text("Converter", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("tab_converter")
                            )
                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.Functions,
                                        contentDescription = "Engineering Helper Solvers"
                                    )
                                },
                                label = { Text("Solvers", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("tab_solvers")
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        // Responsive constraint boundary for table/widescreen ergonomics
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 600.dp)
                                .align(Alignment.TopCenter)
                        ) {
                            when (selectedTab) {
                                0 -> ScientificCalculatorScreen(
                                    viewModel = viewModel,
                                    onShowHistory = { showHistorySheet = true }
                                )
                                1 -> UnitConverterScreen(viewModel = viewModel)
                                2 -> SolversScreen(viewModel = viewModel)
                            }
                        }
                    }

                    if (showHistorySheet) {
                        HistoryBottomSheet(
                            viewModel = viewModel,
                            onDismiss = { showHistorySheet = false }
                        )
                    }
                }
            }
        }
    }
}
