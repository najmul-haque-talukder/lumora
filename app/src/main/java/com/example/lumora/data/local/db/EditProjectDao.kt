package com.example.lumora.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EditProjectDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: EditProjectEntity)

    @Update
    suspend fun updateProject(project: EditProjectEntity)

    @Delete
    suspend fun deleteProject(project: EditProjectEntity)

    @Query("DELETE FROM edit_projects WHERE id = :id")
    suspend fun deleteProjectById(id: String)

    @Query("SELECT * FROM edit_projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<EditProjectEntity>>

    @Query("SELECT * FROM edit_projects WHERE id = :id")
    fun getProjectById(id: String): Flow<EditProjectEntity?>

    @Query("SELECT * FROM edit_projects WHERE id = :id")
    suspend fun getProjectByIdSync(id: String): EditProjectEntity?
}
