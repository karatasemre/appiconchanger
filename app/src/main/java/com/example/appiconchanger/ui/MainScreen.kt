package com.example.appiconchanger.ui

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appiconchanger.R
import com.example.appiconchanger.icon.AppIcon
import com.example.appiconchanger.ui.theme.AppIconChangerTheme
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** State'i ViewModel'den alan "stateful" giriş noktası. [MainScreen] ise tamamen stateless (preview/test dostu). */
@Composable
fun MainRoute(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Her ön plana gelişte: tarih değişmiş ya da ikon arka planda uygulanmış olabilir.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    MainScreen(
        uiState = uiState,
        onIconSelected = viewModel::onIconSelected,
        onBirthdaySelected = viewModel::onBirthdaySelected,
        onBirthdayIconAccepted = viewModel::onBirthdayIconAccepted,
        onBirthdayPromptDismissed = viewModel::onBirthdayPromptDismissed,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    uiState: MainUiState,
    onIconSelected: (AppIcon) -> Unit,
    onBirthdaySelected: (MonthDay) -> Unit,
    onBirthdayIconAccepted: () -> Unit,
    onBirthdayPromptDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.screen_title)) }) },
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            if (uiState.isBirthdayToday) BirthdayBanner()
            CurrentIconCard(uiState)
            IconPicker(uiState, onIconSelected)
            BirthdaySetting(birthday = uiState.birthday, onEditClick = { showDatePicker = true })
        }
    }

    if (showDatePicker) {
        BirthdayPickerDialog(
            initialBirthday = uiState.birthday,
            onConfirm = {
                showDatePicker = false
                onBirthdaySelected(it)
            },
            onDismiss = { showDatePicker = false },
        )
    }

    // Diyalog bir "event" değil, state'ten türetiliyor: config change / process death'te kaybolmaz,
    // kullanıcı cevap verene kadar tekrar gösterilir, cevaptan sonra bu yıl bir daha gösterilmez.
    if (uiState.showBirthdayPrompt && !showDatePicker) {
        BirthdayIconDialog(
            currentIcon = uiState.appliedIcon,
            onConfirm = onBirthdayIconAccepted,
            onDismiss = onBirthdayPromptDismissed,
        )
    }
}

@Composable
private fun BirthdayBanner() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
    ) {
        Text(
            text = stringResource(R.string.birthday_banner),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
    }
}

@Composable
private fun CurrentIconCard(uiState: MainUiState) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconImage(uiState.appliedIcon, size = 64.dp)
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.current_icon_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(uiState.appliedIcon.preview.label),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
            if (uiState.isIconChangePending) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(
                        R.string.pending_icon_change,
                        stringResource(uiState.selectedIcon.preview.label),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun IconPicker(uiState: MainUiState, onIconSelected: (AppIcon) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.choose_icon_title), style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppIcon.entries.forEach { icon ->
                val enabled = icon != AppIcon.Birthday || uiState.isBirthdayToday
                IconOption(
                    icon = icon,
                    selected = uiState.selectedIcon == icon,
                    enabled = enabled,
                    hint = stringResource(
                        when {
                            icon == AppIcon.Default -> R.string.icon_default_hint
                            enabled -> R.string.icon_birthday_hint_unlocked
                            else -> R.string.icon_birthday_hint_locked
                        },
                    ),
                    onClick = { onIconSelected(icon) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun IconOption(
    icon: AppIcon,
    selected: Boolean,
    enabled: Boolean,
    hint: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier,
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            CardDefaults.outlinedCardBorder(enabled)
        },
    ) {
        Column(
            modifier = Modifier
                // Erişilebilirlik: TalkBack kartı "radyo düğmesi, seçili/seçili değil" olarak okur.
                .selectable(selected = selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
                .fillMaxWidth()
                .padding(16.dp)
                .alpha(if (enabled) 1f else 0.5f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppIconImage(icon, size = 64.dp)
            Text(stringResource(icon.preview.label), style = MaterialTheme.typography.titleSmall)
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            RadioButton(selected = selected, onClick = null, enabled = enabled)
        }
    }
}

@Composable
private fun BirthdaySetting(birthday: MonthDay?, onEditClick: () -> Unit) {
    val formatBirthday = rememberBirthdayFormatter()
    OutlinedCard(Modifier.fillMaxWidth()) {
        ListItem(
            headlineContent = { Text(stringResource(R.string.birthday_title)) },
            supportingContent = {
                Column {
                    Text(birthday?.let(formatBirthday) ?: stringResource(R.string.birthday_not_set))
                    Text(
                        text = stringResource(R.string.birthday_privacy_note),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            trailingContent = {
                TextButton(onClick = onEditClick) {
                    Text(stringResource(if (birthday == null) R.string.birthday_set else R.string.birthday_change))
                }
            },
        )
    }
}

@Composable
private fun BirthdayIconDialog(
    currentIcon: AppIcon,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconImage(currentIcon, size = 48.dp)
                Text("  →  ", style = MaterialTheme.typography.titleLarge)
                AppIconImage(AppIcon.Birthday, size = 64.dp)
            }
        },
        title = { Text(stringResource(R.string.birthday_dialog_title), textAlign = TextAlign.Center) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.birthday_dialog_message))
                Text(
                    text = stringResource(R.string.birthday_dialog_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.birthday_dialog_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.birthday_dialog_dismiss)) }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthdayPickerDialog(
    initialBirthday: MonthDay?,
    onConfirm: (MonthDay) -> Unit,
    onDismiss: () -> Unit,
) {
    // DatePicker yıl ister; biz yalnızca gün/ay saklıyoruz. Seçili yıl önemsiz.
    val currentYear = remember { LocalDate.now().year }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialBirthday?.atYear(currentYear)?.toUtcMillis(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onConfirm(MonthDay.from(millis.toUtcLocalDate()))
                    }
                },
            ) { Text(stringResource(R.string.action_ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    ) {
        DatePicker(
            state = state,
            title = {
                Text(
                    text = stringResource(R.string.birthday_picker_title),
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp),
                )
            },
        )
    }
}

/** Material3 DatePicker UTC milisaniye ile çalışır; saat dilimi kaymasını önlemek için dönüşüm UTC'de. */
private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toUtcLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

/** Cihaz diline uygun gün-ay biçimi: tr → "8 Aralık", en-US → "December 8". */
@Composable
private fun rememberBirthdayFormatter(): (MonthDay) -> String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) {
        val formatter = DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "dMMMM"), locale)
        val format: (MonthDay) -> String = { formatter.format(it) }
        format
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenBirthdayPreview() {
    AppIconChangerTheme {
        MainScreen(
            uiState = MainUiState(
                isLoading = false,
                birthday = MonthDay.of(12, 8),
                appliedIcon = AppIcon.Default,
                selectedIcon = AppIcon.Birthday,
                isBirthdayToday = true,
            ),
            onIconSelected = {},
            onBirthdaySelected = {},
            onBirthdayIconAccepted = {},
            onBirthdayPromptDismissed = {},
        )
    }
}
