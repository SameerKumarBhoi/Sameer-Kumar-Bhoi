package com.example.calculator.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.calculator.data.AppDatabase
import com.example.calculator.data.CalculationRecord
import com.example.calculator.data.CalculationRepository
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.engine.unit.Category
import com.example.calculator.engine.unit.ConversionUnit
import com.example.calculator.engine.unit.UnitConverter
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

class CalculatorViewModel(
    application: Application,
    private val repository: CalculationRepository
) : AndroidViewModel(application) {

    // --- Calculator State ---
    private val _inputExpression = MutableStateFlow("")
    val inputExpression: StateFlow<String> = _inputExpression.asStateFlow()

    private val _isDegrees = MutableStateFlow(true)
    val isDegrees: StateFlow<Boolean> = _isDegrees.asStateFlow()

    private val _previewResult = MutableStateFlow("")
    val previewResult: StateFlow<String> = _previewResult.asStateFlow()

    val historyLog: StateFlow<List<CalculationRecord>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritesLog: StateFlow<List<CalculationRecord>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Automatically evaluate when input or angle mode changes to show live previews
        _inputExpression
            .combine(_isDegrees) { expr, degrees -> Pair(expr, degrees) }
            .onEach { (expr, degrees) ->
                if (expr.isEmpty()) {
                    _previewResult.value = ""
                } else {
                    try {
                        val engine = CalculatorEngine(degrees)
                        val res = engine.evaluate(expr)
                        _previewResult.value = formatResult(res)
                    } catch (e: Exception) {
                        _previewResult.value = "" // Don't show messy syntax errors during typing
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onDigit(char: String) {
        _inputExpression.value += char
    }

    fun onOperator(op: String) {
        val current = _inputExpression.value
        if (current.isNotEmpty()) {
            val lastChar = current.last()
            // Avoid duplicate basic operators next to each other
            if ((lastChar == '+' || lastChar == '-' || lastChar == '×' || lastChar == '÷' || lastChar == '^') &&
                (op == "+" || op == "-" || op == "×" || op == "÷" || op == "^")
            ) {
                _inputExpression.value = current.dropLast(1) + op
                return
            }
        }
        _inputExpression.value += op
    }

    fun onFunction(func: String) {
        _inputExpression.value += func
    }

    fun onConstant(constant: String) {
        _inputExpression.value += constant
    }

    fun onClear() {
        _inputExpression.value = ""
        _previewResult.value = ""
    }

    fun onBackspace() {
        val current = _inputExpression.value
        if (current.isNotEmpty()) {
            // Smart backspace for functions (e.g. backspacing "sin(" removes the function)
            val functions = listOf("sin(", "cos(", "tan(", "log(", "ln(", "sqrt(", "asin(", "acos(", "atan(")
            val matchedFunc = functions.firstOrNull { current.endsWith(it) }
            if (matchedFunc != null) {
                _inputExpression.value = current.dropLast(matchedFunc.length)
            } else {
                _inputExpression.value = current.dropLast(1)
            }
        }
    }

    fun onAddParenthesis() {
        val expr = _inputExpression.value
        if (expr.isEmpty()) {
            _inputExpression.value += "("
            return
        }
        val openCount = expr.count { it == '(' }
        val closeCount = expr.count { it == ')' }
        val last = expr.last()

        val canClose = last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '%' || last == '!'
        if (openCount > closeCount && canClose) {
            _inputExpression.value += ")"
        } else {
            _inputExpression.value += "("
        }
    }

    fun onToggleAngleUnit() {
        _isDegrees.value = !_isDegrees.value
    }

    fun onEvaluate() {
        val expr = _inputExpression.value
        if (expr.trim().isEmpty()) return
        try {
            val engine = CalculatorEngine(_isDegrees.value)
            val res = engine.evaluate(expr)
            val formatted = formatResult(res)

            // Save to database
            viewModelScope.launch {
                repository.insert(CalculationRecord(expression = expr, result = formatted))
            }

            _inputExpression.value = formatted
            _previewResult.value = ""
        } catch (e: ArithmeticException) {
            _previewResult.value = e.message ?: "Arithmetic Error"
        } catch (e: Exception) {
            _previewResult.value = "Syntax Error"
        }
    }

    fun onHistorySelected(record: CalculationRecord) {
        _inputExpression.value = record.expression
    }

    fun toggleFavorite(record: CalculationRecord) {
        viewModelScope.launch {
            repository.update(record.copy(isFavorite = !record.isFavorite))
        }
    }

    fun deleteHistoryItem(record: CalculationRecord) {
        viewModelScope.launch {
            repository.deleteById(record.id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    private fun formatResult(num: Double): String {
        if (num.isNaN()) return "Error"
        if (num.isInfinite()) return "Infinity"
        val formatted = if (abs(num - num.roundToLong()) < 1e-11) {
            num.roundToLong().toString()
        } else {
            // Safe format avoiding exponential notation for normal values
            val precision = 8
            val raw = String.format("%.${precision}f", num).trimEnd('0').trimEnd('.')
            if (raw == "-0") "0" else raw
        }
        return formatted
    }


    // --- Unit Converter State ---
    private val _selectedConverterCategory = MutableStateFlow(Category.LENGTH)
    val selectedConverterCategory: StateFlow<Category> = _selectedConverterCategory.asStateFlow()

    private val _fromUnit = MutableStateFlow(UnitConverter.categories[Category.LENGTH]!![0])
    val fromUnit: StateFlow<ConversionUnit> = _fromUnit.asStateFlow()

    private val _toUnit = MutableStateFlow(UnitConverter.categories[Category.LENGTH]!![1])
    val toUnit: StateFlow<ConversionUnit> = _toUnit.asStateFlow()

    private val _converterInputValue = MutableStateFlow("1")
    val converterInputValue: StateFlow<String> = _converterInputValue.asStateFlow()

    private val _converterOutputValue = MutableStateFlow("1000")
    val converterOutputValue: StateFlow<String> = _converterOutputValue.asStateFlow()

    init {
        // Automatically calculate conversion when factors change
        combine(
            _selectedConverterCategory,
            _fromUnit,
            _toUnit,
            _converterInputValue
        ) { category, from, to, input ->
            Quadruple(category, from, to, input)
        }.onEach { (category, from, to, input) ->
            if (input.isEmpty()) {
                _converterOutputValue.value = ""
                return@onEach
            }
            try {
                val parsedValue = input.toDoubleOrNull()
                if (parsedValue != null) {
                    val result = UnitConverter.convert(parsedValue, from, to, category)
                    _converterOutputValue.value = formatResult(result)
                } else {
                    _converterOutputValue.value = "Invalid input"
                }
            } catch (e: Exception) {
                _converterOutputValue.value = "Error"
            }
        }.launchIn(viewModelScope)
    }

    fun onConverterCategorySelected(category: Category) {
        _selectedConverterCategory.value = category
        val list = UnitConverter.categories[category] ?: return
        _fromUnit.value = list[0]
        _toUnit.value = if (list.size > 1) list[1] else list[0]
    }

    fun onFromUnitSelected(unit: ConversionUnit) {
        _fromUnit.value = unit
    }

    fun onToUnitSelected(unit: ConversionUnit) {
        _toUnit.value = unit
    }

    fun onConverterInputValueChanged(input: String) {
        val sanitized = input.filter { it.isDigit() || it == '.' || it == '-' }
        _converterInputValue.value = sanitized
    }

    fun onSwapUnits() {
        val temp = _fromUnit.value
        _fromUnit.value = _toUnit.value
        _toUnit.value = temp
    }


    // --- Engineering Solvers State ---
    // Quadratic Solver
    var quadA = MutableStateFlow("")
        private set
    var quadB = MutableStateFlow("")
        private set
    var quadC = MutableStateFlow("")
        private set
    private val _quadResult = MutableStateFlow("")
    val quadResult: StateFlow<String> = _quadResult.asStateFlow()

    fun solveQuadratic() {
        val aVal = quadA.value.toDoubleOrNull() ?: 1.0
        val bVal = quadB.value.toDoubleOrNull() ?: 0.0
        val cVal = quadC.value.toDoubleOrNull() ?: 0.0

        if (aVal == 0.0) {
            if (bVal == 0.0) {
                _quadResult.value = "No solution (trivial)"
            } else {
                val x = -cVal / bVal
                _quadResult.value = "Linear Equation:\nx = ${formatResult(x)}"
            }
            return
        }

        val discriminant = bVal * bVal - 4.0 * aVal * cVal
        if (discriminant > 0.0) {
            val r1 = (-bVal + sqrt(discriminant)) / (2.0 * aVal)
            val r2 = (-bVal - sqrt(discriminant)) / (2.0 * aVal)
            _quadResult.value = "Two real roots:\nx₁ = ${formatResult(r1)}\nx₂ = ${formatResult(r2)}"
        } else if (abs(discriminant) < 1e-12) {
            val r = -bVal / (2.0 * aVal)
            _quadResult.value = "One double root:\nx = ${formatResult(r)}"
        } else {
            val realPart = -bVal / (2.0 * aVal)
            val imagPart = sqrt(-discriminant) / (2.0 * aVal)
            _quadResult.value = "Complex roots:\nx₁ = ${formatResult(realPart)} + ${formatResult(imagPart)}i\nx₂ = ${formatResult(realPart)} - ${formatResult(imagPart)}i"
        }
    }

    fun clearQuadratic() {
        quadA.value = ""
        quadB.value = ""
        quadC.value = ""
        _quadResult.value = ""
    }

    // Ohm's Law Solver
    var ohmV = MutableStateFlow("")
        private set
    var ohmI = MutableStateFlow("")
        private set
    var ohmR = MutableStateFlow("")
        private set
    private val _ohmResult = MutableStateFlow("")
    val ohmResult: StateFlow<String> = _ohmResult.asStateFlow()

    fun solveOhm() {
        val v = ohmV.value.toDoubleOrNull()
        val i = ohmI.value.toDoubleOrNull()
        val r = ohmR.value.toDoubleOrNull()

        val filledCount = (if (v != null) 1 else 0) + (if (i != null) 1 else 0) + (if (r != null) 1 else 0)
        if (filledCount < 2) {
            _ohmResult.value = "Fill any 2 properties to solve the 3rd"
            return
        }

        if (v == null && i != null && r != null) {
            val calculatedV = i * r
            _ohmResult.value = "Voltage Calculation:\nVoltage (V) = ${formatResult(calculatedV)} V"
        } else if (v != null && i == null && r != null) {
            if (r == 0.0) {
                _ohmResult.value = "Resistance cannot be 0 for current"
                return
            }
            val calculatedI = v / r
            _ohmResult.value = "Current Calculation:\nCurrent (I) = ${formatResult(calculatedI)} A"
        } else if (v != null && i != null && r == null) {
            if (i == 0.0) {
                _ohmResult.value = "Current cannot be 0 for resistance"
                return
            }
            val calculatedR = v / i
            _ohmResult.value = "Resistance Calculation:\nResistance (R) = ${formatResult(calculatedR)} Ω"
        } else {
            _ohmResult.value = "Already solved! Leave one empty to recalculate."
        }
    }

    fun clearOhm() {
        ohmV.value = ""
        ohmI.value = ""
        ohmR.value = ""
        _ohmResult.value = ""
    }

    // Right Triangle Solver
    var triA = MutableStateFlow("")
        private set
    var triB = MutableStateFlow("")
        private set
    var triC = MutableStateFlow("")
        private set
    private val _triResult = MutableStateFlow("")
    val triResult: StateFlow<String> = _triResult.asStateFlow()

    fun solveTriangle() {
        val a = triA.value.toDoubleOrNull()
        val b = triB.value.toDoubleOrNull()
        val c = triC.value.toDoubleOrNull()

        val filled = (if (a != null) 1 else 0) + (if (b != null) 1 else 0) + (if (c != null) 1 else 0)
        if (filled < 2) {
            _triResult.value = "Provide any 2 sides of the right triangle to solve"
            return
        }

        if (a != null && b != null) {
            val hyp = sqrt(a * a + b * b)
            val angleA_Rad = atan2(a, b)
            val angleB_Rad = atan2(b, a)
            _triResult.value = """
                Solved Triangle:
                Hypotenuse (c) = ${formatResult(hyp)}
                Angle A = ${formatResult(Math.toDegrees(angleA_Rad))}°
                Angle B = ${formatResult(Math.toDegrees(angleB_Rad))}°
                Angle C = 90.0°
            """.trimIndent()
        } else if (a != null && c != null) {
            if (c <= a) {
                _triResult.value = "Error: Hypotenuse must be larger than side a"
                return
            }
            val opposingSide = sqrt(c * c - a * a)
            val angleA_Rad = asin(a / c)
            val angleB_Rad = acos(a / c)
            _triResult.value = """
                Solved Triangle:
                Side b = ${formatResult(opposingSide)}
                Angle A = ${formatResult(Math.toDegrees(angleA_Rad))}°
                Angle B = ${formatResult(Math.toDegrees(angleB_Rad))}°
                Angle C = 90.0°
            """.trimIndent()
        } else if (b != null && c != null) {
            if (c <= b) {
                _triResult.value = "Error: Hypotenuse must be larger than side b"
                return
            }
            val opposingSide = sqrt(c * c - b * b)
            val angleA_Rad = acos(b / c)
            val angleB_Rad = asin(b / c)
            _triResult.value = """
                Solved Triangle:
                Side a = ${formatResult(opposingSide)}
                Angle A = ${formatResult(Math.toDegrees(angleA_Rad))}°
                Angle B = ${formatResult(Math.toDegrees(angleB_Rad))}°
                Angle C = 90.0°
            """.trimIndent()
        }
    }

    fun clearTriangle() {
        triA.value = ""
        triB.value = ""
        triC.value = ""
        _triResult.value = ""
    }
}

// Simple helper holder class since Kotlin standard library doesn't have Quintuple/Quadruple
data class Quadruple<out A, out B, out C, out D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

@Suppress("UNCHECKED_CAST")
class CalculatorViewModelFactory(
    private val application: Application,
    private val repository: CalculationRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            return CalculatorViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
