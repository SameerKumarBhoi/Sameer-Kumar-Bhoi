package com.example.calculator.ui

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.data.CalculationRecord
import com.example.calculator.viewmodel.CalculatorViewModel

@Composable
fun ScientificCalculatorScreen(
    viewModel: CalculatorViewModel,
    onShowHistory: () -> Unit
) {
    val expr by viewModel.inputExpression.collectAsState()
    val preview by viewModel.previewResult.collectAsState()
    val isDegrees by viewModel.isDegrees.collectAsState()
    var isSciExpanded by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // --- Display Area ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Angle Mode Badge
                    SuggestionChip(
                        onClick = { viewModel.onToggleAngleUnit() },
                        label = {
                            Text(
                                text = if (isDegrees) "DEG" else "RAD",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { isSciExpanded = !isSciExpanded },
                            modifier = Modifier.testTag("toggle_scientific_btn")
                        ) {
                            Icon(
                                imageVector = if (isSciExpanded) Icons.Filled.ExpandLess else Icons.Filled.Science,
                                contentDescription = "Scientific keyboard toggle",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = onShowHistory,
                            modifier = Modifier.testTag("history_shortcut_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "History Log",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Expression and Preview
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    // Main input expression
                    Text(
                        text = expr.ifEmpty { "0" },
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.End
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calculator_expression_display")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Intermediate live preview
                    AnimatedVisibility(
                        visible = preview.isNotEmpty(),
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Text(
                            text = "= $preview",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.End
                            ),
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 4.dp)
                                .testTag("calculator_preview_display")
                        )
                    }
                }
            }
        }

        // --- Keyboard Controls ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Expanded Scientific Grid
            AnimatedVisibility(
                visible = isSciExpanded,
                enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SciButton("sin", "sin(", viewModel, Modifier.weight(1f))
                        SciButton("cos", "cos(", viewModel, Modifier.weight(1f))
                        SciButton("tan", "tan(", viewModel, Modifier.weight(1f))
                        SciButton("log", "log(", viewModel, Modifier.weight(1f))
                        SciButton("ln", "ln(", viewModel, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SciButton("asin", "asin(", viewModel, Modifier.weight(1f))
                        SciButton("acos", "acos(", viewModel, Modifier.weight(1f))
                        SciButton("atan", "atan(", viewModel, Modifier.weight(1f))
                        SciButton("√", "√", viewModel, Modifier.weight(1f))
                        SciButton("xʸ", "^", viewModel, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SciButton("π", "π", viewModel, Modifier.weight(1f))
                        SciButton("e", "e", viewModel, Modifier.weight(1f))
                        SciButton("n!", "!", viewModel, Modifier.weight(1f))
                    }
                }
            }

            // Core Standard Grid
            val normalRowModifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)
            Row(
                modifier = normalRowModifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ControlKey("C", btnColor = MaterialTheme.colorScheme.errorContainer, txtColor = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f).testTag("std_btn_c")) {
                    viewModel.onClear()
                }
                ControlKey("( )", btnColor = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.weight(1f).testTag("std_btn_parens")) {
                    viewModel.onAddParenthesis()
                }
                ControlKey("%", btnColor = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.weight(1f).testTag("std_btn_percent")) {
                    viewModel.onOperator("%")
                }
                ControlKey("/", btnColor = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.weight(1f).testTag("std_btn_div")) {
                    viewModel.onOperator("÷")
                }
            }

            Row(
                modifier = normalRowModifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DigitKey("7", viewModel, Modifier.weight(1f).testTag("std_btn_7"))
                DigitKey("8", viewModel, Modifier.weight(1f).testTag("std_btn_8"))
                DigitKey("9", viewModel, Modifier.weight(1f).testTag("std_btn_9"))
                ControlKey("×", btnColor = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.weight(1f).testTag("std_btn_mul")) {
                    viewModel.onOperator("×")
                }
            }

            Row(
                modifier = normalRowModifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DigitKey("4", viewModel, Modifier.weight(1f).testTag("std_btn_4"))
                DigitKey("5", viewModel, Modifier.weight(1f).testTag("std_btn_5"))
                DigitKey("6", viewModel, Modifier.weight(1f).testTag("std_btn_6"))
                ControlKey("−", btnColor = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.weight(1f).testTag("std_btn_sub")) {
                    viewModel.onOperator("−")
                }
            }

            Row(
                modifier = normalRowModifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DigitKey("1", viewModel, Modifier.weight(1f).testTag("std_btn_1"))
                DigitKey("2", viewModel, Modifier.weight(1f).testTag("std_btn_2"))
                DigitKey("3", viewModel, Modifier.weight(1f).testTag("std_btn_3"))
                ControlKey("+", btnColor = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.weight(1f).testTag("std_btn_add")) {
                    viewModel.onOperator("+")
                }
            }

            Row(
                modifier = normalRowModifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ControlKey("⌫", btnColor = MaterialTheme.colorScheme.tertiaryContainer, txtColor = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.weight(1f).testTag("std_btn_backspace")) {
                    viewModel.onBackspace()
                }
                DigitKey("0", viewModel, Modifier.weight(1f).testTag("std_btn_0"))
                DigitKey(".", viewModel, Modifier.weight(1f).testTag("std_btn_dot"))
                ControlKey("=", btnColor = MaterialTheme.colorScheme.primary, txtColor = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.weight(1f).testTag("calc_equals_btn")) {
                    viewModel.onEvaluate()
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

// Keypad Element Wrappers
@Composable
fun SciButton(
    label: String,
    insertValue: String,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .testTag("sci_btn_$label"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable {
                    if (insertValue == "^" || insertValue == "!") viewModel.onOperator(insertValue)
                    else if (insertValue == "π" || insertValue == "e") viewModel.onConstant(insertValue)
                    else viewModel.onFunction(insertValue)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DigitKey(
    digit: String,
    viewModel: CalculatorViewModel,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { viewModel.onDigit(digit) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = digit,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ControlKey(
    symbol: String,
    btnColor: Color,
    txtColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(16.dp),
        color = btnColor,
        tonalElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            val contentColor = if (txtColor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else txtColor
            Text(
                text = symbol,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

// Custom History & Favorites Bottom Sheet overlay
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HistoryBottomSheet(
    viewModel: CalculatorViewModel,
    onDismiss: () -> Unit
) {
    val history by viewModel.historyLog.collectAsState()
    val favorites by viewModel.favoritesLog.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0 = History, 1 = Bookmarked Formulas

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 550.dp)
                .padding(bottom = 16.dp)
        ) {
            // Header with tabs
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Recent Logs") },
                    icon = { Icon(Icons.Filled.History, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Favorites") },
                    icon = { Icon(Icons.Filled.Star, contentDescription = null) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val currentList = if (selectedTab == 0) history else favorites

            if (currentList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedTab == 0) Icons.Filled.HistoryToggleOff else Icons.Filled.StarOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(54.dp)
                        )
                        Text(
                            text = if (selectedTab == 0) "No recent equations found" else "No starred equations yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentList, key = { it.id }) { item ->
                        HistoryItemCard(
                            item = item,
                            onSelect = {
                                viewModel.onHistorySelected(item)
                                onDismiss()
                            },
                            onToggleStar = { viewModel.toggleFavorite(item) },
                            onDelete = { viewModel.deleteHistoryItem(item) },
                            modifier = Modifier.animateItemPlacement()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Clear all action
            if (selectedTab == 0 && history.isNotEmpty()) {
                TextButton(
                    onClick = { viewModel.clearAllHistory() },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("clear_all_history_btn")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear All History", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun HistoryItemCard(
    item: CalculationRecord,
    onSelect: () -> Unit,
    onToggleStar: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("history_item_${item.id}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.expression,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "= ${item.result}",
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onToggleStar) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Filled.StarOutline,
                        contentDescription = "Star Equation",
                        tint = if (item.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete from Log",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}
