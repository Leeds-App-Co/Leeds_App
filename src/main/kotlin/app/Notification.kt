package notifications

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.pebble.respondTemplate
import io.ktor.server.request.receiveParameters
import io.ktor.server.response.respondRedirect
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.javatime.datetime
import org.jetbrains.exposed.v1.jdbc.*
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable //Converts data into storable format e.g. JSON
data class UserSession(val username: String, val role: String //student or staff)


//-------------------------------------------------
// * Database Management *
//-------------------------------------------------
private const val MAX_LEN = 256

object TimetableDatabase {
    val db = Database.connect()
}

object SessionsDataTable : IntIdTable("teaching_session"){
    val moduleCode = varchar("module_code", MAX_LEN)
    val moduleTitle = varchar("module_title", MAX_LEN)
    val type = varchar("type", MAX_LEN)
    val startTime = datetime("start_time")
    val endTime = datetime("end_time")
    val location = varchar("location", MAX_LEN)
}

object StudentEnrolmentTable : IntIdTable("enrolment"){
    val username = varchar("username", MAX_LEN)
    val moduleCode = varchar("module_code", MAX_LEN)
}

object NotificationTable : IntIdTable("notification"){
    val username = varchar("username", MAX_LEN).index() //Sending notif to who?
    val teachingSession = reference("session_id", TeachingSessionTable, ReferenceOption.CASCADE) //Notif data
    val message = varchar("message", 512) //Notif content
    val createdAt = datetime("created_at")
    val isRead = bool("is_read").default(false) //Student read notif?
}

fun createNotifcationTables(){
    transaction(Timetable.Database.db){
        SchemaUtils.create(TeachingSessionTable, EnrolmentTable, NotificationTable)
    }
}

//-------------------------------------------------
// * Templates *
//-------------------------------------------------
data class TeachingSession(
    val id: Int,
    val moduleCode: String,
    val moduleTitle: String,
    val type: String,
    val start: LocalDateTime,
    val end: LocalDateTime,
    val location: String
){
    //Formatting date & time values (YYYY-MM-DDThh:mm)
    val startValue: String get() = start.toString(). take(16)
    val endValue: String get() = end.toString().take(16)
}

data class NotificationView(
    val id: Int,
    val message: String, //Message content e.g. "COMP2850 lecture changed; Mon 14 DEC at 10:00 -> Tue 15 Dec at 14:00"
    val createdAt: String, 
    val createdIso: String,
    val unread: Boolean
)

class NotificationService{
    //FORMATTING for database, whenFormat (new date info display), createdFormat (notification created when)
    private val db = TimetableDatabase.db
    private val whenFormat = DateTimeFormatter.ofPattern("EEE d MMM 'at' HH:mm", Locale.UK)
    //NOTE FOR SAM & ANTHONY: 'EEE' is for day of the week but in hort form e.g. "Mon", "Tue", etc.
    private val createdFormat = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.UK)

    //
    fun findSession(sessionId: Int): TeachingSession? = transaction(db) {
        TeachingSessionTable.selectAll()
            .where { TeachingSessionTable.id eq sessionId }
            .singleOrNull()
            ?.toTeachingSession()
    }

    fun rescheduleSession(
        sessionId: Int,
        newStart: LocalDateTime,
        newEnd: LocalDateTime,
        newLocation: String,
        /*nullable*/ reason: String?
    ): Int? = transaction(db){
        //finding session (lecture or seminar) data before change in db
        val old = TeachingSessionTable.selectAll()
            .where {
                TeachingSessionTable.id eq sessionId
            }
            .singleOrNull()
            ?.toTeachingSession()
            ?: return@transaction null
        
        //If there is no actual change, the change is invalid anyway, return 0
        if (old.start == newStart && old.end == newEnd && old.location == newRoom){
            return@transaction 0
        }

        TeachingSessionTable.update({TeachingSessionTab.id eq sessionId}){
            it[startTime] = newStart
            it[endTime] = newEnd
            it[room] = newRoom
        }

        val message = buildMessage(old, newStart, newRoom, reason)
        val now = LocalDateTime.now()

        val students = EnrolmentTable.select(EnrolmentTable.username)
            .where{
                EnrolmentTable.moduleCode eq old.moduleCode
            }
            .map{
                it[EnrolmentTable]
            }

        }
}
