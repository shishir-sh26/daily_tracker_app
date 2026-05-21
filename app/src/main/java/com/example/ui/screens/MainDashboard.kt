package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Routine
import com.example.data.RoutineRecord
import com.example.ui.viewmodel.RoutineViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab {
    TODAY, CALENDAR, STATS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboard(viewModel: RoutineViewModel) {
    val routines by viewModel.routines.collectAsState()
    val records by viewModel.records.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedDateRecords by viewModel.selectedDateRecords.collectAsState()

    var activeTab by remember { mutableStateOf(AppTab.TODAY) }
    var showAddDialog by remember { mutableStateOf(false) }
    var routineToEdit by remember { mutableStateOf<Routine?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Quick Navigation Menu",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "JD",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                },
                title = {
                    Text(
                        text = when (activeTab) {
                            AppTab.TODAY -> "My Routine"
                            AppTab.CALENDAR -> "My Routine"
                            AppTab.STATS -> "My Routine"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 0.5.sp
                        ),
                        modifier = Modifier.testTag("app_bar_title")
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                tonalElevation = 8.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = activeTab == AppTab.TODAY,
                    onClick = { activeTab = AppTab.TODAY },
                    icon = { Icon(Icons.Default.Home, "Tasks") },
                    label = { Text("Tasks") },
                    modifier = Modifier.testTag("tab_today")
                )
                NavigationBarItem(
                    selected = activeTab == AppTab.CALENDAR,
                    onClick = { activeTab = AppTab.CALENDAR },
                    icon = { Icon(Icons.Default.CalendarMonth, "Planner") },
                    label = { Text("Planner") },
                    modifier = Modifier.testTag("tab_calendar")
                )
                NavigationBarItem(
                    selected = activeTab == AppTab.STATS,
                    onClick = { activeTab = AppTab.STATS },
                    icon = { Icon(Icons.AutoMirrored.Filled.TrendingUp, "Stats") },
                    label = { Text("Stats") },
                    modifier = Modifier.testTag("tab_stats")
                )
            }
        },
        floatingActionButton = {
            if (activeTab == AppTab.TODAY) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = FabBgColor,
                    contentColor = FabTextColor,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("add_routine_fab")
                ) {
                    Icon(Icons.Default.Add, "Add Routine Icon", modifier = Modifier.size(28.dp))
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                AppTab.TODAY -> TodayTabContent(
                    viewModel = viewModel,
                    routines = routines,
                    records = records,
                    selectedDate = selectedDate,
                    selectedDateRecords = selectedDateRecords,
                    onEditRoutine = { routine -> routineToEdit = routine }
                )
                AppTab.CALENDAR -> CalendarTabContent(
                    viewModel = viewModel,
                    routines = routines,
                    records = records,
                    selectedDate = selectedDate
                )
                AppTab.STATS -> StatsTabContent(
                    viewModel = viewModel,
                    routines = routines,
                    records = records
                )
            }

            if (showAddDialog) {
                AddEditRoutineDialog(
                    onDismiss = { showAddDialog = false },
                    onSave = { title, desc, days, hr, min, cat, color, notify ->
                        viewModel.addRoutine(title, desc, days, hr, min, cat, color, notify)
                        showAddDialog = false
                    }
                )
            }

            routineToEdit?.let { routine ->
                AddEditRoutineDialog(
                    routineToEdit = routine,
                    onDismiss = { routineToEdit = null },
                    onSave = { title, desc, days, hr, min, cat, color, notify ->
                        viewModel.updateRoutine(
                            routine.copy(
                                title = title,
                                description = desc,
                                daysOfWeek = days.joinToString(","),
                                timeHour = hr,
                                timeMinute = min,
                                category = cat,
                                colorHex = color,
                                isNotificationEnabled = notify
                            )
                        )
                        routineToEdit = null
                    },
                    onDelete = {
                        viewModel.deleteRoutine(routine)
                        routineToEdit = null
                    }
                )
            }
        }
    }
}

// Helper to translate Category names to Icon vectors
fun getCategoryIcon(categoryName: String): ImageVector {
    return when (categoryName.lowercase()) {
        "fitness", "exercise", "workout" -> Icons.Default.FitnessCenter
        "work", "productivity", "study" -> Icons.Default.Work
        "wellness", "health", "care" -> Icons.Outlined.Spa
        "mind", "meditation", "spirit" -> Icons.Default.SelfImprovement
        "chores", "home", "household" -> Icons.Default.Home
        "learning", "read", "book" -> Icons.Default.Book
        else -> Icons.Default.Lightbulb
    }
}

// Parse hex string to Jetpack Compose Color
fun parseColorHex(hex: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: Exception) {
        Color(0xFF6200EE) // Default purple fallback
    }
}

@Composable
fun TodayTabContent(
    viewModel: RoutineViewModel,
    routines: List<Routine>,
    records: List<RoutineRecord>,
    selectedDate: String,
    selectedDateRecords: List<RoutineRecord>,
    onEditRoutine: (Routine) -> Unit
) {
    val context = LocalContext.current
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val sdfDay = SimpleDateFormat("EEE", Locale.getDefault())

    // Generate weekly date picker offsets
    val weekDates = remember(selectedDate) {
        val list = mutableListOf<Date>()
        val cal = Calendar.getInstance()
        
        // Find Monday of the current selected date's week
        val currentSelectedDate = try { sdf.parse(selectedDate) ?: Date() } catch (e: Exception) { Date() }
        cal.time = currentSelectedDate
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        
        for (i in 0..6) {
            list.add(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    // Filter routines scheduled for the selected weekday
    val selectedDayOfWeek = remember(selectedDate) {
        val doc = try { sdf.parse(selectedDate) ?: Date() } catch (e: Exception) { Date() }
        SimpleDateFormat("EEE", Locale.US).format(doc) // e.g. "Mon"
    }

    val scheduledRoutines = remember(routines, selectedDayOfWeek) {
        routines.filter { it.isScheduledForDay(selectedDayOfWeek) && it.isEnabled }
    }

    // Calculate completion rates for the selected day
    val progressStats = remember(scheduledRoutines, selectedDateRecords) {
        val total = scheduledRoutines.size
        val completed = selectedDateRecords.count { record ->
            record.status == "COMPLETED" && scheduledRoutines.any { it.id == record.routineId }
        }
        val percentage = if (total > 0) (completed.toFloat() / total) else 0f
        Pair(completed, total)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Title date block styled exactly like the design HTML
        val dateHeaderLabel = remember(selectedDate) {
            try {
                val parsed = sdf.parse(selectedDate) ?: Date()
                SimpleDateFormat("MMMM d", Locale.getDefault()).format(parsed)
            } catch (e: Exception) { selectedDate }
        }
        val dayOfWeekLabel = remember(selectedDate) {
            try {
                val parsed = sdf.parse(selectedDate) ?: Date()
                SimpleDateFormat("EEEE", Locale.getDefault()).format(parsed)
            } catch (e: Exception) { "" }
        }

        Column(modifier = Modifier.padding(bottom = 8.dp)) {
            Text(
                text = dayOfWeekLabel,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.padding(bottom = 2.dp)
            )
            Text(
                text = dateHeaderLabel,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        // Week Calendar Strip
        LazyRow(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("week_calendar_row")
        ) {
            items(weekDates) { date ->
                val dateStr = sdf.format(date)
                val dayName = sdfDay.format(date)
                val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(date)
                val isSelected = dateStr == selectedDate

                val dayRecords = records.filter { it.dateString == dateStr && it.status == "COMPLETED" }
                val dayScheduledCount = routines.filter { it.isScheduledForDay(SimpleDateFormat("EEE", Locale.US).format(date)) && it.isEnabled }.size
                val isFullyDone = dayScheduledCount > 0 && dayRecords.size >= dayScheduledCount

                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(64.dp)
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                        )
                        .clickable { viewModel.setSelectedDate(dateStr) }
                        .testTag("week_day_$dateStr"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = dayName.take(1).uppercase(),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = dayNum,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            fontSize = 16.sp
                        )
                        
                        // Small done dots
                        Spacer(modifier = Modifier.height(2.dp))
                        if (isFullyDone) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color(0xFF4CAF50),
                                        shape = CircleShape
                                    )
                            )
                        } else if (dayRecords.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color(0xFFFFC107),
                                        shape = CircleShape
                                    )
                            )
                        } else {
                            Spacer(modifier = Modifier.size(4.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Progress Summary Card
        val percentage = if (progressStats.second > 0) progressStats.first.toFloat() / progressStats.second else 1.0f
        val animatedProgress by animateFloatAsState(targetValue = percentage, label = "Progress animate")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val dateLabel = if (selectedDate == viewModel.getTodayDateString()) "Today" else {
                        try {
                            val parsed = sdf.parse(selectedDate) ?: Date()
                            SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(parsed)
                        } catch (e: Exception) { selectedDate }
                    }
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (progressStats.second > 0) {
                            "${progressStats.first} of ${progressStats.second} routines completed"
                        } else {
                            "No routines scheduled"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(60.dp)
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${(percentage * 100).toInt()}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Scheduled Items
        if (scheduledRoutines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Empty Habits list",
                        modifier = Modifier.size(50.dp),
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Nice day off! Nothing scheduled.",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.outline)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("today_routines_list")
            ) {
                items(scheduledRoutines) { routine ->
                    val record = selectedDateRecords.find { it.routineId == routine.id }
                    RoutineTodayCard(
                        routine = routine,
                        record = record,
                        onToggleComplete = { viewModel.toggleCompletion(routine.id, selectedDate) },
                        onToggleSkip = { viewModel.toggleSkipped(routine.id, selectedDate) },
                        onAddNoteVal = { notes -> viewModel.saveRecordNotes(routine.id, selectedDate, notes, record?.status ?: "COMPLETED") },
                        onEdit = { onEditRoutine(routine) }
                    )
                }
            }
        }
    }
}

@Composable
fun RoutineTodayCard(
    routine: Routine,
    record: RoutineRecord?,
    onToggleComplete: () -> Unit,
    onToggleSkip: () -> Unit,
    onAddNoteVal: (String) -> Unit,
    onEdit: () -> Unit
) {
    var expandedNotes by remember { mutableStateOf(false) }
    var notesText by remember(record) { mutableStateOf(record?.notes ?: "") }

    val routineColor = parseColorHex(routine.colorHex)
    val cardBackground by animateColorAsState(
        targetValue = when (record?.status) {
            "COMPLETED" -> MaterialTheme.colorScheme.primaryContainer
            "SKIPPED" -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "Color animation"
    )

    val cardBorder = if (record?.status == "COMPLETED") {
        BorderStroke(1.dp, Color.Transparent)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    val titleColor = when (record?.status) {
        "COMPLETED" -> MaterialTheme.colorScheme.onPrimaryContainer
        "SKIPPED" -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.onSurface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("routine_card_${routine.id}"),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        shape = RoundedCornerShape(28.dp),
        border = cardBorder
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Colored Indicator Pill & Icon
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(routineColor.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryIcon(routine.category),
                        contentDescription = "Routine category icon",
                        tint = routineColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Detail Information
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = routine.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = titleColor
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Alert Indicator
                        if (routine.isNotificationEnabled) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Alert On",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = routine.formattedTime + " • " + routine.category,
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                    )
                    if (routine.description.isNotBlank()) {
                        Text(
                            text = routine.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Interactive Action Trigger Buttons (Done or Skip)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Check button
                    FilledIconButton(
                        onClick = onToggleComplete,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (record?.status == "COMPLETED") Color(0xFF4CAF50) else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (record?.status == "COMPLETED") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("complete_btn_${routine.id}")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Mark Complete", modifier = Modifier.size(18.dp))
                    }

                    // Skip button
                    IconButton(
                        onClick = onToggleSkip,
                        modifier = Modifier
                            .size(38.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), CircleShape)
                            .testTag("skip_btn_${routine.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Block,
                            contentDescription = "Skip Routine",
                            tint = if (record?.status == "SKIPPED") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Edit helper
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Routine", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Expanded customized Notes trigger
            val hasRecord = record != null
            if (hasRecord) {
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedNotes = !expandedNotes },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Outlined.Note, contentDescription = "Note Icon", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (record!!.notes.isNotBlank()) record.notes else "Add a progress note...",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.outline,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(0.85f)
                        )
                    }
                    Icon(
                        imageVector = if (expandedNotes) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle note expansion",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedVisibility(
                    visible = expandedNotes,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { notesText = it },
                            placeholder = { Text("How did it go? Notes, obstacles, success details...") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(fontSize = 13.sp),
                            trailingIcon = {
                                IconButton(onClick = { onAddNoteVal(notesText) }) {
                                    Icon(Icons.Default.Save, contentDescription = "Save Note Button", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarTabContent(
    viewModel: RoutineViewModel,
    routines: List<Routine>,
    records: List<RoutineRecord>,
    selectedDate: String
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MM0", Locale.getDefault()) // Current month query template
    
    // Monthly View State State Management
    var currentCalendarMonth by remember { mutableStateOf(Calendar.getInstance()) }
    val monthTitle = remember(currentCalendarMonth) {
        val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        format.format(currentCalendarMonth.time)
    }

    // Days in Month calculations
    val calendarDays = remember(currentCalendarMonth) {
        val daysList = mutableListOf<Date?>()
        val tempCal = currentCalendarMonth.clone() as Calendar
        tempCal.set(Calendar.DAY_OF_MONTH, 1)

        // Find standard padded offsets (Monday to Sunday starting alignment)
        val dayOfWeekIndex = tempCal.get(Calendar.DAY_OF_WEEK) // Sunday = 1, Monday = 2
        // Make Mon = 0, Tue = 1, ..., Sun = 6
        val padding = if (dayOfWeekIndex == Calendar.SUNDAY) 6 else dayOfWeekIndex - 2
        for (i in 0 until padding) {
            daysList.add(null)
        }

        val totalDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (d in 1..totalDays) {
            tempCal.set(Calendar.DAY_OF_MONTH, d)
            daysList.add(tempCal.time)
        }
        daysList
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Month Grid header controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                val newCal = currentCalendarMonth.clone() as Calendar
                newCal.add(Calendar.MONTH, -1)
                currentCalendarMonth = newCal
            }) {
                Icon(Icons.Default.ChevronLeft, "Previous Month")
            }
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            IconButton(onClick = {
                val newCal = currentCalendarMonth.clone() as Calendar
                newCal.add(Calendar.MONTH, 1)
                currentCalendarMonth = newCal
            }) {
                Icon(Icons.Default.ChevronRight, "Next Month")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mon, Tue, Wed Grid Labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { dayLabel ->
                Text(
                    text = dayLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Grid Calendar Displays
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .testTag("month_grid")
        ) {
            items(calendarDays.size) { index ->
                val date = calendarDays[index]
                if (date == null) {
                    Spacer(modifier = Modifier.padding(6.dp))
                } else {
                    val dateStr = sdf.format(date)
                    val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(date)
                    val isSelected = dateStr == selectedDate

                    val dayRecords = records.filter { it.dateString == dateStr && it.status == "COMPLETED" }
                    val dayScheduled = routines.filter { it.isScheduledForDay(SimpleDateFormat("EEE", Locale.US).format(date)) && it.isEnabled }.size

                    val backgroundCircleColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        dayScheduled > 0 && dayRecords.size >= dayScheduled -> Color(0xFF4CAF50).copy(alpha = 0.15f) // Completed all
                        dayRecords.isNotEmpty() -> Color(0xFFFFC107).copy(alpha = 0.2f) // Completed partials
                        else -> Color.Transparent
                    }

                    val textIndicatorColor = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        dayScheduled > 0 && dayRecords.size >= dayScheduled -> Color(0xFF2E7D32)
                        dayRecords.isNotEmpty() -> Color(0xFFE65100)
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .aspectRatio(1f)
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(backgroundCircleColor)
                            .clickable { viewModel.setSelectedDate(dateStr) }
                            .testTag("cal_day_$dateStr")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = dayNum,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected || dayRecords.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                    color = textIndicatorColor
                                )
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date Selected details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                val formattedLabel = try {
                    val parsed = sdf.parse(selectedDate) ?: Date()
                    SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(parsed)
                } catch (e: Exception) { selectedDate }

                Text(
                    text = formattedLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(8.dp))

                val sortedRecordsForDay = records.filter { it.dateString == selectedDate }
                if (sortedRecordsForDay.isEmpty()) {
                    Text(
                        text = "No records recorded for this day yet. Toggle complete statuses directly on the 'Today' tab.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.outline)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.heightIn(max = 140.dp)
                    ) {
                        items(sortedRecordsForDay) { record ->
                            val matchingRoutine = routines.find { it.id == record.routineId }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val iconColor = parseColorHex(matchingRoutine?.colorHex ?: "#6200EE")
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(iconColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = matchingRoutine?.title ?: "Deleted Habit",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = record.status,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (record.status == "COMPLETED") Color(0xFF2E7D32) else Color(0xFFC62828),
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (record.notes.isNotBlank()) {
                                        Text(
                                            text = " (Note)",
                                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.outline)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsTabContent(
    viewModel: RoutineViewModel,
    routines: List<Routine>,
    records: List<RoutineRecord>
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // 1. Completion rate calculations
    val hasRecords = records.isNotEmpty()
    val totalRoutinesCount = routines.size
    val totalRecordsCount = records.size
    val completedRecordsCount = records.count { it.status == "COMPLETED" }

    // Average weekly rating
    val totalDaysActive = remember(records) {
        records.map { it.dateString }.distinct().size.coerceAtLeast(1)
    }

    // 2. Active streak calculations (days of sequential completions of at least 1 item)
    val longestStreakVal = remember(records) {
        var longest = 0
        var current = 0
        val datesWithCompletions = records
            .filter { it.status == "COMPLETED" }
            .map { it.dateString }
            .distinct()
            .sortedByDescending { it } // Sort latest first

        if (datesWithCompletions.isNotEmpty()) {
            val formatStr = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            try {
                var prevCal = Calendar.getInstance()
                // Starting today or yesterday
                val latestDateObj = formatStr.parse(datesWithCompletions[0])!!
                prevCal.time = latestDateObj

                current = 1
                longest = 1

                for (idx in 1 until datesWithCompletions.size) {
                    val nextDateObj = formatStr.parse(datesWithCompletions[idx])!!
                    val temp = Calendar.getInstance().apply { time = nextDateObj }
                    
                    // Subtract 1 day
                    val compareCal = prevCal.clone() as Calendar
                    compareCal.add(Calendar.DAY_OF_YEAR, -1)

                    if (temp.get(Calendar.YEAR) == compareCal.get(Calendar.YEAR) &&
                        temp.get(Calendar.DAY_OF_YEAR) == compareCal.get(Calendar.DAY_OF_YEAR)) {
                        current++
                        if (current > longest) longest = current
                    } else {
                        current = 1
                    }
                    prevCal = temp
                }
            } catch (e: Exception) {
                longest = datesWithCompletions.size
            }
        }
        longest
    }

    // 3. Last 7 Days History Bar values
    val last7DaysData = remember(records) {
        val list = mutableListOf<Pair<String, Float>>() // Mon -> Completion rate
        val format = SimpleDateFormat("EEE", Locale.getDefault())
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6) // Go back 6 days

        for (i in 0..6) {
            val dateStr = sdf.format(cal.time)
            val dayName = format.format(cal.time)
            val dayRecords = records.filter { it.dateString == dateStr }
            val completed = dayRecords.count { it.status == "COMPLETED" }
            val rate = if (dayRecords.isNotEmpty()) completed.toFloat() / dayRecords.size else 0f
            list.add(Pair(dayName, rate))
            cal.add(Calendar.DAY_OF_YEAR, 1) // Step forward
        }
        list
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High-level cards row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Streak Card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.LocalFireDepartment, "Streak Flow Icon", tint = Color(0xFFF57C00), modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (longestStreakVal > 0) "$longestStreakVal Days" else "0 Days",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(text = "Longest Streak 🔥", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    }
                }

                // Global Rate Card
                val overallRate = if (totalRecordsCount > 0) completedRecordsCount.toFloat() / totalRecordsCount else 0f
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.AutoMirrored.Filled.TrendingUp, "Overall Rate Icon", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${(overallRate * 100).toInt()}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(text = "Completion Rate 📈", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }

        // Custom Visualisation: Completion chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Last 7 Days Progress",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (!hasRecords) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No progress logs to generate weekly analytics.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        // Custom vector-based bar visualization
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            last7DaysData.forEach { (day, rate) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Height indicator
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight(0.85f)
                                            .width(18.dp)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight(rate.coerceAtLeast(0.08f)) // min visible
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                                .background(
                                                    if (rate >= 0.8f) Color(0xFF4CAF50)
                                                    else if (rate >= 0.4f) Color(0xFFFFB300)
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = day,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Habit Specific Breakdown Metrics (Card item lists)
        item {
            Text(
                text = "Habits Breakdown",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (routines.isEmpty()) {
            item {
                Text(
                    "Create routines first to evaluate habit-specific success rates.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.outline)
                )
            }
        } else {
            items(routines) { routine ->
                val routineColor = parseColorHex(routine.colorHex)
                val totalScheduledForHabit = records.count { it.routineId == routine.id }
                val completedForHabit = records.count { it.routineId == routine.id && it.status == "COMPLETED" }
                val rate = if (totalScheduledForHabit > 0) completedForHabit.toFloat() / totalScheduledForHabit else 0f

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(routineColor.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                getCategoryIcon(routine.category),
                                "icon stat",
                                tint = routineColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = routine.title,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            LinearProgressIndicator(
                                progress = { rate },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = routineColor,
                                trackColor = routineColor.copy(alpha = 0.12f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${(rate * 100).toInt()}% Completion",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.outline, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "$completedForHabit/$totalScheduledForHabit matches",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.outline)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Developer Sandbox Tool: Seed mock completed history instantly
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, "Auto Magic Star Icon", tint = Color(0xFFFFB300))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Seed Analytics Companion",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Seed your calendar with 14 days of simulated completion records to immediately see habits and visual statistics fully populated.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.generateMockHistory() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seed_data_button")
                    ) {
                        Text("Populate 14-Day Mock History")
                    }
                }
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRoutineDialog(
    routineToEdit: Routine? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, List<String>, Int, Int, String, String, Boolean) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(routineToEdit?.title ?: "") }
    var description by remember { mutableStateOf(routineToEdit?.description ?: "") }
    var timeHour by remember { mutableStateOf(routineToEdit?.timeHour ?: 8) }
    var timeMinute by remember { mutableStateOf(routineToEdit?.timeMinute ?: 0) }
    var category by remember { mutableStateOf(routineToEdit?.category ?: "Wellness") }
    var colorHex by remember { mutableStateOf(routineToEdit?.colorHex ?: "#2196F3") }
    var isNotificationEnabled by remember { mutableStateOf(routineToEdit?.isNotificationEnabled ?: true) }

    // Selected weekdays representation
    val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val initialSelectedDays = remember {
        routineToEdit?.daysOfWeek?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: weekdays
    }
    val selectedDays = remember { mutableStateListOf<String>().apply { addAll(initialSelectedDays) } }

    val categories = listOf("Wellness", "Fitness", "Work", "Learning", "Chores", "Custom")
    val colors = listOf("#2196F3", "#9C27B0", "#FF5722", "#4CAF50", "#E91E63", "#00BCD4", "#FFC107")

    var showTimePickerState by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("routine_dialog_container"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = if (routineToEdit != null) "Edit Habit" else "Create New Habit",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }

                // Title Inputs
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        placeholder = { Text("Drink Water, Standup run...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_title_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                }

                // Description
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description (Optional)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_desc_input"),
                        maxLines = 2
                    )
                }

                // Category Grid Selection
                item {
                    Text("Category", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { cat ->
                            val isSelected = category == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = getCategoryIcon(cat),
                                        contentDescription = cat,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            )
                        }
                    }
                }

                // Color selectors
                item {
                    Text("Indicator Accent Color", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(colors) { hex ->
                            val color = parseColorHex(hex)
                            val isSelected = colorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { colorHex = hex }
                            )
                        }
                    }
                }

                // Weekday selection
                item {
                    Text("Schedule Weekdays", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(weekdays) { day ->
                            val isSelected = selectedDays.contains(day)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (isSelected) {
                                        if (selectedDays.size > 1) { // Never allow empty days completely
                                            selectedDays.remove(day)
                                        }
                                    } else {
                                        selectedDays.add(day)
                                    }
                                },
                                label = { Text(day) }
                            )
                        }
                    }
                }

                // Custom Time pick helper
                item {
                    val displayTime = String.format(
                        "%02d:%02d %s",
                        if (timeHour == 0 || timeHour == 12) 12 else timeHour % 12,
                        timeMinute,
                        if (timeHour < 12) "AM" else "PM"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTimePickerState = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Reminder Time", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = displayTime, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
                        }
                        Icon(Icons.Default.AccessTime, contentDescription = "Time selector", tint = MaterialTheme.colorScheme.primary)
                    }

                    if (showTimePickerState) {
                        val state = rememberTimePickerState(
                            initialHour = timeHour,
                            initialMinute = timeMinute,
                            is24Hour = false
                        )
                        Dialog(onDismissRequest = { showTimePickerState = false }) {
                            Card(shape = RoundedCornerShape(16.dp)) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    TimePicker(state = state)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = { showTimePickerState = false }) { Text("Cancel") }
                                        TextButton(onClick = {
                                            timeHour = state.hour
                                            timeMinute = state.minute
                                            showTimePickerState = false
                                        }) { Text("Confirm") }
                                    }
                                }
                            }
                        }
                    }
                }

                // Toggle notification alerts
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notifications Alarm Alert", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = "Post alarms at scheduled routine times.", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = isNotificationEnabled,
                            onCheckedChange = { isNotificationEnabled = it },
                            modifier = Modifier.testTag("dialog_notification_switch")
                        )
                    }
                }

                // Finish Action Button Row (Cancel / Save / Delete)
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (routineToEdit != null && onDelete != null) {
                            Button(
                                onClick = onDelete,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("routine_delete_btn")
                            ) {
                                Text("Delete")
                            }
                        }

                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                if (title.isNotBlank()) {
                                    onSave(
                                        title,
                                        description,
                                        selectedDays.toList(),
                                        timeHour,
                                        timeMinute,
                                        category,
                                        colorHex,
                                        isNotificationEnabled
                                    )
                                }
                            },
                            enabled = title.isNotBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("routine_save_btn")
                        ) {
                            Text("Save")
                        }
                    }
                }
            }
        }
    }
}
