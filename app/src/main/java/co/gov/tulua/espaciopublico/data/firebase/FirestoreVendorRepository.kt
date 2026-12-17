package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.Vendor
import co.gov.tulua.espaciopublico.domain.repository.VendorRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreVendorRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) : VendorRepository {

    override suspend fun getVendorById(id: Long): Result<Vendor> {
        return try {
            val doc = firestore.collection("vendors").document(id.toString()).get().await()
            if (!doc.exists()) {
                return Result.failure(NoSuchElementException("Comerciante $id no encontrado"))
            }
            Result.success(doc.toVendor())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun searchVendors(query: String): Result<List<Vendor>> {
        return try {
            val snapshot = firestore.collection("vendors").get().await()
            val q = query.lowercase()
            val vendors = snapshot.documents
                .map { it.toVendor() }
                .filter { vendor ->
                    vendor.fullName.lowercase().contains(q) ||
                        vendor.idNumber.contains(q) ||
                        vendor.phone?.contains(q) == true
                }
            Result.success(vendors)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
