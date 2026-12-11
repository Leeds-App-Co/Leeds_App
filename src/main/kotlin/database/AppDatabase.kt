package uk.co.leeds

import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.r2dbc.*
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.insertAndGetId
import org.jetbrains.exposed.v1.r2dbc.selectAll
import kotlinx.coroutines.flow.singleOrNull
import com.password4j.Password
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList

object AppDatabase {
  const val URL = "r2dbc:h2:file:///./h2"

  val db by lazy {
    R2dbcDatabase.connect(URL)
  }

  suspend fun createSchema() {
    suspendTransaction(db) {
      SchemaUtils.create(StudentTable, CredentialTable, BuildingTable)
    }
  }

  suspend fun testData() {
    val testPassword = Password.hash("test123").addRandomSalt(8).withScrypt()
    suspendTransaction(db) {
      if (StudentTable.selectAll().count() == 0L) {
        val id = StudentTable.insertAndGetId {
          it[studentId] = 123456789
          it[studentName] = "Admin Student"
          it[studentEmail] = "admin0000@leeds.ac.uk"
        }
        CredentialTable.insert {
          it[CredentialTable.studentId] = id
          it[password] = testPassword.result
        }
      }
    }

    suspendTransaction(db) {
      if (BuildingTable.selectAll().count() == 0L) {
        BuildingTable.insert {
          it[code] = "parkinson"
          it[name] = "Parkinson Building"
          it[latitude] = 53.8078043
          it[longitude] = -1.5527068
        }

        BuildingTable.insert {
          it[code] = "ebl"
          it[name] = "Edward Boyle Library"
          it[latitude] = 53.8061027
          it[longitude] = -1.554745
        }

        BuildingTable.insert {
          it[code] = "brotherton"
          it[name] = "Brotherton Library"
          it[latitude] = 53.8079672
          it[longitude] = -1.5537968
        }

        BuildingTable.insert {
          it[code] = "luu"
          it[name] = "Leeds University Union"
          it[latitude] = 53.8065325
          it[longitude] = -1.5561705
        }

        BuildingTable.insert {
          it[code] = "roger-stevens"
          it[name] = "Roger Stevens Building"
          it[latitude] = 53.8048923
          it[longitude] = -1.5546653
        }

        BuildingTable.insert {
          it[code] = "bragg"
          it[name] = "Sir William Henry Bragg Building"
          it[latitude] = 53.8090923
          it[longitude] = -1.554152
        }

        BuildingTable.insert {
          it[code] = "sadler"
          it[name] = "Michael Sadler Building"
          it[latitude] = 53.8070585
          it[longitude] = -1.553457
        }

        BuildingTable.insert {
          it[code] = "worsley"
          it[name] = "Worsley Building"
          it[latitude] = 53.8032724
          it[longitude] = -1.5556558
        }

        BuildingTable.insert {
          it[code] = "baines"
          it[name] = "Baines Wing"
          it[latitude] = 53.807577
          it[longitude] = -1.5539228
        }

        BuildingTable.insert {
          it[code] = "keyworth"
          it[name] = "Maurice Keyworth Building"
          it[latitude] = 53.8080549
          it[longitude] = -1.5615229
        }

        BuildingTable.insert {
          it[code] = "esther-simpson"
          it[name] = "Esther Simpson Building"
          it[latitude] = 53.8064678
          it[longitude] = -1.5594922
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

  suspend fun getNameByEmail(email: String): String? =
    suspendTransaction(db) {
      StudentTable
      .selectAll()
      .where { StudentTable.studentEmail eq email }
      .singleOrNull()
      ?.get(StudentTable.studentName)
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

  suspend fun getBuildings(): List<Building> =
    suspendTransaction(db) {
      BuildingTable.selectAll().map { row ->
        Building(
          code = row[BuildingTable.code],
          name = row[BuildingTable.name],
          latitude = row[BuildingTable.latitude],
          longitude = row[BuildingTable.longitude]
        )
      }
      .toList()
    }
}
