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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tasklock.ui.theme.TaskLockTheme

class TaskExpiredActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appName =
            intent.getStringExtra("appName") ?: "This app"

        val packageName =
            intent.getStringExtra("packageName") ?: ""

        setContent {

            TaskLockTheme {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    // -----------------------------------------
                    // EXPIRED ICON
                    // -----------------------------------------

                    Text(
                        text = "⏰",
                        fontSize = 52.sp
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    // -----------------------------------------
                    // TITLE
                    // -----------------------------------------

                    Text(
                        text = "Time Expired",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    // -----------------------------------------
                    // APP NAME
                    // -----------------------------------------

                    Text(
                        text = appName,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "The task time limit has been exceeded.",
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(28.dp)
                    )

                    // -----------------------------------------
                    // INFORMATION CARD
                    // -----------------------------------------

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = "Task not completed",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Restart the task to try again.",
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(28.dp)
                    )

                    // -----------------------------------------
                    // RESTART TASK
                    // -----------------------------------------

                    Button(
                        onClick = {

                            val duration = intent.getIntExtra(
                                "duration",
                                0
                            )

                            val durationUnit = intent.getStringExtra(
                                "durationUnit"
                            ) ?: ""

                            val durationMillis = when (durationUnit) {

                                "Seconds" ->
                                    duration * 1000L

                                "Minutes" ->
                                    duration * 60 * 1000L

                                "Hours" ->
                                    duration * 60 * 60 * 1000L

                                else ->
                                    return@Button
                            }

                            // Start a NEW attempt
                            val newDeadline =
                                System.currentTimeMillis() +
                                        durationMillis

                            LockStorage.setTaskDeadline(
                                context = this@TaskExpiredActivity,
                                packageName = packageName,
                                deadline = newDeadline
                            )

                            // Keep app locked
                            LockStorage.setLocked(
                                context = this@TaskExpiredActivity,
                                packageName = packageName,
                                locked = true
                            )

                            // Open the original app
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
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {

                        Text(
                            text = "Restart Task",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}