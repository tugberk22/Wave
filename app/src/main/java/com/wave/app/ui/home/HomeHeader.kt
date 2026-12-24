package com.wave.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.wave.app.ui.profile.ProfileAvatar
import com.wave.app.ui.theme.Poppins
import com.wave.app.ui.theme.SoftTurquoise
import com.wave.app.ui.theme.WaveBlue
import com.wave.app.util.displayName
import com.wave.app.util.greetingFor
import java.time.YearMonth

@Composable
fun HomeHeader(month: YearMonth, nickname: String, onOpenProfiles: () -> Unit) {
    var greeting by remember { mutableStateOf(greetingFor()) }
    LifecycleResumeEffect(Unit) {
        greeting = greetingFor()
        onPauseOrDispose {}
    }
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Wave",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            SavingBadge()
            Spacer(Modifier.width(10.dp))
            ProfileAvatar(
                nickname,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Profilleri aç", onClick = onOpenProfiles)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "$greeting, $nickname",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(month.displayName(), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SavingBadge() {
    Text(
        "Hadi biriktirelim 💵",
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(WaveBlue, SoftTurquoise)))
            .padding(horizontal = 11.dp, vertical = 6.dp),
        color = Color.White,
        fontFamily = Poppins,
        fontWeight = FontWeight.Light,
        fontSize = 12.sp
    )
}
