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
    var shbg by remember { mutableStateOf("") }
    var albumin by remember { mutableStateOf("4.3") }
    var useCustomAlbumin by remember { mutableStateOf(false) }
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
            text = "Калькулятор свободного тестостерона",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        // Поле ввода общего тестостерона
        OutlinedTextField(
            value = totalTestosterone,
            onValueChange = {
                totalTestosterone = it
                errorMessage = null
            },
            label = { Text("Общий тестостерон (нмоль/л)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            placeholder = { Text("Например: 15.5") }
        )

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
            placeholder = { Text("Например: 30.0") }
        )

        // Переключатель для альбумина
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Стандартный альбумин (4.3 г/дл)",
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = useCustomAlbumin,
                onCheckedChange = { useCustomAlbumin = it }
            )
            Text(
                text = "Указать свой",
                modifier = Modifier.weight(1f)
            )
        }

        // Поле ввода альбумина (только если выбрано)
        if (useCustomAlbumin) {
            OutlinedTextField(
                value = albumin,
                onValueChange = {
                    albumin = it
                    errorMessage = null
                },
                label = { Text("Альбумин (г/дл)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                placeholder = { Text("Например: 4.3") }
            )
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
                                shbg.toDouble(),
                                albumin.toDouble()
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
            enabled = totalTestosterone.isNotBlank() && shbg.isNotBlank()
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
            ResultsCard(result)
        }

        // Референсные значения
        ReferenceValuesCard()
    }
}

@Composable
private fun ResultsCard(result: TestosteroneCalculator.CalculationResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Результаты расчета:",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            ResultItem(
                title = "Свободный тестостерон",
                value = String.format("%.2f", result.freeTestosterone),
                unit = "пмоль/л",
                description = "Биологически активная фракция"
            )

            ResultItem(
                title = "Индекс свободных андрогенов (FAI)",
                value = String.format("%.1f", result.freeAndrogenIndex),
                unit = "%",
                description = "(Общий Т / ГСПГ) × 100"
            )

            ResultItem(
                title = "Биодоступный тестостерон",
                value = String.format("%.2f", result.bioavailableTestosterone),
                unit = "нмоль/л",
                description = "Свободный + слабосвязанный с альбумином"
            )
        }
    }
}

@Composable
private fun ResultItem(
    title: String,
    value: String,
    unit: String,
    description: String
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun ReferenceValuesCard() {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ориентировочные референсные значения:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            ReferenceItem("Свободный тестостерон (мужчины)", "175-500 пмоль/л")
            ReferenceItem("Свободный тестостерон (женщины)", "5-30 пмоль/л")
            ReferenceItem("Индекс свободных андрогенов", "30-50%")

            Text(
                text = "⚠️ Референсные значения могут отличаться в зависимости от лаборатории и метода анализа. Консультируйтесь с врачом!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun ReferenceItem(parameter: String, range: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = parameter,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = range,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}