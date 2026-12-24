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

class TaskConfirmationActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appName =
            intent.getStringExtra("appName") ?: "App"

        val packageName =
            intent.getStringExtra("packageName") ?: ""

        setContent {

            TaskLockTheme {

                ConfirmationScreen(
                    appName = appName,
                    packageName = packageName
                )
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun ConfirmationScreen(
        appName: String,
        packageName: String
    ) {

        var remainingSeconds by remember {
            mutableStateOf(60)
        }

        var confirming by remember {
            mutableStateOf(false)
        }

        // =============================================
        // 1 MINUTE COUNTDOWN
        // =============================================

        LaunchedEffect(Unit) {

            while (
                remainingSeconds > 0 &&
                !confirming
            ) {

                delay(1000L)

                remainingSeconds--
            }

            // =========================================
            // CONFIRMATION TIME EXPIRED
            // =========================================

            if (
                remainingSeconds <= 0 &&
                !confirming
            ) {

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
            // SUCCESS ICON
            // -----------------------------------------

            Text(
                text = "✓",
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // -----------------------------------------
            // TITLE
            // -----------------------------------------

            Text(
                text = "Task Completed!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // -----------------------------------------
            // APP NAME
            // -----------------------------------------

            Text(
                text = appName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            Text(
                text = "Your task is complete. Confirm it to unlock the app.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(28.dp)
            )

            // -----------------------------------------
            // CONFIRMATION CARD
            // -----------------------------------------

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Confirmation Required",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = "${remainingSeconds}s",
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Confirm before the timer expires.",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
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

                    confirming = true

                    completeTask(
                        packageName
                    )
                },
                enabled = !confirming,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {

                Text(
                    text = "Confirm & Unlock",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // =================================================
    // COMPLETE TASK
    // =================================================

    private fun completeTask(
        packageName: String
    ) {

        if (
            !LockStorage.isTaskCompleted(
                context = this,
                packageName = packageName
            )
        ) {
            return
        }

        LockStorage.clearConfirmationPending(
            context = this,
            packageName = packageName
        )

        // ---------------------------------------------
        // TASK IS NO LONGER RUNNING
        // ---------------------------------------------

        LockStorage.setTaskRunning(
            context = this,
            packageName = packageName,
            running = false
        )

        // ---------------------------------------------
        // REMOVE OLD DEADLINE
        // ---------------------------------------------

        LockStorage.clearTaskDeadline(
            context = this,
            packageName = packageName
        )

        LockStorage.clearTaskCurrentCount(
            context = this,
            packageName = packageName
        )

        LockStorage.clearTaskCompleted(
            context = this,
            packageName = packageName
        )

        // ---------------------------------------------
        // UNLOCK APP
        // ---------------------------------------------

        LockStorage.setLocked(
            context = this,
            packageName = packageName,
            locked = false
        )

        // ---------------------------------------------
        // GIVE USER 5 MINUTES OF ACCESS
        // ---------------------------------------------

        LockStorage.setUnlockExpiry(
            context = this,
            packageName = packageName,
            durationMillis = 5 * 60 * 1000L
        )

        // =============================================
        // RESET TASKLOCK TO MAIN SCREEN
        // =============================================

        val mainIntent = Intent(
            this,
            MainActivity::class.java
        )

        mainIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        )

        startActivity(mainIntent)

        // =============================================
        // OPEN ORIGINAL APP
        // =============================================

        val launchIntent =
            packageManager.getLaunchIntentForPackage(
                packageName
            )

        if (launchIntent != null) {

            launchIntent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )

            startActivity(launchIntent)
        }

        finish()
    }

    // =================================================
    // TASK FAILED
    // =================================================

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
}