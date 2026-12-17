package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.Sector
import co.gov.tulua.espaciopublico.domain.repository.SectorRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreSectorRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) : SectorRepository {

    override suspend fun getSectors(): Result<List<Sector>> {
        return try {
            val snapshot = firestore.collection("sectors").get().await()
            val sectors = snapshot.documents.map { it.toSector() }
            Result.success(sectors)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSectorById(id: Long): Result<Sector> {
        return try {
            val doc = firestore.collection("sectors").document(id.toString()).get().await()
            if (!doc.exists()) {
                return Result.failure(NoSuchElementException("Sector $id no encontrado"))
            }
            Result.success(doc.toSector())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
