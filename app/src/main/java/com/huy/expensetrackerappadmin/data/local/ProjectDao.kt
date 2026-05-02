package com.huy.expensetrackerappadmin.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.huy.expensetrackerappadmin.model.Project
import com.huy.expensetrackerappadmin.util.Constants

class ProjectDao(context: Context) {

    private val helper = DatabaseHelper(context.applicationContext)

    fun insertProject(project: Project): Long {
        val db = helper.writableDatabase
        // New local records start out unsynced so the Sync tab can detect them and upload
        // only records that have not yet been pushed to Firebase.
        val newProject = project.copy(
            isSynced = false,
            isDeleted = false,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        return db.insert(Constants.TABLE_PROJECTS, null, newProject.toContentValues())
    }

    fun updateProject(project: Project): Int {
        // Edited local records are marked unsynced so SyncRepository can upload changed records later.
        val updatedProject = project.copy(isSynced = false, updatedAt = System.currentTimeMillis())
        val db = helper.writableDatabase
        return db.update(
            Constants.TABLE_PROJECTS,
            updatedProject.toContentValues(),
            "${Constants.COLUMN_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0",
            arrayOf(updatedProject.id.toString())
        )
    }

    fun softDeleteProject(projectId: Long): Int {
        val db = helper.writableDatabase
        // Soft delete keeps the row available for later cloud deletion while preventing it from
        // appearing in normal app lists and counts.
        val values = ContentValues().apply {
            put(Constants.COLUMN_IS_DELETED, 1)
            put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis())
            put(Constants.COLUMN_IS_SYNCED, 0)
        }
        return db.update(
            Constants.TABLE_PROJECTS,
            values,
            "${Constants.COLUMN_ID} = ?",
            arrayOf(projectId.toString())
        )
    }

    fun permanentlyDeleteProject(projectId: Long): Int {
        val db = helper.writableDatabase
        return db.delete(
            Constants.TABLE_PROJECTS,
            "${Constants.COLUMN_ID} = ?",
            arrayOf(projectId.toString())
        )
    }

    fun getProjectById(projectId: Long): Project? {
        val db = helper.readableDatabase
        val cursor = db.query(
            Constants.TABLE_PROJECTS,
            null,
            "${Constants.COLUMN_ID} = ? AND ${Constants.COLUMN_IS_DELETED} = 0",
            arrayOf(projectId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            return if (it.moveToFirst()) it.toProject() else null
        }
    }

    fun getAllProjects(): List<Project> {
        val db = helper.readableDatabase
        val cursor = db.query(
            Constants.TABLE_PROJECTS,
            null,
            "${Constants.COLUMN_IS_DELETED} = 0",
            null,
            null,
            null,
            "${Constants.COLUMN_CREATED_AT} DESC"
        )
        cursor.use {
            val projects = mutableListOf<Project>()
            while (it.moveToNext()) {
                projects.add(it.toProject())
            }
            return projects
        }
    }

    fun getRecentProjects(limit: Int): List<Project> {
        val db = helper.readableDatabase
        val safeLimit = limit.coerceAtLeast(1)
        val cursor = db.query(
            Constants.TABLE_PROJECTS,
            null,
            "${Constants.COLUMN_IS_DELETED} = 0",
            null,
            null,
            null,
            "${Constants.COLUMN_CREATED_AT} DESC, ${Constants.COLUMN_ID} DESC",
            safeLimit.toString()
        )
        cursor.use {
            val projects = mutableListOf<Project>()
            while (it.moveToNext()) {
                projects.add(it.toProject())
            }
            return projects
        }
    }

    fun getUnsyncedProjects(): List<Project> {
        return queryProjects("${Constants.COLUMN_IS_SYNCED} = 0", emptyArray())
    }

    fun getDeletedUnsyncedProjects(): List<Project> {
        return queryProjects("${Constants.COLUMN_IS_SYNCED} = 0 AND ${Constants.COLUMN_IS_DELETED} = 1", emptyArray())
    }

    fun getActiveUnsyncedProjects(): List<Project> {
        return queryProjects("${Constants.COLUMN_IS_SYNCED} = 0 AND ${Constants.COLUMN_IS_DELETED} = 0", emptyArray())
    }

    fun getUnsyncedProjectCount(): Int {
        val cursor = helper.readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM ${Constants.TABLE_PROJECTS} WHERE ${Constants.COLUMN_IS_SYNCED} = 0",
            null
        )
        cursor.use {
            return if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun markProjectSynced(projectId: Long): Int {
        val values = ContentValues().apply {
            put(Constants.COLUMN_IS_SYNCED, 1)
            put(Constants.COLUMN_UPDATED_AT, System.currentTimeMillis())
        }
        return helper.writableDatabase.update(
            Constants.TABLE_PROJECTS,
            values,
            "${Constants.COLUMN_ID} = ?",
            arrayOf(projectId.toString())
        )
    }

    fun getLatestProjectCode(): String? {
        val db = helper.readableDatabase
        val cursor = db.query(
            Constants.TABLE_PROJECTS,
            arrayOf(Constants.COLUMN_PROJECT_CODE),
            "${Constants.COLUMN_IS_DELETED} = 0",
            null,
            null,
            null,
            "${Constants.COLUMN_ID} DESC",
            "1"
        )
        cursor.use {
            return if (it.moveToFirst()) it.getStringOrNull(Constants.COLUMN_PROJECT_CODE) else null
        }
    }

    fun isProjectCodeExists(projectCode: String, excludeId: Long = 0L): Boolean {
        val selection = buildString {
            append("${Constants.COLUMN_PROJECT_CODE} = ? AND ${Constants.COLUMN_IS_DELETED} = 0")
            if (excludeId > 0L) {
                append(" AND ${Constants.COLUMN_ID} != ?")
            }
        }
        val args = if (excludeId > 0L) arrayOf(projectCode, excludeId.toString()) else arrayOf(projectCode)
        val cursor = helper.readableDatabase.rawQuery(
            "SELECT 1 FROM ${Constants.TABLE_PROJECTS} WHERE $selection LIMIT 1",
            args
        )
        cursor.use { return it.moveToFirst() }
    }

    fun searchProjects(query: String): List<Project> {
        val likeQuery = "%${query.trim()}%"
        val selection = buildString {
            append("${Constants.COLUMN_IS_DELETED} = 0 AND (")
            append("${Constants.COLUMN_PROJECT_NAME} LIKE ? OR ")
            append("${Constants.COLUMN_DESCRIPTION} LIKE ? OR ")
            append("${Constants.COLUMN_OWNER} LIKE ?")
            append(")")
        }
        val args = arrayOf(likeQuery, likeQuery, likeQuery)
        return queryProjects(selection, args)
    }

    fun filterProjects(
        query: String?,
        status: String?,
        owner: String?,
        startDate: String?,
        endDate: String?
    ): List<Project> {
        val selectionParts = mutableListOf<String>()
        val selectionArgs = mutableListOf<String>()

        selectionParts.add("${Constants.COLUMN_IS_DELETED} = 0")

        query?.trim()?.takeIf { it.isNotEmpty() }?.let {
            val likeQuery = "%$it%"
            selectionParts.add("(${Constants.COLUMN_PROJECT_NAME} LIKE ? OR ${Constants.COLUMN_DESCRIPTION} LIKE ? OR ${Constants.COLUMN_OWNER} LIKE ?)")
            selectionArgs.add(likeQuery)
            selectionArgs.add(likeQuery)
            selectionArgs.add(likeQuery)
        }

        status?.trim()?.takeIf { it.isNotEmpty() && it != "All" }?.let {
            selectionParts.add("${Constants.COLUMN_STATUS} = ?")
            selectionArgs.add(it)
        }

        owner?.trim()?.takeIf { it.isNotEmpty() }?.let {
            selectionParts.add("${Constants.COLUMN_OWNER} LIKE ?")
            selectionArgs.add("%$it%")
        }

        // Start/end dates are stored as TEXT in yyyy-MM-dd format, but date-range filtering
        // is intentionally skipped here to avoid incorrect comparisons until UI rules are finalized.
        @Suppress("UNUSED_VARIABLE")
        val ignoredStartDate = startDate
        @Suppress("UNUSED_VARIABLE")
        val ignoredEndDate = endDate

        val selection = selectionParts.joinToString(" AND ")
        return queryProjects(selection, selectionArgs.toTypedArray())
    }

    fun resetProjects() {
        val db = helper.writableDatabase
        db.delete(Constants.TABLE_PROJECTS, null, null)
    }

    private fun queryProjects(selection: String, selectionArgs: Array<String>): List<Project> {
        val db = helper.readableDatabase
        val cursor = db.query(
            Constants.TABLE_PROJECTS,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "${Constants.COLUMN_CREATED_AT} DESC"
        )
        cursor.use {
            val projects = mutableListOf<Project>()
            while (it.moveToNext()) {
                projects.add(it.toProject())
            }
            return projects
        }
    }

    private fun Cursor.toProject(): Project {
        return Project(
            id = getLong(getColumnIndexOrThrow(Constants.COLUMN_ID)),
            projectCode = getString(getColumnIndexOrThrow(Constants.COLUMN_PROJECT_CODE)),
            projectName = getString(getColumnIndexOrThrow(Constants.COLUMN_PROJECT_NAME)),
            description = getString(getColumnIndexOrThrow(Constants.COLUMN_DESCRIPTION)),
            startDate = getString(getColumnIndexOrThrow(Constants.COLUMN_START_DATE)),
            endDate = getString(getColumnIndexOrThrow(Constants.COLUMN_END_DATE)),
            owner = getString(getColumnIndexOrThrow(Constants.COLUMN_OWNER)),
            status = getString(getColumnIndexOrThrow(Constants.COLUMN_STATUS)),
            budget = getDouble(getColumnIndexOrThrow(Constants.COLUMN_BUDGET)),
            specialRequirements = getStringOrNull(Constants.COLUMN_SPECIAL_REQUIREMENTS),
            clientInfo = getStringOrNull(Constants.COLUMN_CLIENT_INFO),
            createdAt = getLong(getColumnIndexOrThrow(Constants.COLUMN_CREATED_AT)),
            updatedAt = getLong(getColumnIndexOrThrow(Constants.COLUMN_UPDATED_AT)),
            isSynced = getInt(getColumnIndexOrThrow(Constants.COLUMN_IS_SYNCED)) == 1,
            isDeleted = getInt(getColumnIndexOrThrow(Constants.COLUMN_IS_DELETED)) == 1
        )
    }

    private fun Project.toContentValues(): ContentValues {
        return ContentValues().apply {
            put(Constants.COLUMN_PROJECT_CODE, projectCode)
            put(Constants.COLUMN_PROJECT_NAME, projectName)
            put(Constants.COLUMN_DESCRIPTION, description)
            put(Constants.COLUMN_START_DATE, startDate)
            put(Constants.COLUMN_END_DATE, endDate)
            put(Constants.COLUMN_OWNER, owner)
            put(Constants.COLUMN_STATUS, status)
            put(Constants.COLUMN_BUDGET, budget)
            put(Constants.COLUMN_SPECIAL_REQUIREMENTS, specialRequirements)
            put(Constants.COLUMN_CLIENT_INFO, clientInfo)
            put(Constants.COLUMN_CREATED_AT, createdAt)
            put(Constants.COLUMN_UPDATED_AT, updatedAt)
            put(Constants.COLUMN_IS_SYNCED, if (isSynced) 1 else 0)
            put(Constants.COLUMN_IS_DELETED, if (isDeleted) 1 else 0)
        }
    }

    private fun Cursor.getStringOrNull(column: String): String? {
        val index = getColumnIndex(column)
        return if (index >= 0 && !isNull(index)) getString(index) else null
    }
}
