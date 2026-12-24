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

class LockScreenActivity : ComponentActivity() {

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

                    // ---------------------------------------------
                    // LOCK ICON
                    // ---------------------------------------------

                    Text(
                        text = "🔒",
                        fontSize = 48.sp
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )


                    // ---------------------------------------------
                    // TITLE
                    // ---------------------------------------------

                    Text(
                        text = "$appName is locked",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )


                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )


                    // ---------------------------------------------
                    // DESCRIPTION
                    // ---------------------------------------------

                    Text(
                        text = "Complete your assigned task to access this app.",
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )


                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )


                    // ---------------------------------------------
                    // TASK INFORMATION CARD
                    // ---------------------------------------------

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {

                            Text(
                                text = "Task Required",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Complete your assigned task before the time limit expires.",
                                fontSize = 14.sp
                            )
                        }
                    }


                    Spacer(
                        modifier = Modifier.height(28.dp)
                    )


                    // ---------------------------------------------
                    // START TASK BUTTON
                    // ---------------------------------------------

                    Button(
                        onClick = {

                            // ---------------------------------------------
                            // GET ASSIGNED TASK INFORMATION
                            // ---------------------------------------------

                            val duration =
                                LockStorage.getTaskDuration(
                                    context = this@LockScreenActivity,
                                    packageName = packageName
                                )

                            val durationUnit =
                                LockStorage.getTaskDurationUnit(
                                    context = this@LockScreenActivity,
                                    packageName = packageName
                                )

                            val taskType =
                                LockStorage.getTaskType(
                                    context = this@LockScreenActivity,
                                    packageName = packageName
                                )

                            // ---------------------------------------------
                            // CONVERT TIME TO MILLISECONDS
                            // ---------------------------------------------

                            val durationMillis = when (durationUnit) {

                                "Seconds" -> duration * 1000L

                                "Minutes" -> duration * 60 * 1000L

                                "Hours" -> duration * 60 * 60 * 1000L

                                else -> 0L
                            }

                            // ---------------------------------------------
                            // START TASK TIMER NOW
                            // ---------------------------------------------

                            val deadline =
                                System.currentTimeMillis() + durationMillis

                            LockStorage.setTaskDeadline(
                                context = this@LockScreenActivity,
                                packageName = packageName,
                                deadline = deadline
                            )

                            // Mark task as running
                            LockStorage.setTaskRunning(
                                context = this@LockScreenActivity,
                                packageName = packageName,
                                running = true
                            )

                            // ---------------------------------------------
                            // OPEN TASK EXECUTION SCREEN
                            // ---------------------------------------------

                            val intent = Intent(
                                this@LockScreenActivity,
                                TaskExecutionActivity::class.java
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
                                duration
                            )

                            intent.putExtra(
                                "durationUnit",
                                durationUnit
                            )

                            // IMPORTANT:
                            // Your current LockStorage doesn't appear
                            // to store the task type yet.
                            //
                            // So don't add taskType here until we
                            // connect the task type properly.

                            startActivity(intent)

                            finish()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Start Task",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}