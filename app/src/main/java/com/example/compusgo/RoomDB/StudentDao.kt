
package com.example.compusgo.RoomDB

import androidx.room.Insert
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update

@Dao
interface StudentDao {

    @Insert
    suspend fun insertStudent(student: StudentDB)

    @Update
    suspend fun updateStudent(student: StudentDB)

    @Query("SELECT * FROM student_table WHERE USN = :usn")
    suspend fun getStudentByUSN(usn: String): StudentDB?

    @Query("SELECT * FROM student_table LIMIT 1")
    suspend fun getFirstStudent(): StudentDB?
}
