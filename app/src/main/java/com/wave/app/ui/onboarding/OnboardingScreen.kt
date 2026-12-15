package com.wave.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wave.app.ui.components.AmountField
import com.wave.app.util.parseAmount

private data class OnboardingPage(val icon: ImageVector, val title: String, val text: String)

private val pages = listOf(
    OnboardingPage(
        Icons.Rounded.AccountBalanceWallet,
        "Gelirini gir",
        "Aylık maaşını bir kez yaz, Wave her ay senin yerine ekler. Ek gelirlerini de istediğin zaman girebilirsin."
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

@Composable
fun OnboardingScreen(onFinish: (Double?) -> Unit) {
    var pageIndex by rememberSaveable { mutableIntStateOf(0) }
    var salaryText by rememberSaveable { mutableStateOf("") }
    val page = pages[pageIndex]
    val isLastPage = pageIndex == pages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            if (!isLastPage) {
                TextButton(onClick = { onFinish(parseAmount(salaryText)) }) { Text("Geç") }
            }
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
        if (pageIndex == 0) {
            Spacer(Modifier.height(24.dp))
            AmountField(value = salaryText, onValueChange = { salaryText = it }, label = "Aylık maaşın (isteğe bağlı)")
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.padding(bottom = 20.dp)) {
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
        Button(
            onClick = { if (isLastPage) onFinish(parseAmount(salaryText)) else pageIndex++ },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(if (isLastPage) "Başla" else "Devam")
        }
    }
}
