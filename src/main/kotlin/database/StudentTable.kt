package uk.co.leeds

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

const val MAX_VARCHAR_LENGTH = 256

object StudentTable : IntIdTable() {
  val studentId = integer("studentId").uniqueIndex()
  val studentName = varchar("name", MAX_VARCHAR_LENGTH)
  val studentEmail = varchar("studentEmail", MAX_VARCHAR_LENGTH).uniqueIndex()
}
