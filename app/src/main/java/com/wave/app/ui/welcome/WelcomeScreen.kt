package com.wave.app.ui.welcome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wave.app.ui.theme.Poppins
import com.wave.app.ui.theme.SoftTurquoise
import com.wave.app.ui.theme.WaveBlue
import com.wave.app.ui.theme.WaveBlueDark
import kotlinx.coroutines.delay

private const val GREETING_DURATION_MS = 1600L
private const val NICKNAME_MAX_LENGTH = 20

@Composable
fun WelcomeScreen(
    nickname: String?,
    onNicknameSaved: (String) -> Unit,
    onFinished: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WaveBlue, SoftTurquoise)))
    ) {
        WaveLines(modifier = Modifier.align(Alignment.BottomCenter))
        AnimatedContent(
            targetState = nickname,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "welcome"
        ) { savedNickname ->
            if (savedNickname.isNullOrBlank()) {
                NicknameForm(onSave = onNicknameSaved)
            } else {
                Greeting(nickname = savedNickname, onFinished = onFinished)
            }
        }
    }
}

@Composable
private fun Greeting(nickname: String, onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(GREETING_DURATION_MS)
        onFinished()
    }
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Hoşgeldin",
            color = Color.White.copy(alpha = 0.9f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Light,
            fontSize = 24.sp
        )
        Text(
            nickname,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 40.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "hayallerin için biriktir :)",
            color = Color.White.copy(alpha = 0.9f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Light,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun NicknameForm(onSave: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val isValid = text.isNotBlank()
    val save = { if (isValid) onSave(text) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            "Hoşgeldin",
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "hayallerin için biriktir :)",
            color = Color.White.copy(alpha = 0.9f),
            fontFamily = Poppins,
            fontWeight = FontWeight.Light,
            fontSize = 15.sp
        )
        Spacer(Modifier.height(40.dp))
        Box(
            modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("Sana nasıl seslenelim?", color = Color.White, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it.take(NICKNAME_MAX_LENGTH) },
            placeholder = { Text("Kullanıcı adın", color = Color.White.copy(alpha = 0.7f)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { save() }),
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                cursorColor = Color.White,
                focusedContainerColor = Color.White.copy(alpha = 0.12f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.12f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.weight(1f))
        Button(
            onClick = save,
            enabled = isValid,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = WaveBlueDark,
                disabledContainerColor = Color.White.copy(alpha = 0.35f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            )
        ) {
            Text("Devam", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun WaveLines(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(160.dp)) {
        listOf(0.35f to 0.18f, 0.6f to 0.12f, 0.85f to 0.08f).forEach { (heightFraction, alpha) ->
            val baseline = size.height * heightFraction
            val amplitude = size.height * 0.12f
            val path = Path().apply {
                moveTo(0f, baseline)
                cubicTo(size.width * 0.17f, baseline - amplitude, size.width * 0.33f, baseline - amplitude, size.width * 0.5f, baseline)
                cubicTo(size.width * 0.67f, baseline + amplitude, size.width * 0.83f, baseline + amplitude, size.width, baseline)
            }
            drawPath(path, Color.White.copy(alpha = alpha), style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}
