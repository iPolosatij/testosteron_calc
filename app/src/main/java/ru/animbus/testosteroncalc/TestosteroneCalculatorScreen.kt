import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestosteroneCalculatorScreen(
    modifier: Modifier = Modifier
) {
    var totalTestosterone by remember { mutableStateOf("") }
    var testosteroneUnit by remember { mutableStateOf(TestosteroneCalculator.TestosteroneUnit.NG_DL) }
    var shbg by remember { mutableStateOf("") }
    var albumin by remember { mutableStateOf("4.3") }
    var albuminUnit by remember { mutableStateOf(TestosteroneCalculator.AlbuminUnit.G_DL) }
    var calculationResult by remember { mutableStateOf<TestosteroneCalculator.CalculationResult?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val calculator = remember { TestosteroneCalculator() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Заголовок
        Text(
            text = "Калькулятор свободного и биодоступного тестостерона",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Эти расчетные параметры более точно отражают уровень биологически активного тестостерона, чем простое измерение общего тестостерона в сыворотке.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth()
        )

        // Поле ввода альбумина
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = albumin,
                onValueChange = {
                    albumin = it
                    errorMessage = null
                },
                label = { Text("Альбумин") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            // Переключатель единиц альбумина
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = albuminUnit == TestosteroneCalculator.AlbuminUnit.G_DL,
                        onClick = { albuminUnit = TestosteroneCalculator.AlbuminUnit.G_DL }
                    )
                    Text("г/дл", modifier = Modifier.padding(start = 4.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = albuminUnit == TestosteroneCalculator.AlbuminUnit.G_L,
                        onClick = { albuminUnit = TestosteroneCalculator.AlbuminUnit.G_L }
                    )
                    Text("г/л", modifier = Modifier.padding(start = 4.dp))
                }
            }
        }

        // Поле ввода ГСПГ
        OutlinedTextField(
            value = shbg,
            onValueChange = {
                shbg = it
                errorMessage = null
            },
            label = { Text("ГСПГ (нмоль/л)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            placeholder = { Text("Введите значение ГСПГ") }
        )

        // Поле ввода тестостерона с переключателем единиц
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = totalTestosterone,
                onValueChange = {
                    totalTestosterone = it
                    errorMessage = null
                },
                label = { Text("Тестостерон") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            // Переключатель единиц тестостерона
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = testosteroneUnit == TestosteroneCalculator.TestosteroneUnit.NG_DL,
                            onClick = { testosteroneUnit = TestosteroneCalculator.TestosteroneUnit.NG_DL }
                        )
                        Text("нг/дл", modifier = Modifier.padding(start = 4.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = testosteroneUnit == TestosteroneCalculator.TestosteroneUnit.NG_ML,
                            onClick = { testosteroneUnit = TestosteroneCalculator.TestosteroneUnit.NG_ML }
                        )
                        Text("нг/мл", modifier = Modifier.padding(start = 4.dp))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = testosteroneUnit == TestosteroneCalculator.TestosteroneUnit.NMOL_L,
                            onClick = { testosteroneUnit = TestosteroneCalculator.TestosteroneUnit.NMOL_L }
                        )
                        Text("нмоль/л", modifier = Modifier.padding(start = 4.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = testosteroneUnit == TestosteroneCalculator.TestosteroneUnit.NMOL_DL,
                            onClick = { testosteroneUnit = TestosteroneCalculator.TestosteroneUnit.NMOL_DL }
                        )
                        Text("нмоль/дл", modifier = Modifier.padding(start = 4.dp))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = testosteroneUnit == TestosteroneCalculator.TestosteroneUnit.NMOL_ML,
                            onClick = { testosteroneUnit = TestosteroneCalculator.TestosteroneUnit.NMOL_ML }
                        )
                        Text("нмоль/мл", modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }
        }

        // Кнопка расчета
        Button(
            onClick = {
                val validation = calculator.validateInputs(totalTestosterone, shbg, albumin)
                when (validation) {
                    is TestosteroneCalculator.ValidationResult.Error -> {
                        errorMessage = validation.message
                    }
                    TestosteroneCalculator.ValidationResult.Valid -> {
                        try {
                            calculationResult = calculator.calculateFreeTestosterone(
                                totalTestosterone.toDouble(),
                                testosteroneUnit,
                                shbg.toDouble(),
                                albumin.toDouble(),
                                albuminUnit
                            )
                            errorMessage = null
                        } catch (e: Exception) {
                            errorMessage = "Ошибка расчета: ${e.message}"
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = totalTestosterone.isNotBlank() && shbg.isNotBlank() && albumin.isNotBlank()
        ) {
            Text(
                text = "Рассчитать",
                fontSize = 16.sp
            )
        }

        // Сообщение об ошибке
        errorMessage?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Результаты расчета
        calculationResult?.let { result ->
            ResultsCard(result, testosteroneUnit)
        }

        // Предупреждение
        DisclaimerCard()
    }
}

@Composable
private fun ResultsCard(
    result: TestosteroneCalculator.CalculationResult,
    inputUnit: TestosteroneCalculator.TestosteroneUnit
) {
    val calculator = remember { TestosteroneCalculator() }
    val unitLabel = when (inputUnit) {
        TestosteroneCalculator.TestosteroneUnit.NG_DL -> "нг/дл"
        TestosteroneCalculator.TestosteroneUnit.NG_ML -> "нг/мл"
        TestosteroneCalculator.TestosteroneUnit.NMOL_DL -> "нмоль/дл"
        TestosteroneCalculator.TestosteroneUnit.NMOL_ML -> "нмоль/мл"
        TestosteroneCalculator.TestosteroneUnit.NMOL_L -> "нмоль/л"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Результаты:",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Свободный тестостерон
            Column {
                Text(
                    text = "Свободный тестостерон",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = calculator.formatNumber(result.freeTestosterone),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = unitLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "= ${calculator.formatNumber(result.freeTestosteronePercent)} %",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                )
            }

            // Биодоступный тестостерон
            Column {
                Text(
                    text = "Биодоступный тестостерон",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = calculator.formatNumber(result.bioavailableTestosterone),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = unitLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "= ${calculator.formatNumber(result.bioavailableTestosteronePercent)} %",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun DisclaimerCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Предупреждение",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Результаты этого калькулятора НЕ должны быть единственным основанием для принятия решений без предварительной консультации со специалистами.",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "ВНИМАНИЕ! Расчет свободного и биодоступного тестостерона надежен в большинстве клинических ситуаций, но не должен использоваться в случаях возможного массивного вмешательства стероидов, связывающихся с ГСПГ.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )

            Text(
                text = "Этот калькулятор был разработан в отделении гормонологии Университетской больницы Гента, Бельгия.",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}