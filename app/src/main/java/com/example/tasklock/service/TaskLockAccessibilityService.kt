package com.example.tasklock.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.os.Build
import com.example.tasklock.AIVerificationActivity
import com.example.tasklock.LockScreenActivity
import com.example.tasklock.LockStorage
import com.example.tasklock.TaskExecutionActivity
import com.example.tasklock.TaskConfirmationActivity
import com.example.tasklock.TaskLockForegroundService

class TaskLockAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {

        super.onServiceConnected()

        android.util.Log.d(
            "TASKLOCK_SERVICE",
            "Accessibility Service Connected"
        )

        // =============================================
        // START FOREGROUND MONITORING SERVICE
        // =============================================

        val serviceIntent =
            Intent(
                this,
                TaskLockForegroundService::class.java
            )

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {

            startForegroundService(
                serviceIntent
            )

        } else {

            startService(
                serviceIntent
            )
        }
    }

    override fun onAccessibilityEvent(
        event: AccessibilityEvent?
    ) {

        if (
            event?.eventType !=
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        ) {
            return
        }

        val packageName =
            event.packageName?.toString()
                ?: return

        // =====================================================
        // GET PROPER APP NAME
        // Example:
        // packageName = com.android.chrome
        // appName     = Chrome
        // =====================================================

        val appName = getAppName(packageName)

        // =====================================================
        // IGNORE TASKLOCK ITSELF
        // =====================================================

        if (packageName == "com.example.tasklock") {
            return
        }

        // =====================================================
        // 1. DOES THIS APP HAVE A TASK?
        // =====================================================

        if (
            !LockStorage.hasTask(
                context = this,
                packageName = packageName
            )
        ) {
            return
        }

        // =====================================================
        // 2. CHECK TEMPORARY UNLOCK
        // IMPORTANT: THIS MUST COME BEFORE isLocked()
        // =====================================================

        val unlockExpiry =
            LockStorage.getUnlockExpiry(
                context = this,
                packageName = packageName
            )

        if (unlockExpiry != 0L) {

            // ---------------------------------------------
            // TEMPORARY UNLOCK STILL ACTIVE
            // ---------------------------------------------

            if (
                System.currentTimeMillis() < unlockExpiry
            ) {

                android.util.Log.d(
                    "TASKLOCK_SERVICE",
                    "TEMPORARY UNLOCK ACTIVE: $packageName"
                )

                return
            }

            // ---------------------------------------------
            // TEMPORARY UNLOCK EXPIRED
            // ---------------------------------------------

            android.util.Log.d(
                "TASKLOCK_SERVICE",
                "UNLOCK EXPIRED - RELOCKING: $packageName"
            )

            // Remove old expiry
            LockStorage.clearUnlockExpiry(
                context = this,
                packageName = packageName
            )

            // Lock the app again
            LockStorage.setLocked(
                context = this,
                packageName = packageName,
                locked = true
            )
        }

        // =====================================================
        // 3. IS THE APP LOCKED?
        // =====================================================

        if (
            !LockStorage.isLocked(
                context = this,
                packageName = packageName
            )
        ) {
            return
        }

        // =====================================================
        // 4. CONFIRMATION PENDING
        // =====================================================

        if (
            LockStorage.isConfirmationPending(
                context = this,
                packageName = packageName
            )
        ) {

            android.util.Log.d(
                "TASKLOCK_SERVICE",
                "CONFIRMATION PENDING: $packageName"
            )

            val intent =
                Intent(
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
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )

            startActivity(intent)

            return
        }
        // =====================================================
// 5. AI VERIFICATION
// =====================================================

        val verificationType =
            LockStorage.getVerificationType(
                context = this,
                packageName = packageName
            )

        if (verificationType == "AI") {

            android.util.Log.d(
                "TASKLOCK_SERVICE",
                "AI VERIFICATION STARTING: $packageName"
            )

            val intent =
                Intent(
                    this,
                    AIVerificationActivity::class.java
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
                "taskName",
                LockStorage.getTaskName(
                    context = this,
                    packageName = packageName
                )
            )

            intent.putExtra(
                "taskType",
                LockStorage.getTaskType(
                    context = this,
                    packageName = packageName
                )
            )

            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )

            startActivity(intent)

            return
        }

        // =====================================================
        // 5. IS A TASK ALREADY RUNNING?
        // =====================================================

        if (
            LockStorage.isTaskRunning(
                context = this,
                packageName = packageName
            )
        ) {

            android.util.Log.d(
                "TASKLOCK_SERVICE",
                "TASK ALREADY RUNNING: $packageName"
            )

            val intent =
                Intent(
                    this,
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
                LockStorage.getTaskDuration(
                    context = this,
                    packageName = packageName
                )
            )

            intent.putExtra(
                "durationUnit",
                LockStorage.getTaskDurationUnit(
                    context = this,
                    packageName = packageName
                )
            )

            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
            )

            startActivity(intent)

            return
        }

        // =====================================================
        // 6. APP IS LOCKED → SHOW LOCK SCREEN
        // =====================================================

        android.util.Log.d(
            "TASKLOCK_SERVICE",
            "LOCKING APP: $packageName"
        )

        showLockScreen(
            packageName
        )
    }

    // =====================================================
    // SHOW LOCK SCREEN
    // =====================================================

    private fun showLockScreen(
        packageName: String
    ) {

        val appName = getAppName(packageName)

        val intent =
            Intent(
                this,
                LockScreenActivity::class.java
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
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        )

        startActivity(intent)
    }

    // =====================================================
    // GET PROPER APPLICATION NAME
    // =====================================================

    private fun getAppName(
        packageName: String
    ): String {

        return try {

            val appInfo =
                packageManager.getApplicationInfo(
                    packageName,
                    0
                )

            packageManager
                .getApplicationLabel(appInfo)
                .toString()

        } catch (e: Exception) {

            // If app cannot be found,
            // fall back to package name
            packageName
        }
    }

    override fun onInterrupt() {
        // Nothing for now
    }
}