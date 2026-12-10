package uk.co.leeds

import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.r2dbc.*
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.insertAndGetId
import org.jetbrains.exposed.v1.r2dbc.selectAll
import kotlinx.coroutines.flow.singleOrNull
import com.password4j.Password

object AppDatabase {
  const val URL = "r2dbc:h2:file:///./h2"

  val db by lazy {
    R2dbcDatabase.connect(URL)
  }

  suspend fun createSchema() {
    suspendTransaction(db) {
      SchemaUtils.create(StudentTable, CredentialTable)
    }
  }

  suspend fun testData() {
    val testPassword = Password.hash("test123").addRandomSalt(8).withScrypt()
    suspendTransaction(db) {
      if (StudentTable.selectAll().count() == 0L) {
        val id = StudentTable.insertAndGetId {
          it[studentId] = 123456789
          it[studentName] = "Admin, Student"
          it[studentEmail] = "admin0000@leeds.ac.uk"
        }
        CredentialTable.insert {
          it[CredentialTable.studentId] = id
          it[password] = testPassword.result
        }
      }
    }
  }

  suspend fun getPasswordByEmail(email: String): String? =
    suspendTransaction(db) {
      (StudentTable innerJoin CredentialTable)
      .selectAll()
      .where{ StudentTable.studentEmail eq email }
      .singleOrNull()
      ?.get(CredentialTable.password)
  }

  suspend fun emailExists(email: String): Boolean = 
  suspendTransaction(db) {
    StudentTable
    .selectAll()
    .where { StudentTable.studentEmail eq email }
    .count() > 0
  }

  suspend fun studentIdExists(studentId: Int): Boolean =
  suspendTransaction(db) {
    StudentTable
    .selectAll()
    .where { StudentTable.studentId eq studentId }
    .count() > 0
  }

  suspend fun addUser(addStudentId: Int, addStudentName: String, addStudentEmail: String, addPassword: String) {
    val passwordHash = Password.hash(addPassword).addRandomSalt(8).withScrypt()
    suspendTransaction(db) {
      val id = StudentTable.insertAndGetId {
        it[studentId] = addStudentId
        it[studentName] = addStudentName
        it[studentEmail] = addStudentEmail
      }
      CredentialTable.insert {
        it[CredentialTable.studentId] = id
        it[password] = passwordHash.result
      }
    }
  }
}
