
package com.example.compusgo.RoomDB

class StudentRepository(
    private val studentDao: StudentDao
) {

    suspend fun insertStudent(student: StudentDB) {
        studentDao.insertStudent(student)
    }

    suspend fun saveStudent(student: StudentDB) {

        val existingStudent =
            studentDao.getStudentByUSN(student.USN)

        if (existingStudent == null) {
            studentDao.insertStudent(student)
        } else {
            studentDao.updateStudent(
                student.copy(id = existingStudent.id)
            )
        }
    }

    suspend fun getStudentByUSN(usn: String): StudentDB? {
        return studentDao.getStudentByUSN(usn)
    }

    suspend fun checkUser(): StudentDB? {
        return studentDao.getFirstStudent()
    }
}
