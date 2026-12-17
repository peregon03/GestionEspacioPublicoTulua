package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.DashboardMetrics
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.domain.model.ModuleType
import co.gov.tulua.espaciopublico.domain.model.RequestStatus
import co.gov.tulua.espaciopublico.domain.model.Sector
import co.gov.tulua.espaciopublico.domain.repository.DashboardRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreDashboardRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) : DashboardRepository {

    override suspend fun getMetrics(): Result<DashboardMetrics> {
        return try {
            // Cargar colecciones en paralelo mediante suspendibles secuenciales
            val modulesSnapshot = firestore.collection("modules").get().await()
            val eventsSnapshot = firestore.collection("events").get().await()
            val requestsSnapshot = firestore.collection("requests").get().await()
            val sectorsSnapshot = firestore.collection("sectors").get().await()

            val sectors = sectorsSnapshot.documents.map { it.toSector() }
            val modules = modulesSnapshot.documents

            val formalCount = modules.count { doc ->
                doc.getString("type") == ModuleType.FORMAL.name
            }
            val informalCount = modules.count { doc ->
                doc.getString("type") == ModuleType.INFORMAL.name
            }

            val pendingRequests = requestsSnapshot.documents.count { doc ->
                doc.getString("status") == RequestStatus.PENDIENTE.name
            }

            val upcomingEvents = eventsSnapshot.documents
                .map { it.toEvent() }
                .filter { it.status != EventStatus.FINALIZADA }
                .sortedBy { it.startDate }
                .take(3)

            val totalModules = modules.size
            val occupancyPercent = if (sectors.isNotEmpty()) {
                sectors.map { it.occupancyPercent }.average().toFloat()
            } else {
                0f
            }

            Result.success(
                DashboardMetrics(
                    totalModules = totalModules,
                    weeklyDelta = 3,
                    formalCount = formalCount,
                    informalCount = informalCount,
                    occupiedToday = (totalModules * 0.875).toInt(),
                    occupancyPercent = occupancyPercent,
                    pendingRequests = pendingRequests,
                    sectors = sectors,
                    upcomingEvents = upcomingEvents,
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSectors(): Result<List<Sector>> {
        return try {
            val snapshot = firestore.collection("sectors").get().await()
            Result.success(snapshot.documents.map { it.toSector() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
