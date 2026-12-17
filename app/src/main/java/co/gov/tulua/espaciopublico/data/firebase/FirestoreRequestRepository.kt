package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.Request
import co.gov.tulua.espaciopublico.domain.model.RequestStatus
import co.gov.tulua.espaciopublico.domain.repository.RequestRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreRequestRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) : RequestRepository {

    override suspend fun getRequests(
        status: RequestStatus?,
        search: String?,
        page: Int,
        size: Int,
    ): Result<List<Request>> {
        return try {
            val snapshot = firestore.collection("requests").get().await()
            val filtered = snapshot.documents
                .map { it.toRequest() }
                .filter { r ->
                    (status == null || r.status == status) &&
                        (search == null ||
                            r.code.contains(search, ignoreCase = true) ||
                            r.applicant.contains(search, ignoreCase = true) ||
                            r.applicantId.contains(search))
                }
            val start = (page - 1) * size
            Result.success(filtered.drop(start).take(size))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRequestById(id: Long): Result<Request> {
        return try {
            val doc = firestore.collection("requests").document(id.toString()).get().await()
            if (!doc.exists()) {
                return Result.failure(NoSuchElementException("Solicitud $id no encontrada"))
            }
            Result.success(doc.toRequest())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun approveRequest(requestId: Long): Result<Request> {
        return try {
            val ref = firestore.collection("requests").document(requestId.toString())
            ref.update("status", RequestStatus.APROBADA.name).await()
            val doc = ref.get().await()
            if (!doc.exists()) {
                return Result.failure(NoSuchElementException("Solicitud $requestId no encontrada"))
            }
            Result.success(doc.toRequest())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun rejectRequest(requestId: Long, reason: String): Result<Request> {
        return try {
            val ref = firestore.collection("requests").document(requestId.toString())
            ref.update(
                mapOf(
                    "status" to RequestStatus.RECHAZADA.name,
                    "rejectionReason" to reason,
                )
            ).await()
            val doc = ref.get().await()
            if (!doc.exists()) {
                return Result.failure(NoSuchElementException("Solicitud $requestId no encontrada"))
            }
            Result.success(doc.toRequest())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Conteo de solicitudes por estado (útil para métricas del dashboard)
    suspend fun getRequestCounts(): Result<Map<RequestStatus, Int>> {
        return try {
            val snapshot = firestore.collection("requests").get().await()
            val counts = snapshot.documents
                .map { it.toRequest() }
                .groupBy { it.status }
                .mapValues { (_, list) -> list.size }
            Result.success(counts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
