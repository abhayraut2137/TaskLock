package com.example.tasklock

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tasklock.ui.theme.TaskLockTheme
import kotlinx.coroutines.delay

class TaskExecutionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appName =
            intent.getStringExtra("appName") ?: "App"

        val packageName =
            intent.getStringExtra("packageName") ?: ""

        val taskType =
            LockStorage.getTaskType(
                context = this,
                packageName = packageName
            )

        val duration =
            LockStorage.getTaskDuration(
                context = this,
                packageName = packageName
            )

        val durationUnit =
            LockStorage.getTaskDurationUnit(
                context = this,
                packageName = packageName
            )

        val targetCount =
            LockStorage.getTaskTargetCount(
                context = this,
                packageName = packageName
            )

        setContent {

            TaskLockTheme {

                if (taskType == "COUNT") {

                    CountTaskScreen(
                        appName = appName,
                        packageName = packageName,
                        targetCount = targetCount,
                        duration = duration,
                        durationUnit = durationUnit
                    )

                } else {

                    TimerTaskScreen(
                        appName = appName,
                        packageName = packageName,
                        duration = duration,
                        durationUnit = durationUnit
                    )
                }
            }
        }
    }

    // =====================================================
    // CONVERT TIME
    // =====================================================

    private fun getDurationMillis(
        duration: Int,
        durationUnit: String
    ): Long {

        return when (durationUnit) {

            "Seconds" -> duration * 1000L

            "Minutes" -> duration * 60 * 1000L

            "Hours" -> duration * 60 * 60 * 1000L

            else -> 0L
        }
    }

    // =====================================================
    // TIMER TASK
    // =====================================================

    @Composable
    private fun TimerTaskScreen(
        appName: String,
        packageName: String,
        duration: Int,
        durationUnit: String
    ) {

        var remainingMillis by remember {

            mutableStateOf(
                (
                        LockStorage.getTaskDeadline(
                            context = this@TaskExecutionActivity,
                            packageName = packageName
                        ) - System.currentTimeMillis()
                        ).coerceAtLeast(0L)
            )
        }

        var taskCompleted by remember {
            mutableStateOf(false)
        }

        // =============================================
        // TASK TIMER
        // =============================================

        LaunchedEffect(Unit) {

            LockStorage.setTaskRunning(
                context = this@TaskExecutionActivity,
                packageName = packageName,
                running = true
            )

            while (
                remainingMillis > 0L &&
                !taskCompleted
            ) {

                delay(1000L)

                remainingMillis =
                    (remainingMillis - 1000L)
                        .coerceAtLeast(0L)
            }

            // =========================================
            // TIME LIMIT EXPIRED
            // =========================================

            if (!taskCompleted) {

                remainingMillis = 0L

                showExpiredScreen(
                    appName = appName,
                    packageName = packageName
                )
            }
        }

        // =============================================
        // UI
        // =============================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // -----------------------------------------
            // HEADER
            // -----------------------------------------

            Text(
                text = "🔒",
                fontSize = 44.sp
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "TaskLock",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // -----------------------------------------
            // APP NAME
            // -----------------------------------------

            Text(
                text = appName,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Complete the task before time runs out.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )


            // -----------------------------------------
            // TIMER CARD
            // -----------------------------------------

            Card(
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Time Remaining",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = formatTime(
                            remainingMillis
                        ),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(28.dp)
            )


            // -----------------------------------------
            // COMPLETE TASK BUTTON
            // -----------------------------------------

            Button(
                onClick = {

                    taskCompleted = true

                    LockStorage.setTaskRunning(
                        context = this@TaskExecutionActivity,
                        packageName = packageName,
                        running = false
                    )

                    LockStorage.setTaskCompleted(
                        context = this@TaskExecutionActivity,
                        packageName = packageName,
                        completed = true
                    )

                    LockStorage.setConfirmationPending(
                        context = this@TaskExecutionActivity,
                        packageName = packageName,
                        pending = true
                    )

                    showConfirmationScreen(
                        appName = appName,
                        packageName = packageName
                    )
                },
                enabled = !taskCompleted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {

                Text(
                    text = "Complete Task",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // =====================================================
    // COUNT TASK
    // =====================================================

    @Composable
    private fun CountTaskScreen(
        appName: String,
        packageName: String,
        targetCount: Int,
        duration: Int,
        durationUnit: String
    ) {

        var currentCount by remember {

            mutableStateOf(
                LockStorage.getTaskCurrentCount(
                    context = this@TaskExecutionActivity,
                    packageName = packageName
                )
            )
        }

        var remainingMillis by remember {

            mutableStateOf(
                (
                        LockStorage.getTaskDeadline(
                            context = this@TaskExecutionActivity,
                            packageName = packageName
                        ) - System.currentTimeMillis()
                        ).coerceAtLeast(0L)
            )
        }

        var taskCompleted by remember {
            mutableStateOf(false)
        }

        // ---------------------------------------------
        // COUNT TASK TIMER
        // ---------------------------------------------

        LaunchedEffect(Unit) {

            LockStorage.setTaskRunning(
                context = this@TaskExecutionActivity,
                packageName = packageName,
                running = true
            )

            while (
                remainingMillis > 0L &&
                !taskCompleted
            ) {

                delay(1000L)

                remainingMillis =
                    (remainingMillis - 1000L)
                        .coerceAtLeast(0L)
            }

            // -----------------------------------------
            // TIME EXPIRED BEFORE COMPLETION
            // -----------------------------------------

            if (!taskCompleted) {

                remainingMillis = 0L

                showExpiredScreen(
                    appName = appName,
                    packageName = packageName
                )
            }
        }

        // ---------------------------------------------
        // UI
        // ---------------------------------------------

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // -----------------------------------------
            // HEADER
            // -----------------------------------------

            Text(
                text = "🔒",
                fontSize = 44.sp
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "TaskLock",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // -----------------------------------------
            // APP NAME
            // -----------------------------------------

            Text(
                text = appName,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Complete the required count before time runs out.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )


            // -----------------------------------------
            // COUNT CARD
            // -----------------------------------------

            Card(
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Progress",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "$currentCount / $targetCount",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(16.dp)
            )


            // -----------------------------------------
            // TIME REMAINING
            // -----------------------------------------

            Card(
                modifier = Modifier
                    .fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Time Remaining",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = formatTime(remainingMillis),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(24.dp)
            )


            // -----------------------------------------
            // +1 BUTTON
            // -----------------------------------------

            Button(
                onClick = {

                    if (
                        currentCount < targetCount &&
                        remainingMillis > 0L
                    ) {

                        currentCount++

                        LockStorage.setTaskCurrentCount(
                            context = this@TaskExecutionActivity,
                            packageName = packageName,
                            currentCount = currentCount
                        )

                        // ---------------------------------
                        // TARGET REACHED
                        // ---------------------------------

                        if (currentCount >= targetCount) {

                            taskCompleted = true

                            // Confirmation is now required
                            LockStorage.setConfirmationPending(
                                context = this@TaskExecutionActivity,
                                packageName = packageName,
                                pending = true
                            )

                            LockStorage.setTaskRunning(
                                context = this@TaskExecutionActivity,
                                packageName = packageName,
                                running = false
                            )

                            LockStorage.setTaskCompleted(
                                context = this@TaskExecutionActivity,
                                packageName = packageName,
                                completed = true
                            )

                            showConfirmationScreen(
                                appName = appName,
                                packageName = packageName
                            )
                        }
                    }
                },
                enabled = !taskCompleted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {

                Text(
                    text = "+1",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }


    // =====================================================
    // 1 MINUTE CONFIRMATION
    // =====================================================

    private fun showConfirmationScreen(
        appName: String,
        packageName: String
    ) {

        val intent = Intent(
            this,
            TaskConfirmationActivity::class.java
        )

        intent.putExtra(
            "appName",
            appName
        )

        intent.putExtra(
            "packageName",
            packageName
        )

        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK
        )

        startActivity(intent)

        finish()
    }


    // =====================================================
    // TASK FAILED
    // =====================================================

    private fun showExpiredScreen(
        appName: String,
        packageName: String
    ) {

        LockStorage.setTaskRunning(
            context = this,
            packageName = packageName,
            running = false
        )

        LockStorage.setLocked(
            context = this,
            packageName = packageName,
            locked = true
        )

        val intent = Intent(
            this,
            TaskExpiredActivity::class.java
        )

        intent.putExtra(
            "appName",
            appName
        )

        intent.putExtra(
            "packageName",
            packageName
        )

        intent.putExtra(
            "duration",
            LockStorage.getTaskDuration(
                this,
                packageName
            )
        )

        intent.putExtra(
            "durationUnit",
            LockStorage.getTaskDurationUnit(
                this,
                packageName
            )
        )

        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK
        )

        startActivity(intent)

        finish()
    }


    // =====================================================
    // FORMAT TIMER
    // =====================================================

    private fun formatTime(
        millis: Long
    ): String {

        val totalSeconds =
            millis / 1000L

        val minutes =
            totalSeconds / 60

        val seconds =
            totalSeconds % 60

        return String.format(
            "%02d:%02d",
            minutes,
            seconds
        )
    }
}