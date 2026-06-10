package com.example.calculator.ui

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.viewmodel.CalculatorViewModel

@Composable
fun SolversScreen(viewModel: CalculatorViewModel) {
    var expandedSolver by remember { mutableStateOf(0) } // 0 = Quadratic, 1 = Ohm, 2 = Triangle

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Formula Solvers",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        // --- 1. Quadratic Equation Solver ---
        SolverExpandableCard(
            title = "Quadratic Solver (ax² + bx + c = 0)",
            icon = Icons.Filled.Functions,
            isExpanded = expandedSolver == 0,
            onExpandToggle = { expandedSolver = 0 }
        ) {
            val a by viewModel.quadA.collectAsState()
            val b by viewModel.quadB.collectAsState()
            val c by viewModel.quadC.collectAsState()
            val result by viewModel.quadResult.collectAsState()

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = a,
                        onValueChange = { viewModel.quadA.value = it.take(6) },
                        label = { Text("a") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("quad_input_a")
                    )
                    OutlinedTextField(
                        value = b,
                        onValueChange = { viewModel.quadB.value = it.take(6) },
                        label = { Text("b") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("quad_input_b")
                    )
                    OutlinedTextField(
                        value = c,
                        onValueChange = { viewModel.quadC.value = it.take(6) },
                        label = { Text("c") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("quad_input_c")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.solveQuadratic() },
                        modifier = Modifier.weight(1f).testTag("quad_solve_btn")
                    ) {
                        Text("Calculate Roots")
                    }
                    OutlinedButton(
                        onClick = { viewModel.clearQuadratic() },
                        modifier = Modifier.weight(1f).testTag("quad_clear_btn")
                    ) {
                        Text("Clear")
                    }
                }

                if (result.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(14.dp).testTag("quad_result_view")
                        )
                    }
                }
            }
        }

        // --- 2. Ohm's Law Solver ---
        SolverExpandableCard(
            title = "Ohm's Law Solver (V = I × R)",
            icon = Icons.Filled.ElectricBolt,
            isExpanded = expandedSolver == 1,
            onExpandToggle = { expandedSolver = 1 }
        ) {
            val v by viewModel.ohmV.collectAsState()
            val i by viewModel.ohmI.collectAsState()
            val r by viewModel.ohmR.collectAsState()
            val result by viewModel.ohmResult.collectAsState()

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Provide any 2 values to calculate the 3rd.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = v,
                    onValueChange = { viewModel.ohmV.value = it },
                    label = { Text("Voltage (V) in Volts") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ohm_input_v")
                )

                OutlinedTextField(
                    value = i,
                    onValueChange = { viewModel.ohmI.value = it },
                    label = { Text("Current (I) in Amps") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ohm_input_i")
                )

                OutlinedTextField(
                    value = r,
                    onValueChange = { viewModel.ohmR.value = it },
                    label = { Text("Resistance (R) in Ohms (Ω)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ohm_input_r")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.solveOhm() },
                        modifier = Modifier.weight(1f).testTag("ohm_solve_btn")
                    ) {
                        Text("Solve Formula")
                    }
                    OutlinedButton(
                        onClick = { viewModel.clearOhm() },
                        modifier = Modifier.weight(1f).testTag("ohm_clear_btn")
                    ) {
                        Text("Clear")
                    }
                }

                if (result.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(14.dp).testTag("ohm_result_view")
                        )
                    }
                }
            }
        }

        // --- 3. Right Triangle Trigonometry Solver ---
        SolverExpandableCard(
            title = "Right Triangle Calculator",
            icon = Icons.Filled.SquareFoot,
            isExpanded = expandedSolver == 2,
            onExpandToggle = { expandedSolver = 2 }
        ) {
            val sA by viewModel.triA.collectAsState()
            val sB by viewModel.triB.collectAsState()
            val sC by viewModel.triC.collectAsState()
            val result by viewModel.triResult.collectAsState()

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Solves right angles (C=90°). Provide 2 sides (a, b, or c) to compute others and angles A and B.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = sA,
                    onValueChange = { viewModel.triA.value = it },
                    label = { Text("Side a (Opposite)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("tri_input_a")
                )

                OutlinedTextField(
                    value = sB,
                    onValueChange = { viewModel.triB.value = it },
                    label = { Text("Side b (Adjacent)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("tri_input_b")
                )

                OutlinedTextField(
                    value = sC,
                    onValueChange = { viewModel.triC.value = it },
                    label = { Text("Side c (Hypotenuse)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("tri_input_c")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { viewModel.solveTriangle() },
                        modifier = Modifier.weight(1f).testTag("tri_solve_btn")
                    ) {
                        Text("Calculate Triangle")
                    }
                    OutlinedButton(
                        onClick = { viewModel.clearTriangle() },
                        modifier = Modifier.weight(1f).testTag("tri_clear_btn")
                    ) {
                        Text("Clear")
                    }
                }

                if (result.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier.padding(14.dp).testTag("tri_result_view")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SolverExpandableCard(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onExpandToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 1.dp else 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandToggle() }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                content()
            }
        }
    }
}
