package com.example.tasklock


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import android.os.Bundle
import androidx.compose.ui.text.font.FontWeight
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.tasklock.ui.theme.TaskLockTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.remember
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.material3.HorizontalDivider
import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.RadioButton
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.Intent
import com.example.tasklock.ai.BasicAIVerificationEngine



data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: Drawable,
    var assignedTask: Task? = null,
    var isLocked: Boolean = false
)
data class Task(
    val name: String,
    val duration: Int,
    val durationUnit: String,
    val targetCount: Int = 0,
    val type: String = "TIMER",
    val deadline: Long = 0L,
    val verificationType: String = "MANUAL"
)
val taskList = mutableStateListOf<Task>()
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val savedTasks = LockStorage.loadTaskList(this)

        taskList.clear()
        taskList.addAll(savedTasks)
        setContent {
            TaskLockTheme {

                val navController = rememberNavController()
                val context = LocalContext.current

                val apps = remember {
                    mutableStateListOf<AppInfo>().apply {
                        addAll(getInstalledApps(context))
                    }
                }
                fun refreshApps() {
                    apps.clear()
                    apps.addAll(
                        getInstalledApps(context)
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {

                    composable("home") {
                        TaskLockHome(
                            onManageAppsClick = {
                                navController.navigate("manage_apps")
                            },
                            onTasksClick = {
                                navController.navigate("tasks")
                            }
                        )
                    }

                    composable("manage_apps") {

                        refreshApps()

                        ManageAppsScreen(
                            apps = apps,
                            onAssignTaskClick = { packageName ->
                                navController.navigate(
                                    "assign_task/$packageName"
                                )
                            }
                        )
                    }
                    composable("assign_task/{packageName}") { backStackEntry ->

                        val packageName =
                            backStackEntry.arguments?.getString("packageName") ?: ""

                        AssignTaskScreen(
                            packageName = packageName,
                            onTaskAssigned = { task ->

                                val app = apps.find {
                                    it.packageName == packageName
                                }

                                if (app != null) {

                                    app.assignedTask = task
                                    app.isLocked = true

                                    LockStorage.setTaskDuration(
                                        context = context,
                                        packageName = app.packageName,
                                        duration = task.duration,
                                        durationUnit = task.durationUnit
                                    )
                                    LockStorage.setTaskType(
                                        context = context,
                                        packageName = app.packageName,
                                        taskType = task.type
                                    )

                                    LockStorage.clearTaskDeadline(
                                        context = context,
                                        packageName = app.packageName
                                    )


                                    LockStorage.setLocked(
                                        context = context,
                                        packageName = app.packageName,
                                        locked = true
                                    )
                                }

                                navController.popBackStack()
                            }
                        )
                    }
                    composable("tasks") {
                        TasksScreen(
                            apps = apps,
                            onCreateTaskClick = {
                                navController.navigate("create_task")
                            }
                        )
                    }
                    composable("create_task") {
                        CreateTaskScreen(
                            onTaskSaved = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}

fun getInstalledApps(context: android.content.Context): List<AppInfo> {

    val packageManager = context.packageManager

    val packages = packageManager.getInstalledApplications(0)

    return packages
        .filter {
            packageManager.getLaunchIntentForPackage(it.packageName) != null
        }
        .map {
            AppInfo(
                name = it.loadLabel(packageManager).toString(),
                packageName = it.packageName,
                icon = it.loadIcon(packageManager),

                assignedTask = LockStorage.getAssignedTask(
                    context = context,
                    packageName = it.packageName
                ),

                isLocked = LockStorage.isLocked(
                    context = context,
                    packageName = it.packageName
                )
            )
        }
        .sortedBy {
            it.name.lowercase()
        }
}
fun getAppDisplayName(
    context: android.content.Context,
    packageName: String
): String {

    return try {

        val packageManager = context.packageManager

        val appInfo =
            packageManager.getApplicationInfo(
                packageName,
                0
            )

        packageManager
            .getApplicationLabel(appInfo)
            .toString()

    } catch (e: Exception) {

        packageName
    }
}
@Composable
fun TaskLockHome(
    onManageAppsClick: () -> Unit,
    onTasksClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(
            modifier = Modifier.weight(0.8f)
        )

        Text(
            text = "🔒",
            style = androidx.compose.material3.MaterialTheme.typography.displaySmall
        )

        Text(
            text = "TaskLock",
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = "Focus • Complete • Unlock",
            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = "Complete your assigned tasks before accessing distracting apps.",
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(40.dp)
        )

        androidx.compose.material3.Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onManageAppsClick
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Manage Apps",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Choose apps and assign tasks to them.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        androidx.compose.material3.Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onTasksClick
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Tasks",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Create and manage your tasks.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        Text(
            text = "Stay focused. One task at a time.",
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall
        )
        Button(
            onClick = {
                val result = BasicAIVerificationEngine().verify(
                    taskName = "Do 20 push-ups",
                    taskType = "COUNT"
                )

                println("AI RESULT: $result")

                val intent = Intent(
                    context,
                    AIVerificationActivity::class.java
                )

                context.startActivity(intent)
            }
        ) {
            Text("Test AI Camera")
        }
    }
}
@Composable
fun ManageAppsScreen(
    apps: List<AppInfo>,
    onAssignTaskClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        // Header
        Text(
            text = "Manage Apps",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Text(
            text = "Assign tasks and control app access.",
            fontSize = 14.sp,
            modifier = Modifier.padding(
                top = 4.dp,
                bottom = 16.dp
            )
        )

        if (apps.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No apps found",
                    fontSize = 16.sp
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {

                items(apps) { app ->

                    AppRow(
                        app = app,
                        onAssignTaskClick = {
                            onAssignTaskClick(app.packageName)
                        }
                    )
                }
            }
        }
    }
}
@Composable
fun AssignTaskScreen(
    packageName: String,
    onTaskAssigned: (Task) -> Unit
) {

    val context = LocalContext.current

    var selectedTask by remember {
        mutableStateOf<Task?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        // =========================================
        // HEADER
        // =========================================

        Text(
            text = "Assign Task",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Choose a task for this app",
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp)
        )


        // =========================================
        // APP INFORMATION
        // =========================================

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Selected App",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = getAppDisplayName(
                        context = context,
                        packageName = packageName
                    ),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = packageName,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }


        // =========================================
        // SELECT TASK
        // =========================================

        Text(
            text = "Select a task",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 24.dp)
        )


        // =========================================
        // TASK LIST
        // =========================================

        if (taskList.isEmpty()) {

            Text(
                text = "No tasks available.\nCreate a task first.",
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 16.dp)
            )

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 12.dp)
            ) {

                items(taskList) { task ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected = selectedTask == task,
                                onClick = {
                                    selectedTask = task
                                }
                            )


                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp)
                            ) {

                                // Task name

                                Text(
                                    text = task.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )


                                // Task details

                                if (task.type == "TIMER") {

                                    Text(
                                        text = "Timer: ${task.duration} ${task.durationUnit}",
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )

                                } else {

                                    Text(
                                        text = "Count: ${task.targetCount}",
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )

                                    Text(
                                        text = "Time limit: ${task.duration} ${task.durationUnit}",
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }


        // =========================================
        // ASSIGN BUTTON
        // =========================================

        Button(
            onClick = {

                val task = selectedTask

                if (task != null) {

                    // =====================================
                    // RESET OLD TASK STATE
                    // =====================================

                    LockStorage.clearTaskCurrentCount(
                        context = context,
                        packageName = packageName
                    )

                    LockStorage.clearTaskCompleted(
                        context = context,
                        packageName = packageName
                    )

                    LockStorage.clearConfirmationPending(
                        context = context,
                        packageName = packageName
                    )

                    // =====================================
                    // SAVE TASK NAME
                    // =====================================

                    LockStorage.setTaskName(
                        context = context,
                        packageName = packageName,
                        taskName = task.name
                    )

                    // =====================================
                    // SAVE TASK DURATION / TIME LIMIT
                    // =====================================

                    LockStorage.setTaskDuration(
                        context = context,
                        packageName = packageName,
                        duration = task.duration,
                        durationUnit = task.durationUnit
                    )

                    // =====================================
                    // SAVE TASK TYPE
                    // =====================================

                    LockStorage.setTaskType(
                        context = context,
                        packageName = packageName,
                        taskType = task.type
                    )
                    // =====================================
// SAVE VERIFICATION TYPE
// =====================================

                    LockStorage.setVerificationType(
                        context = context,
                        packageName = packageName,
                        verificationType = task.verificationType
                    )

                    // =====================================
                    // SAVE TARGET COUNT
                    // =====================================

                    if (task.type == "COUNT") {

                        LockStorage.setTaskTargetCount(
                            context = context,
                            packageName = packageName,
                            targetCount = task.targetCount
                        )

                        // IMPORTANT:
                        // New count task always starts from 0

                        LockStorage.setTaskCurrentCount(
                            context = context,
                            packageName = packageName,
                            currentCount = 0
                        )

                    } else {

                        LockStorage.setTaskTargetCount(
                            context = context,
                            packageName = packageName,
                            targetCount = 0
                        )
                    }

                    // =====================================
                    // CLEAR OLD DEADLINE
                    // =====================================

                    LockStorage.clearTaskDeadline(
                        context = context,
                        packageName = packageName
                    )

                    // =====================================
                    // CLEAR OLD UNLOCK PERIOD
                    // =====================================

                    LockStorage.clearUnlockExpiry(
                        context = context,
                        packageName = packageName
                    )

                    // =====================================
                    // TASK IS NOT RUNNING YET
                    // =====================================

                    LockStorage.setTaskRunning(
                        context = context,
                        packageName = packageName,
                        running = false
                    )

                    // =====================================
                    // LOCK THE APP
                    // =====================================

                    LockStorage.setLocked(
                        context = context,
                        packageName = packageName,
                        locked = true
                    )

                    // =====================================
                    // SEND TASK BACK TO MAIN ACTIVITY
                    // =====================================

                    onTaskAssigned(task)
                }
            },

            enabled = selectedTask != null,

            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {

            Text(
                text = "Assign Task"
            )
        }
    }
}
@Composable
fun TasksScreen(
    apps: List<AppInfo>,
    onCreateTaskClick: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // HEADER
        Text(
            text = "Tasks",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = "Create and manage your focus tasks.",
            fontSize = 14.sp,
            modifier = Modifier.padding(
                top = 4.dp,
                bottom = 16.dp
            )
        )

        if (taskList.isEmpty()) {

            // EMPTY STATE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "📋",
                        fontSize = 40.sp
                    )

                    Text(
                        text = "No tasks yet",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    Text(
                        text = "Create a task to get started.",
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

        } else {

            // TASK LIST
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {

                items(taskList) { task ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = task.name,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = if (task.type == "TIMER")
                                            "⏱ TIMER"
                                        else
                                            "🔢 COUNT",
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )

                                    Spacer(
                                        modifier = Modifier.height(6.dp)
                                    )

                                    if (task.type == "TIMER") {

                                        Text(
                                            text = "Duration: ${task.duration} ${task.durationUnit}",
                                            fontSize = 14.sp
                                        )

                                    } else {

                                        Text(
                                            text = "Target: ${task.targetCount}",
                                            fontSize = 14.sp
                                        )

                                        Text(
                                            text = "Time limit: ${task.duration} ${task.durationUnit}",
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }

                                // DELETE BUTTON
                                OutlinedButton(
                                    onClick = {

                                        // Find all installed apps
                                        val installedApps = getInstalledApps(context)

                                        // Check which apps have this task assigned
                                        installedApps.forEach { installedApp ->

                                            val assignedTaskName =
                                                LockStorage.getTaskName(
                                                    context = context,
                                                    packageName = installedApp.packageName
                                                )

                                            if (assignedTaskName == task.name) {

                                                // Clear saved assignment
                                                LockStorage.clearTaskAssignment(
                                                    context = context,
                                                    packageName = installedApp.packageName
                                                )

                                                // Clear assignment from the existing AppInfo
                                                apps.find {
                                                    it.packageName == installedApp.packageName
                                                }?.let { app ->

                                                    app.assignedTask = null
                                                    app.isLocked = false
                                                }
                                            }
                                        }

                                        // Remove task from task list
                                        taskList.remove(task)

                                        // Save updated task list
                                        LockStorage.saveTaskList(
                                            context = context,
                                            taskList = taskList
                                        )
                                    }
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
            }
        }

        // CREATE TASK BUTTON
        Button(
            onClick = onCreateTaskClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text(
                text = "＋ Create Task"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    onTaskSaved: () -> Unit
) {
    val context = LocalContext.current

    var taskName by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf("Minutes") }
    var targetCount by remember { mutableStateOf("") }
    var timeLimit by remember { mutableStateOf("") }
    var selectedTimeUnit by remember { mutableStateOf("Minutes") }
    var selectedTaskType by remember { mutableStateOf("TIMER") }
    var selectedVerificationType by remember {
        mutableStateOf("MANUAL")
    }

    var errorMessage by remember { mutableStateOf("") }

    var taskTypeExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var timeUnitExpanded by remember { mutableStateOf(false) }
    var verificationTypeExpanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        // -----------------------------
        // HEADER
        // -----------------------------

        Text(
            text = "Create Task",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Set up a task to unlock your selected app.",
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp)
        )


        // -----------------------------
        // TASK NAME
        // -----------------------------

        OutlinedTextField(
            value = taskName,
            onValueChange = {
                taskName = it
                errorMessage = ""
            },
            label = {
                Text("Task name")
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        )


        // -----------------------------
        // TASK TYPE
        // -----------------------------

        ExposedDropdownMenuBox(
            expanded = taskTypeExpanded,
            onExpandedChange = {
                taskTypeExpanded = !taskTypeExpanded
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {

            OutlinedTextField(
                value = when (selectedTaskType) {
                    "TIMER" -> "Timer"
                    "COUNT" -> "Count"
                    else -> "Timer"
                },
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = {
                    Text("Task Type")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = taskTypeExpanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = taskTypeExpanded,
                onDismissRequest = {
                    taskTypeExpanded = false
                }
            ) {

                DropdownMenuItem(
                    text = {
                        Text("Timer")
                    },
                    onClick = {
                        selectedTaskType = "TIMER"
                        taskTypeExpanded = false
                        errorMessage = ""
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text("Count")
                    },
                    onClick = {
                        selectedTaskType = "COUNT"
                        taskTypeExpanded = false
                        errorMessage = ""
                    }
                )
            }
        }
        ExposedDropdownMenuBox(
            expanded = verificationTypeExpanded,
            onExpandedChange = {
                verificationTypeExpanded = !verificationTypeExpanded
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {

            OutlinedTextField(
                value = when (selectedVerificationType) {
                    "MANUAL" -> "Manual"
                    "AI" -> "AI"
                    else -> "Manual"
                },
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = {
                    Text("Verification")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = verificationTypeExpanded
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = verificationTypeExpanded,
                onDismissRequest = {
                    verificationTypeExpanded = false
                }
            ) {

                DropdownMenuItem(
                    text = {
                        Text("Manual")
                    },
                    onClick = {
                        selectedVerificationType = "MANUAL"
                        verificationTypeExpanded = false
                    }
                )

                DropdownMenuItem(
                    text = {
                        Text("AI")
                    },
                    onClick = {
                        selectedVerificationType = "AI"
                        verificationTypeExpanded = false
                    }
                )
            }
        }


        // =========================================================
        // TIMER TASK
        // =========================================================

        if (selectedTaskType == "TIMER") {

            OutlinedTextField(
                value = duration,
                onValueChange = {
                    duration = it
                    errorMessage = ""
                },
                label = {
                    Text("Duration")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )


            ExposedDropdownMenuBox(
                expanded = unitExpanded,
                onExpandedChange = {
                    unitExpanded = !unitExpanded
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {

                OutlinedTextField(
                    value = selectedUnit,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    label = {
                        Text("Time Unit")
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = unitExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = unitExpanded,
                    onDismissRequest = {
                        unitExpanded = false
                    }
                ) {

                    DropdownMenuItem(
                        text = {
                            Text("Seconds")
                        },
                        onClick = {
                            selectedUnit = "Seconds"
                            unitExpanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Minutes")
                        },
                        onClick = {
                            selectedUnit = "Minutes"
                            unitExpanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Hours")
                        },
                        onClick = {
                            selectedUnit = "Hours"
                            unitExpanded = false
                        }
                    )
                }
            }
        }


        // =========================================================
        // COUNT TASK
        // =========================================================

        if (selectedTaskType == "COUNT") {

            OutlinedTextField(
                value = targetCount,
                onValueChange = {
                    targetCount = it
                    errorMessage = ""
                },
                label = {
                    Text("Target Count")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )


            OutlinedTextField(
                value = timeLimit,
                onValueChange = {
                    timeLimit = it
                    errorMessage = ""
                },
                label = {
                    Text("Time Limit")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )


            ExposedDropdownMenuBox(
                expanded = timeUnitExpanded,
                onExpandedChange = {
                    timeUnitExpanded = !timeUnitExpanded
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {

                OutlinedTextField(
                    value = selectedTimeUnit,
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    label = {
                        Text("Time Unit")
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = timeUnitExpanded
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = timeUnitExpanded,
                    onDismissRequest = {
                        timeUnitExpanded = false
                    }
                ) {

                    DropdownMenuItem(
                        text = {
                            Text("Seconds")
                        },
                        onClick = {
                            selectedTimeUnit = "Seconds"
                            timeUnitExpanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Minutes")
                        },
                        onClick = {
                            selectedTimeUnit = "Minutes"
                            timeUnitExpanded = false
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Text("Hours")
                        },
                        onClick = {
                            selectedTimeUnit = "Hours"
                            timeUnitExpanded = false
                        }
                    )
                }
            }
        }


        // =========================================================
        // ERROR MESSAGE
        // =========================================================

        if (errorMessage.isNotEmpty()) {

            Text(
                text = errorMessage,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }


        // =========================================================
        // SAVE TASK
        // =========================================================

        Button(
            onClick = {

                if (taskName.isBlank()) {
                    errorMessage = "Please enter a task name."
                    return@Button
                }

                if (selectedTaskType == "TIMER") {

                    val durationValue = duration.toIntOrNull()

                    if (durationValue == null || durationValue <= 0) {
                        errorMessage = "Please enter a valid duration."
                        return@Button
                    }

                    val newTask = Task(
                        name = taskName,
                        duration = durationValue,
                        durationUnit = selectedUnit,
                        targetCount = 0,
                        type = "TIMER",
                        verificationType = selectedVerificationType
                    )

                    taskList.add(newTask)

                    LockStorage.saveTaskList(
                        context = context,
                        taskList = taskList
                    )

                } else {

                    val countValue = targetCount.toIntOrNull()
                    val timeValue = timeLimit.toIntOrNull()

                    if (countValue == null || countValue <= 0) {
                        errorMessage = "Please enter a valid target count."
                        return@Button
                    }

                    if (timeValue == null || timeValue <= 0) {
                        errorMessage = "Please enter a valid time limit."
                        return@Button
                    }

                    val newTask = Task(
                        name = taskName,
                        duration = timeValue,
                        durationUnit = selectedTimeUnit,
                        targetCount = countValue,
                        type = "COUNT",
                        verificationType = selectedVerificationType
                    )

                    taskList.add(newTask)

                    LockStorage.saveTaskList(
                        context = context,
                        taskList = taskList
                    )
                }

                errorMessage = ""
                onTaskSaved()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) {
            Text("Save Task")
        }
    }
}
@Composable
fun AppRow(
    app: AppInfo,
    onAssignTaskClick: () -> Unit
) {
    val context = LocalContext.current
    val bitmap = app.icon.toBitmap().asImageBitmap()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            // TOP PART: ICON + APP INFORMATION
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    bitmap = bitmap,
                    contentDescription = app.name,
                    modifier = Modifier.size(52.dp)
                )

                Spacer(
                    modifier = Modifier.width(14.dp)
                )

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = app.name,
                        fontSize = 18.sp
                    )

                    Text(
                        text = app.packageName,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    // STATUS
                    Text(
                        text = "Status: ${
                            LockStorage.getTaskStatus(
                                context = context,
                                packageName = app.packageName
                            )
                        }",
                        fontSize = 13.sp
                    )

                    if (app.assignedTask == null) {

                        Text(
                            text = "No task assigned",
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                    } else {

                        Text(
                            text = "Task: ${app.assignedTask!!.name}",
                            fontSize = 18.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        if (app.assignedTask!!.type == "TIMER") {

                            Text(
                                text = "Timer: ${app.assignedTask!!.duration} ${app.assignedTask!!.durationUnit}",
                                fontSize = 13.sp
                            )

                        } else {

                            Text(
                                text = "Count: ${app.assignedTask!!.targetCount}",
                                fontSize = 13.sp
                            )

                            Text(
                                text = "Time limit: ${app.assignedTask!!.duration} ${app.assignedTask!!.durationUnit}",
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = "Verification: ${
                                when (app.assignedTask!!.verificationType) {
                                    "AI" -> "AI"
                                    "MANUAL" -> "Manual"
                                    else -> "Manual"
                                }
                            }",
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            // BOTTOM PART: BUTTONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(
                    onClick = onAssignTaskClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (app.assignedTask == null)
                            "Assign Task"
                        else
                            "Change Task"
                    )
                }

                Button(
                    onClick = {

                        app.isLocked = !app.isLocked

                        LockStorage.setLocked(
                            context = context,
                            packageName = app.packageName,
                            locked = app.isLocked
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (app.isLocked)
                            "Unlock"
                        else
                            "Lock"
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun TaskLockHomePreview() {
    TaskLockTheme {
        TaskLockHome(
            onManageAppsClick = {},
            onTasksClick = {}
        )
    }
}