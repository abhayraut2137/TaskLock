package com.example.tasklock
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

import android.content.Context

object LockStorage {

    private const val PREF_NAME = "tasklock_prefs"
    private const val LOCKED_APPS = "locked_apps"
    private const val TASK_RUNNING = "task_running_"

    // =====================================================
    // LOCK
    // =====================================================

    fun setLocked(
        context: Context,
        packageName: String,
        locked: Boolean
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val lockedApps = prefs
            .getStringSet(
                LOCKED_APPS,
                emptySet()
            )
            ?.toMutableSet()
            ?: mutableSetOf()

        if (locked) {
            lockedApps.add(packageName)
        } else {
            lockedApps.remove(packageName)
        }

        prefs.edit()
            .putStringSet(
                LOCKED_APPS,
                lockedApps
            )
            .apply()
    }

    fun isLocked(
        context: Context,
        packageName: String
    ): Boolean {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val lockedApps = prefs
            .getStringSet(
                LOCKED_APPS,
                emptySet()
            )
            ?: emptySet()

        return packageName in lockedApps
    }

    // =====================================================
    // UNLOCK EXPIRY
    // =====================================================

    fun setUnlockExpiry(
        context: Context,
        packageName: String,
        durationMillis: Long
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val expiryTime =
            System.currentTimeMillis() + durationMillis

        prefs.edit()
            .putLong(
                "expiry_$packageName",
                expiryTime
            )
            .apply()
    }

    fun getUnlockExpiry(
        context: Context,
        packageName: String
    ): Long {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getLong(
            "expiry_$packageName",
            0L
        )
    }

    fun isUnlockExpired(
        context: Context,
        packageName: String
    ): Boolean {

        val expiryTime =
            getUnlockExpiry(
                context,
                packageName
            )

        return expiryTime != 0L &&
                System.currentTimeMillis() >= expiryTime
    }

    fun clearUnlockExpiry(
        context: Context,
        packageName: String
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .remove("expiry_$packageName")
            .apply()
    }

    // =====================================================
    // TASK DEADLINE
    // =====================================================

    fun setTaskDeadline(
        context: Context,
        packageName: String,
        deadline: Long
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putLong(
                "task_deadline_$packageName",
                deadline
            )
            .apply()
    }

    fun getTaskDeadline(
        context: Context,
        packageName: String
    ): Long {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getLong(
            "task_deadline_$packageName",
            0L
        )
    }

    fun isTaskExpired(
        context: Context,
        packageName: String
    ): Boolean {

        val deadline =
            getTaskDeadline(
                context,
                packageName
            )

        return deadline != 0L &&
                System.currentTimeMillis() >= deadline
    }

    fun clearTaskDeadline(
        context: Context,
        packageName: String
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .remove("task_deadline_$packageName")
            .apply()
    }

    // =====================================================
    // TASK DURATION
    // =====================================================

    fun setTaskDuration(
        context: Context,
        packageName: String,
        duration: Int,
        durationUnit: String
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putInt(
                "task_duration_$packageName",
                duration
            )
            .putString(
                "task_duration_unit_$packageName",
                durationUnit
            )
            .apply()
    }

    fun getTaskDuration(
        context: Context,
        packageName: String
    ): Int {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getInt(
            "task_duration_$packageName",
            0
        )
    }

    fun getTaskDurationUnit(
        context: Context,
        packageName: String
    ): String {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getString(
            "task_duration_unit_$packageName",
            ""
        ) ?: ""
    }

    // =====================================================
    // TASK RUNNING
    // =====================================================

    fun setTaskRunning(
        context: Context,
        packageName: String,
        running: Boolean
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putBoolean(
                "$TASK_RUNNING$packageName",
                running
            )
            .apply()
    }

    fun isTaskRunning(
        context: Context,
        packageName: String
    ): Boolean {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getBoolean(
            "$TASK_RUNNING$packageName",
            false
        )
    }

    // =====================================================
    // TASK TYPE
    // =====================================================

    fun setTaskType(
        context: Context,
        packageName: String,
        taskType: String
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString(
                "task_type_$packageName",
                taskType
            )
            .apply()
    }

    fun getTaskType(
        context: Context,
        packageName: String
    ): String {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getString(
            "task_type_$packageName",
            "TIMER"
        ) ?: "TIMER"
    }

    // =====================================================
    // COUNT TASK
    // =====================================================

    fun setTaskTargetCount(
        context: Context,
        packageName: String,
        targetCount: Int
    ) {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putInt(
                "target_count_$packageName",
                targetCount
            )
            .apply()
    }

    fun getTaskTargetCount(
        context: Context,
        packageName: String
    ): Int {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getInt(
            "target_count_$packageName",
            0
        )
    }
    fun setTaskName(
        context: Context,
        packageName: String,
        taskName: String
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString(
                "task_name_$packageName",
                taskName
            )
            .apply()
    }
    fun getTaskName(
        context: Context,
        packageName: String
    ): String {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getString(
            "task_name_$packageName",
            ""
        ) ?: ""
    }
    fun hasTask(
        context: Context,
        packageName: String
    ): Boolean {

        val taskName = getTaskName(
            context,
            packageName
        )

        val duration = getTaskDuration(
            context,
            packageName
        )

        return taskName.isNotEmpty() &&
                duration > 0
    }
    fun saveTaskList(
        context: Context,
        taskList: List<Task>
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val json = Gson().toJson(taskList)

        prefs.edit()
            .putString("task_list", json)
            .apply()
    }

    fun loadTaskList(
        context: Context
    ): List<Task> {

        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        val json = prefs.getString(
            "task_list",
            null
        )

        if (json.isNullOrEmpty()) {
            return emptyList()
        }

        return try {

            val type =
                object : TypeToken<List<Task>>() {}.type

            Gson().fromJson(
                json,
                type
            ) ?: emptyList()

        } catch (e: Exception) {

            emptyList()
        }
    }
    fun clearTaskAssignment(
        context: Context,
        packageName: String
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .remove("task_name_$packageName")
            .remove("task_duration_$packageName")
            .remove("task_duration_unit_$packageName")
            .remove("task_type_$packageName")
            .remove("target_count_$packageName")
            .remove("task_deadline_$packageName")
            .remove("$TASK_RUNNING$packageName")
            .remove("expiry_$packageName")
            .remove("current_count_$packageName")
            .remove("confirmation_pending_$packageName")
            .remove("verification_type_$packageName")
            .apply()

        // Also make sure the app is no longer locked
        setLocked(
            context = context,
            packageName = packageName,
            locked = false
        )
    }
    fun setTaskCurrentCount(
        context: Context,
        packageName: String,
        currentCount: Int
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putInt(
                "current_count_$packageName",
                currentCount
            )
            .apply()
    }

    fun getTaskCurrentCount(
        context: Context,
        packageName: String
    ): Int {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getInt(
            "current_count_$packageName",
            0
        )
    }

    fun clearTaskCurrentCount(
        context: Context,
        packageName: String
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .remove("current_count_$packageName")
            .apply()
    }
    fun setTaskCompleted(
        context: Context,
        packageName: String,
        completed: Boolean
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putBoolean(
                "task_completed_$packageName",
                completed
            )
            .apply()
    }


    fun isTaskCompleted(
        context: Context,
        packageName: String
    ): Boolean {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getBoolean(
            "task_completed_$packageName",
            false
        )
    }

    fun clearTaskCompleted(
        context: Context,
        packageName: String
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .remove("task_completed_$packageName")
            .apply()
    }
    fun getTaskStatus(
        context: Context,
        packageName: String
    ): String {

        if (!hasTask(context, packageName)) {
            return "No Task"
        }

        if (isTaskRunning(context, packageName)) {
            return "Task Running"
        }

        if (isTaskCompleted(context, packageName)) {
            return "Task Completed"
        }

        if (isLocked(context, packageName)) {
            return "Locked"
        }

        return "Unlocked"
    }
    fun getAssignedTask(
        context: Context,
        packageName: String
    ): Task? {

        val taskName = getTaskName(
            context,
            packageName
        )
        val verificationType = getVerificationType(
            context,
            packageName
        )

        if (taskName.isEmpty()) {
            return null
        }

        val duration = getTaskDuration(
            context,
            packageName
        )

        val durationUnit = getTaskDurationUnit(
            context,
            packageName
        )

        val taskType = getTaskType(
            context,
            packageName
        )

        val targetCount = getTaskTargetCount(
            context,
            packageName
        )

        return Task(
            name = taskName,
            duration = duration,
            durationUnit = durationUnit,
            targetCount = targetCount,
            type = taskType,
            verificationType = verificationType
        )
    }
    // =====================================================
// TASK CONFIRMATION
// =====================================================

    fun setConfirmationPending(
        context: Context,
        packageName: String,
        pending: Boolean
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putBoolean(
                "confirmation_pending_$packageName",
                pending
            )
            .apply()
    }

    fun isConfirmationPending(
        context: Context,
        packageName: String
    ): Boolean {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getBoolean(
            "confirmation_pending_$packageName",
            false
        )
    }

    fun clearConfirmationPending(
        context: Context,
        packageName: String
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .remove(
                "confirmation_pending_$packageName"
            )
            .apply()
    }
    // =====================================================
// VERIFICATION TYPE
// =====================================================

    fun setVerificationType(
        context: Context,
        packageName: String,
        verificationType: String
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString(
                "verification_type_$packageName",
                verificationType
            )
            .apply()
    }

    fun getVerificationType(
        context: Context,
        packageName: String
    ): String {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return prefs.getString(
            "verification_type_$packageName",
            "MANUAL"
        ) ?: "MANUAL"
    }
}