import kotlin.math.sqrt

class TestosteroneCalculator {

    companion object {
        // Константы из оригинального JavaScript кода
        private const val K_TESTOSTERONE_SHGB = 1.0e9 // kt
        private const val K_TESTOSTERONE_ALBUMIN = 3.6e4 // 36000 * (1.45 * .0001) = 5.22, но в оригинале используется 36000
    }

    enum class TestosteroneUnit {
        NG_DL,      // нг/дл
        NG_ML,      // нг/мл
        NMOL_DL,    // нмоль/дл
        NMOL_ML,    // нмоль/мл
        NMOL_L      // нмоль/л
    }

    enum class AlbuminUnit {
        G_DL,       // г/дл
        G_L         // г/л
    }

    data class CalculationResult(
        val freeTestosterone: Double,      // в исходных единицах
        val freeTestosteronePercent: Double, // процент
        val bioavailableTestosterone: Double, // в исходных единицах
        val bioavailableTestosteronePercent: Double // процент
    )

    /**
     * Основной метод расчета по оригинальному алгоритму
     */
    fun calculateFreeTestosterone(
        totalTestosterone: Double,
        testosteroneUnit: TestosteroneUnit,
        shbg: Double, // нмоль/л
        albumin: Double,
        albuminUnit: AlbuminUnit = AlbuminUnit.G_DL
    ): CalculationResult {
        // Валидация
        require(totalTestosterone > 0) { "Общий тестостерон должен быть > 0" }
        require(shbg > 0) { "ГСПГ должен быть > 0" }
        require(albumin > 0) { "Альбумин должен быть > 0" }

        // Конвертация альбумина в г/дл если нужно
        val albuminGDL = if (albuminUnit == AlbuminUnit.G_L) albumin / 10.0 else albumin

        // Конвертация тестостерона в нг/дл (базовые единицы оригинала)
        val testosteroneNgDL = convertTestosteroneToNgDL(totalTestosterone, testosteroneUnit)

        // Оригинальный алгоритм расчета
        val testo2 = testosteroneNgDL / 2.8 * 1e-10
        val shbg2 = (shbg / 10) * 1e-8

        val fa = ((36000 * albuminGDL * (1.45 * .0001)) + 1) * K_TESTOSTERONE_SHGB
        val fa1 = ((36000 * albuminGDL * (1.45 * .0001)) + 1)
        val fb = K_TESTOSTERONE_SHGB * (shbg2 - testo2) + fa1
        val fc = -testo2

        val discriminant = fb * fb - 4 * fa * fc
        require(discriminant >= 0) { "Ошибка в расчетах: отрицательный дискриминант" }

        val wortel = sqrt(discriminant)
        val ftesto = (-fb + wortel) / (2 * fa)
        val ftestop = (ftesto * 100) / testo2
        var ftc = (ftestop / 100) * testosteroneNgDL
        var biot = ftc * fa1
        val biot2 = (biot * 100) / testosteroneNgDL

        // Конвертация обратно в исходные единицы
        val (convertedFtc, convertedBiot) = convertFromNgDL(ftc, biot, testosteroneUnit)

        return CalculationResult(
            freeTestosterone = convertedFtc,
            freeTestosteronePercent = ftestop,
            bioavailableTestosterone = convertedBiot,
            bioavailableTestosteronePercent = biot2
        )
    }

    /**
     * Конвертация тестостерона в нг/дл (базовые единицы оригинала)
     */
    private fun convertTestosteroneToNgDL(value: Double, fromUnit: TestosteroneUnit): Double {
        return when (fromUnit) {
            TestosteroneUnit.NG_DL -> value
            TestosteroneUnit.NG_ML -> value * 100
            TestosteroneUnit.NMOL_DL -> value * 288.4
            TestosteroneUnit.NMOL_ML -> value * 288.4 * 100
            TestosteroneUnit.NMOL_L -> value * 28.84
        }
    }

    /**
     * Конвертация из нг/дл обратно в исходные единицы
     */
    private fun convertFromNgDL(freeT: Double, bioT: Double, toUnit: TestosteroneUnit): Pair<Double, Double> {
        return when (toUnit) {
            TestosteroneUnit.NG_DL -> Pair(freeT, bioT)
            TestosteroneUnit.NG_ML -> Pair(freeT / 100, bioT / 100)
            TestosteroneUnit.NMOL_DL -> Pair(freeT * 0.00347, bioT * 0.00347)
            TestosteroneUnit.NMOL_ML -> Pair(freeT * 0.0000347, bioT * 0.0000347)
            TestosteroneUnit.NMOL_L -> Pair(freeT * 0.0347, bioT * 0.0347)
        }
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
                totalValue <= 0 -> ValidationResult.Error("Общий тестостерон должен быть > 0")
                shbgValue <= 0 -> ValidationResult.Error("ГСПГ должен быть > 0")
                albuminValue <= 0 -> ValidationResult.Error("Альбумин должен быть > 0")
                totalValue > 1000 -> ValidationResult.Error("Общий тестостерон слишком высок")
                shbgValue > 500 -> ValidationResult.Error("ГСПГ слишком высок")
                albuminValue > 10 -> ValidationResult.Error("Альбумин слишком высок")
                else -> ValidationResult.Valid
            }
        } catch (e: NumberFormatException) {
            ValidationResult.Error("Пожалуйста, введите корректные числа")
        }
    }

    /**
     * Форматирование числа как в оригинале (аналогично функции roundoff)
     */
    fun formatNumber(value: Double): String {
        var bonus = 0
        when {
            value < 0.0001 -> bonus = 7
            value < 0.001 -> bonus = 6
            value < 0.01 -> bonus = 5
            value < 0.1 -> bonus = 4
            value < 1 -> bonus = 3
            value < 10 -> bonus = 2
            value < 100 -> bonus = 1
        }

        val multiplier = Math.pow(10.0, bonus.toDouble())
        val rounded = (value * multiplier).toLong()
        return String.format("%.${bonus}f", rounded / multiplier)
    }

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}