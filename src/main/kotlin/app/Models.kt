package uk.co.leeds

import java.time.Instant
import java.time.LocalDateTime


data class Student(
    val id: Long,
    val studentNumber: String,
    val name: String,
    val email: String,
    val course: String,
)

data class TimetableEntry(
    val id: Long,
    val studentId: Long,
    val moduleName: String,
    val startsAt: LocalDateTime,
    val endsAt: LocalDateTime,
    val location: String,
    val cancelled: Boolean = false,
)

data class Notification(
    val id: Long,
    val studentId: Long,
    val message: String,
    val createdAt: Instant,
    val read: Boolean = false,
)

data class StudentInfo(
    val id: Long,
    val title: String,
    val description: String,
    val link: String,
)
