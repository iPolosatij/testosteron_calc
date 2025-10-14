import kotlin.math.sqrt

class TestosteroneCalculator {

    companion object {
        // Константы ассоциации (л/моль)
        private const val K_SHGB = 1.0e9 // для SHBG
        private const val K_ALBUMIN = 3.6e4 // для альбумина
    }

    data class CalculationResult(
        val freeTestosterone: Double, // пмоль/л
        val freeAndrogenIndex: Double, // %
        val bioavailableTestosterone: Double // нмоль/л
    )

    /**
     * Расчет свободного тестостерона по формуле Вермюлена
     */
    fun calculateFreeTestosterone(
        totalTestosterone: Double, // нмоль/л
        shbg: Double, // нмоль/л
        albumin: Double = 4.3 // г/дл
    ): CalculationResult {
        // Валидация входных данных
        require(totalTestosterone > 0) { "Общий тестостерон должен быть > 0" }
        require(shbg > 0) { "ГСПГ должен быть > 0" }
        require(albumin > 0) { "Альбумин должен быть > 0" }

        // Конвертация альбумина из г/дл в г/л
        val albuminGL = albumin * 10.0

        // Упрощенная формула расчета свободного тестостерона
        val n = totalTestosterone / shbg
        val freeT = totalTestosterone / (1 + K_SHGB * shbg * 1e-9) * 1000 // в пмоль/л

        // Расчет индекса свободных андрогенов (FAI)
        val fai = (totalTestosterone / shbg) * 100

        // Расчет биодоступного тестостерона
        val bioavailableT = calculateBioavailableTestosterone(totalTestosterone, shbg, albuminGL)

        return CalculationResult(
            freeTestosterone = freeT,
            freeAndrogenIndex = fai,
            bioavailableTestosterone = bioavailableT
        )
    }

    /**
     * Расчет биодоступного тестостерона
     */
    private fun calculateBioavailableTestosterone(
        totalT: Double,
        shbg: Double,
        albuminGL: Double
    ): Double {
        val freeT = totalT / (1 + K_SHGB * shbg * 1e-9)
        val bioavailableT = freeT * (1 + K_ALBUMIN * albuminGL * 1e-3)
        return bioavailableT
    }

    /**
     * Альтернативный метод расчета (более точный)
     */
    private fun calculateFreeTestosteroneVermeulen(
        totalT: Double,
        shbg: Double,
        albuminGL: Double
    ): Double {
        // Константы в правильных единицах измерения
        val kShbg = 1.0e9 // л/моль
        val kAlbumin = 3.6e4 // л/моль

        val a = 1.0
        val b = (kShbg * (shbg - totalT) + kAlbumin * albuminGL) * 1e-9 + 1.0
        val c = -(kShbg * totalT) * 1e-9

        val discriminant = b * b - 4 * a * c
        require(discriminant >= 0) { "Ошибка в расчетах: отрицательный дискриминант" }

        val freeFraction = (-b + sqrt(discriminant)) / (2 * a)
        return totalT * freeFraction * 1000 // в пмоль/л
    }

    /**
     * Валидация введенных значений
     */
    fun validateInputs(
        totalT: String,
        shbg: String,
        albumin: String = "4.3"
    ): ValidationResult {
        return try {
            val totalValue = totalT.toDouble()
            val shbgValue = shbg.toDouble()
            val albuminValue = albumin.toDouble()

            when {
                totalValue <= 0 -> ValidationResult.Error("Общий тестерон должен быть > 0")
                shbgValue <= 0 -> ValidationResult.Error("ГСПГ должен быть > 0")
                albuminValue <= 0 -> ValidationResult.Error("Альбумин должен быть > 0")
                totalValue > 100 -> ValidationResult.Error("Общий тестерон слишком высок")
                shbgValue > 200 -> ValidationResult.Error("ГСПГ слишком высок")
                albuminValue > 10 -> ValidationResult.Error("Альбумин слишком высок")
                else -> ValidationResult.Valid
            }
        } catch (e: NumberFormatException) {
            ValidationResult.Error("Пожалуйста, введите корректные числа")
        }
    }

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}