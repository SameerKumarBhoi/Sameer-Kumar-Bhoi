package com.example.calculator.engine.unit

enum class Category {
    LENGTH, WEIGHT, AREA, VOLUME, TEMPERATURE, SPEED, TIME, STORAGE
}

data class ConversionUnit(
    val name: String,
    val abbreviation: String,
    val factorToBase: Double = 1.0
)

object UnitConverter {
    val categories = mapOf(
        Category.LENGTH to listOf(
            ConversionUnit("Meters", "m", 1.0),
            ConversionUnit("Kilometers", "km", 1000.0),
            ConversionUnit("Centimeters", "cm", 0.01),
            ConversionUnit("Millimeters", "mm", 0.001),
            ConversionUnit("Miles", "mi", 1609.344),
            ConversionUnit("Yards", "yd", 0.9144),
            ConversionUnit("Feet", "ft", 0.3048),
            ConversionUnit("Inches", "in", 0.0254)
        ),
        Category.WEIGHT to listOf(
            ConversionUnit("Grams", "g", 1.0),
            ConversionUnit("Kilograms", "kg", 1000.0),
            ConversionUnit("Milligrams", "mg", 0.001),
            ConversionUnit("Pounds", "lb", 453.59237),
            ConversionUnit("Ounces", "oz", 28.349523),
            ConversionUnit("Tons", "t", 1000000.0)
        ),
        Category.AREA to listOf(
            ConversionUnit("Square Meters", "m²", 1.0),
            ConversionUnit("Square Kilometers", "km²", 1000000.0),
            ConversionUnit("Square Miles", "mi²", 2589988.11),
            ConversionUnit("Acres", "ac", 4046.85642),
            ConversionUnit("Hectares", "ha", 10000.0)
        ),
        Category.VOLUME to listOf(
            ConversionUnit("Liters", "L", 1.0),
            ConversionUnit("Milliliters", "mL", 0.001),
            ConversionUnit("Gallons (US)", "gal", 3.78541178),
            ConversionUnit("Quarts (US)", "qt", 0.9463529),
            ConversionUnit("Cups (US)", "cup", 0.23658823),
            ConversionUnit("Cubic Meters", "m³", 1000.0)
        ),
        Category.TEMPERATURE to listOf(
            ConversionUnit("Celsius", "°C", 1.0),
            ConversionUnit("Fahrenheit", "°F", 1.0),
            ConversionUnit("Kelvin", "K", 1.0)
        ),
        Category.SPEED to listOf(
            ConversionUnit("Meters/Second", "m/s", 1.0),
            ConversionUnit("Kilometers/Hour", "km/h", 0.27777778),
            ConversionUnit("Miles/Hour", "mph", 0.44704),
            ConversionUnit("Knots", "kt", 0.51444444)
        ),
        Category.TIME to listOf(
            ConversionUnit("Seconds", "s", 1.0),
            ConversionUnit("Minutes", "min", 60.0),
            ConversionUnit("Hours", "hr", 3600.0),
            ConversionUnit("Days", "d", 86400.0),
            ConversionUnit("Weeks", "wk", 604800.0),
            ConversionUnit("Years", "yr", 31536000.0)
        ),
        Category.STORAGE to listOf(
            ConversionUnit("Bytes", "B", 1.0),
            ConversionUnit("Kilobytes", "KB", 1024.0),
            ConversionUnit("Megabytes", "MB", 1048576.0),
            ConversionUnit("Gigabytes", "GB", 1073741824.0),
            ConversionUnit("Terabytes", "TB", 1099511627776.0)
        )
    )

    fun convert(value: Double, from: ConversionUnit, to: ConversionUnit, category: Category): Double {
        if (from.abbreviation == to.abbreviation) return value

        if (category == Category.TEMPERATURE) {
            val celsius = when (from.abbreviation) {
                "°C" -> value
                "°F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            return when (to.abbreviation) {
                "°C" -> celsius
                "°F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> celsius
            }
        } else {
            val baseValue = value * from.factorToBase
            return baseValue / to.factorToBase
        }
    }
}
