package uk.co.leeds

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.ReferenceOption

object CredentialTable : IntIdTable() {
  val studentId = reference("studentId", StudentTable, ReferenceOption.CASCADE).uniqueIndex()
  val password = varchar("password", MAX_VARCHAR_LENGTH)
}
