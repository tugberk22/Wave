package com.wave.app.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wave.app.ui.components.AmountField
import com.wave.app.ui.theme.SoftTurquoise
import com.wave.app.ui.theme.WaveBlue
import com.wave.app.util.formatMoney
import com.wave.app.util.parseAmount
import com.wave.app.util.toInputText

private data class OnboardingPage(val icon: ImageVector, val title: String, val text: String)

private val pages = listOf(
    OnboardingPage(
        Icons.Rounded.AccountBalanceWallet,
        "Gelirini gir",
        "Her ay ne kadar kazanıyorsun?"
    ),
    OnboardingPage(
        Icons.Rounded.AddShoppingCart,
        "Harcamanı ekle",
        "Büyük + butonuna dokun, tutarı yaz, kategoriyi seç. Kira ve abonelikler her ay otomatik eklenir."
    ),
    OnboardingPage(
        Icons.Rounded.Savings,
        "Hedefine ulaş",
        "Araba, ev ya da yeni bir telefon... Ne için biriktirdiğini seç, her ay ne kadar yaklaştığını gör."
    )
)

private val quickSalaryAmounts = listOf(40_000.0, 60_000.0, 80_000.0, 100_000.0, 150_000.0)

@Composable
fun OnboardingScreen(onFinish: (Double?, Int) -> Unit) {
    var pageIndex by rememberSaveable { mutableIntStateOf(0) }
    var salaryText by rememberSaveable { mutableStateOf("") }
    var salaryDay by rememberSaveable { mutableIntStateOf(1) }
    val isLastPage = pageIndex == pages.lastIndex
    val finish = { onFinish(parseAmount(salaryText), salaryDay) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        if (pageIndex == 0) {
            IncomePage(
                salaryText = salaryText,
                onSalaryChange = { salaryText = it },
                salaryDay = salaryDay,
                onSalaryDayChange = { salaryDay = it },
                onSkip = finish,
                modifier = Modifier.weight(1f)
            )
        } else {
            InfoPage(
                page = pages[pageIndex],
                showSkip = !isLastPage,
                onSkip = finish,
                modifier = Modifier.weight(1f)
            )
        }
        PageIndicator(pageIndex)
        Button(
            onClick = { if (isLastPage) finish() else pageIndex++ },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 20.dp)
                .height(54.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(if (isLastPage) "Başla" else "Devam")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IncomePage(
    salaryText: String,
    onSalaryChange: (String) -> Unit,
    salaryDay: Int,
    onSalaryDayChange: (Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val enteredSalary = parseAmount(salaryText)
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        WaveHeader(page = pages[0], onSkip = onSkip)
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            AmountField(value = salaryText, onValueChange = onSalaryChange, label = "Aylık maaşın")
            Spacer(Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickSalaryAmounts.forEach { amount ->
                    AmountChip(
                        text = formatMoney(amount).removeSuffix(" ₺"),
                        selected = enteredSalary == amount,
                        onClick = { onSalaryChange(amount.toInputText()) }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            SalaryDayPicker(day = salaryDay, onDayChange = onSalaryDayChange)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = Color(0xFFF2B640),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Maaşın her ay otomatik eklenir. İstediğin zaman Ayarlar'dan değiştirebilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun WaveHeader(page: OnboardingPage, onSkip: () -> Unit) {
    val backgroundColor = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.linearGradient(listOf(WaveBlue, SoftTurquoise)))
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 24.dp, end = 12.dp, top = 4.dp, bottom = 48.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onSkip) { Text("Geç", color = Color.White) }
            }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(page.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(page.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Text(page.text, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.9f))
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .align(Alignment.BottomCenter)
        ) {
            val wave = Path().apply {
                moveTo(0f, size.height * 0.5f)
                cubicTo(size.width * 0.17f, 0f, size.width * 0.33f, 0f, size.width * 0.5f, size.height * 0.5f)
                cubicTo(size.width * 0.67f, size.height, size.width * 0.83f, size.height, size.width, size.height * 0.5f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(wave, backgroundColor)
        }
    }
}

@Composable
private fun AmountChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.small
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer)
            .border(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SalaryDayPicker(day: Int, onDayChange: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Maaş günü", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Her ayın $day. günü", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            }
            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (1..31).forEach { option ->
                DropdownMenuItem(
                    text = { Text("Ayın $option. günü") },
                    onClick = {
                        onDayChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun InfoPage(page: OnboardingPage, showSkip: Boolean, onSkip: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.End) {
            if (showSkip) TextButton(onClick = onSkip) { Text("Geç") }
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier.size(140.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(page.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(72.dp))
        }
        Spacer(Modifier.height(32.dp))
        Text(page.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            page.text,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun PageIndicator(pageIndex: Int) {
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
    ) {
        pages.indices.forEach { index ->
            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .height(8.dp)
                    .width(if (index == pageIndex) 24.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == pageIndex) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline
                    )
            )
        }
    }
}
