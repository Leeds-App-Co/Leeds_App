package uk.co.leeds

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import kotlinx.serialization.Serializable

@Serializable
data class Building(val code: String, val name: String, val latitude: Double, val longitude: Double)

object BuildingTable : IntIdTable() {
  val code = varchar("code", MAX_VARCHAR_LENGTH).uniqueIndex()
  val name = varchar("name", MAX_VARCHAR_LENGTH)
  val latitude = double("latitude")
  val longitude = double("longitude")
}
