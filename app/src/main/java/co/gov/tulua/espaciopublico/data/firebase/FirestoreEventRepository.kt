package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.Event
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.domain.model.GeoLocation
import co.gov.tulua.espaciopublico.domain.model.SpotAssignment
import co.gov.tulua.espaciopublico.domain.repository.EventRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreEventRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) : EventRepository {

    override suspend fun getEvents(month: String?, status: EventStatus?): Result<List<Event>> {
        return try {
            val snapshot = firestore.collection("events").get().await()
            val events = snapshot.documents
                .map { it.toEvent() }
                .filter { e ->
                    (month == null || e.startDate.startsWith(month) || e.endDate.startsWith(month)) &&
                        (status == null || e.status == status)
                }
            Result.success(events)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getEventById(id: Long): Result<Event> {
        return try {
            val doc = firestore.collection("events").document(id.toString()).get().await()
            if (!doc.exists()) {
                return Result.failure(NoSuchElementException("Evento $id no encontrado"))
            }
            Result.success(doc.toEvent())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createEvent(event: Event): Result<Event> {
        return try {
            val data = eventToMap(event)
            firestore.collection("events").document(event.id.toString()).set(data).await()
            Result.success(event)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateEvent(event: Event): Result<Event> {
        return try {
            val data = eventToMap(event)
            firestore.collection("events").document(event.id.toString()).set(data).await()
            Result.success(event)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSpots(eventId: Long): Result<List<SpotAssignment>> {
        return try {
            val snapshot = firestore
                .collection("events")
                .document(eventId.toString())
                .collection("spots")
                .get()
                .await()
            val spots = snapshot.documents.map { it.toSpotAssignment() }
            Result.success(spots)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun assignSpot(eventId: Long, assignment: SpotAssignment): Result<SpotAssignment> {
        return try {
            val data = spotToMap(assignment)
            firestore
                .collection("events")
                .document(eventId.toString())
                .collection("spots")
                .document(assignment.id.toString())
                .set(data)
                .await()

            // Incrementar contador de puestos asignados en el evento
            firestore.collection("events").document(eventId.toString())
                .update("assignedSpots", FieldValue.increment(1))
                .await()

            Result.success(assignment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeAssignment(eventId: Long, assignmentId: Long): Result<Unit> {
        return try {
            firestore
                .collection("events")
                .document(eventId.toString())
                .collection("spots")
                .document(assignmentId.toString())
                .delete()
                .await()

            // Decrementar contador de puestos asignados en el evento
            firestore.collection("events").document(eventId.toString())
                .update("assignedSpots", FieldValue.increment(-1))
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun validateOverlap(zoneId: Long, startDate: String, endDate: String): Result<Boolean> {
        return try {
            val snapshot = firestore.collection("events").get().await()
            val hasOverlap = snapshot.documents
                .map { it.toEvent() }
                .any { e ->
                    e.zoneId == zoneId &&
                        e.status != EventStatus.FINALIZADA &&
                        e.startDate <= endDate && e.endDate >= startDate
                }
            Result.success(!hasOverlap)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Helpers privados ─────────────────────────────────────────────────────

    private fun eventToMap(event: Event): Map<String, Any?> = mapOf(
        "id" to event.id,
        "code" to event.code,
        "name" to event.name,
        "status" to event.status.name,
        "startDate" to event.startDate,
        "endDate" to event.endDate,
        "location" to geoLocationToMap(event.location),
        "organizer" to event.organizer,
        "comuna" to event.comuna,
        "totalSpots" to event.totalSpots,
        "assignedSpots" to event.assignedSpots,
        "zoneId" to event.zoneId,
    )

    private fun geoLocationToMap(loc: GeoLocation): Map<String, Any?> = mapOf(
        "address" to loc.address,
        "latitude" to loc.latitude,
        "longitude" to loc.longitude,
        "sectorId" to loc.sectorId,
        "zone" to loc.zone,
    )

    private fun spotToMap(spot: SpotAssignment): Map<String, Any?> = mapOf(
        "id" to spot.id,
        "eventId" to spot.eventId,
        "spotLabel" to spot.spotLabel,
        "vendorId" to spot.vendorId,
        "vendorName" to spot.vendorName,
        "moduleId" to spot.moduleId,
    )
}
