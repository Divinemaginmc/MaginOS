package io.github.divinemaginmc.maginos.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.divinemaginmc.maginos.designsystem.GenesisPalette
import io.github.divinemaginmc.maginos.designsystem.GenesisText
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale

/**
 * The Genesis clock.
 *
 * • One coroutine that sleeps until the next minute boundary (or second under
 *   the optional seconds mode) — no continuous recomposition.
 * • Uses java.time, which is available on API 26+ without desugaring.
 * • Locale-aware date line, but the time itself is a large custom face.
 */
@Composable
fun GenesisClock(
    showSeconds: Boolean,
    modifier: Modifier = Modifier,
    large: Boolean = true,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val configuration = LocalConfiguration.current
    val locale = remember(configuration) { Locale.getDefault() }

    LaunchedEffect(showSeconds) {
        while (true) {
            val current = LocalDateTime.now()
            now = current
            val nanos = if (showSeconds) {
                val next = current.withNano(0).plusSeconds(1)
                java.time.Duration.between(current, next).toMillis()
            } else {
                val next = current.withSecond(0).withNano(0).plusMinutes(1)
                java.time.Duration.between(current, next).toMillis()
            }
            delay(nanos.coerceAtLeast(200))
        }
    }

    val hour = now.hour
    val minute = now.minute
    val hourText = hour.toString().padStart(2, '0')
    val minuteText = minute.toString().padStart(2, '0')

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = hourText,
                style = if (large) GenesisText.Clock else GenesisText.ClockCompact,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = ":",
                style = if (large) GenesisText.Clock else GenesisText.ClockCompact,
                color = GenesisPalette.TextSecondary.copy(alpha = 0.75f),
                modifier = Modifier.padding(top = if (large) 6.dp else 2.dp),
            )
            Text(text = minuteText, style = if (large) GenesisText.Clock else GenesisText.ClockCompact)
            if (showSeconds) {
                Text(
                    text = now.second.toString().padStart(2, '0'),
                    style = GenesisText.AmtPm,
                    color = GenesisPalette.CrystalMint,
                    modifier = Modifier.padding(top = 12.dp, start = 4.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (hour < 12) "AM" else "PM",
                style = GenesisText.AmtPm,
                modifier = Modifier.padding(top = if (large) 14.dp else 8.dp),
            )
        }
        Text(
            text = formatDate(now.toLocalDate(), locale),
            style = GenesisText.Date,
            modifier = Modifier.padding(top = if (large) 2.dp else 0.dp),
        )
    }
}

/** "Friday, 12 December" + locale-aware weekday and month names. */
internal fun formatDate(date: LocalDate, locale: Locale): String {
    val weekday = date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
    val month = date.month.getDisplayName(TextStyle.FULL, locale)
    return "$weekday · ${date.dayOfMonth} $month"
}



/** Greeting used above the clock, derived from the real local hour. */
fun greetingRes(hour: Int): Int {
    return when {
        hour in 5..11 -> io.github.divinemaginmc.maginos.R.string.greeting_morning
        hour in 12..16 -> io.github.divinemaginmc.maginos.R.string.greeting_afternoon
        hour in 17..21 -> io.github.divinemaginmc.maginos.R.string.greeting_evening
        else -> io.github.divinemaginmc.maginos.R.string.greeting_night
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    var hour by remember { mutableStateOf(LocalDateTime.now().hour) }
    LaunchedEffect(Unit) {
        while (true) {
            hour = LocalDateTime.now().hour
            delay(60_000L)
        }
    }
    androidx.compose.material3.Text(
        text = androidx.compose.ui.res.stringResource(greetingRes(hour)),
        style = GenesisText.Caption,
        modifier = modifier,
    )
}
