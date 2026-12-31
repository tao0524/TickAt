package com.tao0524.tickat.ui.screen.taskedit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.tao0524.tickat.domain.model.RepeatType
import com.tao0524.tickat.domain.model.TaskType
import com.tao0524.tickat.domain.model.WidgetDisplayMode
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import com.tao0524.tickat.ui.component.FirstTimeHint

private val AccentColor = Color(0xFFBB86FC)

private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

// 件名の文字数の上限
private const val TASK_NAME_MAX_LENGTH = 16

@Composable
private fun SectionHeader(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(modifier = Modifier.size(width = 3.dp, height = 14.dp)) {
            drawRoundRect(
                color = AccentColor,
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(size.width / 2)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    title: String,
    initialTime: LocalTime,
    onConfirm: (LocalTime) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("キャンセル") }
        }
    )
}

@Composable
private fun TimePickerField(
    label: String,
    time: LocalTime,
    onTimeSelected: (LocalTime) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    if (showDialog) {
        TimePickerDialog(
            title = label,
            initialTime = time,
            onConfirm = { selected -> onTimeSelected(selected); showDialog = false },
            onDismiss = { showDialog = false }
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .clickable { showDialog = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = time.format(timeFormatter),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditScreen(
    taskId: String?,
    viewModel: TaskEditViewModel,
    onDone: () -> Unit,
    // 「保存」で保存が終わったとき（onDone は、保存せずに戻るとき）
    onSaved: () -> Unit
) {
    LaunchedEffect(taskId) { taskId?.let { viewModel.load(it) } }
    val state by viewModel.state.collectAsState()
    val hintShown by viewModel.hintTaskEditShown.collectAsState()

    // 件名は16文字まで（「件名」の欄に全部見える文字数。日本語の変換中に入力が止まらないよう、超えても入力はでき、保存だけを止める）
    val nameLength = state.name.codePointCount(0, state.name.length)
    val isNameTooLong = nameLength > TASK_NAME_MAX_LENGTH
    val isSaveEnabled = state.name.isNotBlank() && !isNameTooLong &&
            (state.taskType == TaskType.REMINDER || state.endTime.isAfter(state.startTime)) &&
            !(state.repeat == RepeatType.WEEKLY && state.repeatDays == 0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (taskId == null) "スケジュールを追加" else "スケジュールを編集",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "戻る",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = { viewModel.save(onSaved) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isSaveEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("保存", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            if (!hintShown) {
                FirstTimeHint(
                    message = "「リマインダー」は時刻に通知、「タイムブロック」はウィジェットにも表示されます",
                    onDismiss = { viewModel.dismissHintTaskEdit() }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(text = "タイプ")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.taskType == TaskType.REMINDER,
                        onClick = { viewModel.onTaskTypeChange(TaskType.REMINDER) },
                        label = { Text("リマインダー") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.taskType == TaskType.REMINDER,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    FilterChip(
                        selected = state.taskType == TaskType.TIMEBLOCK,
                        onClick = { viewModel.onTaskTypeChange(TaskType.TIMEBLOCK) },
                        label = { Text("タイムブロック") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.taskType == TaskType.TIMEBLOCK,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(text = "ウィジェット表示")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.displayMode == WidgetDisplayMode.COUNTDOWN,
                        onClick = { viewModel.onDisplayModeChange(WidgetDisplayMode.COUNTDOWN) },
                        label = { Text("カウントダウン") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.displayMode == WidgetDisplayMode.COUNTDOWN,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    FilterChip(
                        selected = state.displayMode == WidgetDisplayMode.SIMPLE,
                        onClick = { viewModel.onDisplayModeChange(WidgetDisplayMode.SIMPLE) },
                        label = { Text("時刻表示") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.displayMode == WidgetDisplayMode.SIMPLE,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    FilterChip(
                        selected = state.displayMode == WidgetDisplayMode.HIDDEN,
                        onClick = { viewModel.onDisplayModeChange(WidgetDisplayMode.HIDDEN) },
                        label = { Text("非表示") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = state.displayMode == WidgetDisplayMode.HIDDEN,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(text = "件名")
                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    placeholder = { Text("例：朝のルーティン") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = isNameTooLong,
                    // 右下に「入力した数 / 上限」を出す（Material のガイドライン）。超えたときは、欄とこの行が赤になる
                    supportingText = {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            if (isNameTooLong) {
                                Text(
                                    text = "件名は${TASK_NAME_MAX_LENGTH}文字以内にしてください。くわしいことは「一言メモ」に書けます",
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            Text(text = "$nameLength / $TASK_NAME_MAX_LENGTH")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    text = if (state.taskType == TaskType.REMINDER) "時刻" else "時間帯"
                )
                if (state.taskType == TaskType.REMINDER) {
                    TimePickerField("時刻", state.startTime, viewModel::onStartTimeChange)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            TimePickerField("開始", state.startTime, viewModel::onStartTimeChange)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            TimePickerField("終了", state.endTime, viewModel::onEndTimeChange)
                        }
                    }
                    if (!state.endTime.isAfter(state.startTime)) {
                        Text(
                            text = "終了時刻は開始時刻より後に設定してください",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(text = "繰り返し")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RepeatType.entries.forEach { repeat ->
                        FilterChip(
                            selected = state.repeat == repeat,
                            onClick = { viewModel.onRepeatChange(repeat) },
                            label = { Text(repeat.label()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = state.repeat == repeat,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
                // 「1回のみ」以外のとき、7つの曜日のボタンを1行に同じ幅で並べる。いくつでも選べる
                if (state.repeat != RepeatType.ONCE) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DayOfWeek.values().forEach { day ->
                            val selected = (state.repeatDays and (1 shl (day.value - 1))) != 0
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .toggleable(
                                        value = selected,
                                        role = Role.Checkbox,
                                        onValueChange = { viewModel.onRepeatDayToggle(day) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day.shortLabel(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (state.repeat == RepeatType.WEEKLY && state.repeatDays == 0) {
                        Text(
                            text = "曜日を1つ以上選んでください",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Text(
                            text = nextStartText(state.startTime, state.repeatDays),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(text = "一言メモ")
                OutlinedTextField(
                    value = state.memoText,
                    onValueChange = viewModel::onMemoChange,
                    placeholder = { Text("通知に表示するメモ（任意）") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun RepeatType.label() = when (this) {
    RepeatType.DAILY   -> "毎日"
    RepeatType.WEEKDAY -> "平日"
    RepeatType.WEEKLY  -> "曜日を選ぶ"
    RepeatType.ONCE    -> "1回のみ"
}

private val dayLabels = listOf("月", "火", "水", "木", "金", "土", "日")

private fun DayOfWeek.shortLabel() = dayLabels[value - 1]

private val nextTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("H:mm")

// 「次は 10月30日（金）9:00」。TaskAlertScheduler.schedule と同じ考え（今日の開始がまだで今日が選んだ曜日なら今日、そうでなければ次の選んだ曜日）
private fun nextStartText(startTime: LocalTime, days: Int): String {
    val now = LocalDateTime.now()
    val today = now.toLocalDate()
    for (d in 0L..7L) {
        val date = today.plusDays(d)
        val on = (days and (1 shl (date.dayOfWeek.value - 1))) != 0
        if (on && (d > 0L || date.atTime(startTime).isAfter(now))) {
            return "次は ${date.monthValue}月${date.dayOfMonth}日（${date.dayOfWeek.shortLabel()}）${startTime.format(nextTimeFormatter)}"
        }
    }
    return ""
}