package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.Document
import co.gov.tulua.espaciopublico.domain.model.DocumentType
import co.gov.tulua.espaciopublico.domain.model.GeoLocation
import co.gov.tulua.espaciopublico.domain.model.Module
import co.gov.tulua.espaciopublico.domain.model.ModuleStatus
import co.gov.tulua.espaciopublico.domain.model.ModuleType
import co.gov.tulua.espaciopublico.domain.model.Permit
import co.gov.tulua.espaciopublico.domain.model.Sanction
import co.gov.tulua.espaciopublico.domain.model.SanctionType
import co.gov.tulua.espaciopublico.domain.repository.ModuleRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreModuleRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
) : ModuleRepository {

    override suspend fun getModules(
        search: String?,
        type: ModuleType?,
        status: ModuleStatus?,
        sectorId: Long?,
        page: Int,
        size: Int,
    ): Result<List<Module>> {
        return try {
            val modules = fetchAllModules()
            val filtered = applyFilters(modules, search, type, status, sectorId)
            val start = (page - 1) * size
            Result.success(filtered.drop(start).take(size))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getModuleById(id: Long): Result<Module> {
        return try {
            val doc = firestore.collection("modules").document(id.toString()).get().await()
            if (!doc.exists()) {
                return Result.failure(NoSuchElementException("Módulo $id no encontrado"))
            }
            val vendorId = doc.getLong("vendorId")
                ?: return Result.failure(Exception("Módulo $id no tiene vendorId"))
            val vendorDoc = firestore.collection("vendors").document(vendorId.toString()).get().await()
            if (!vendorDoc.exists()) {
                return Result.failure(NoSuchElementException("Comerciante $vendorId no encontrado"))
            }
            Result.success(doc.toModule(vendorDoc.toVendor()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createModule(module: Module): Result<Module> {
        return try {
            // Generar IDs únicos basados en timestamp para evitar colisiones
            val ts = System.currentTimeMillis()
            val vendorId = ts
            val moduleId = ts + 1

            // Guardar el vendor primero en Firestore
            val vendor = module.vendor.copy(id = vendorId)
            val vendorData = mapOf(
                "id" to vendor.id,
                "fullName" to vendor.fullName,
                "idNumber" to vendor.idNumber,
                "phone" to vendor.phone,
                "email" to vendor.email,
                "association" to vendor.association,
            )
            firestore.collection("vendors").document(vendorId.toString()).set(vendorData).await()

            // Guardar el módulo con los IDs reales
            val saved = module.copy(id = moduleId, vendor = vendor)
            val data = moduleToMap(saved)
            firestore.collection("modules").document(moduleId.toString()).set(data).await()

            Result.success(saved)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateModule(module: Module): Result<Module> {
        return try {
            val data = moduleToMap(module)
            firestore.collection("modules").document(module.id.toString()).set(data).await()
            Result.success(module)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadPhoto(moduleId: Long, photoPath: String): Result<String> {
        // Placeholder: la subida real requiere Firebase Storage
        return Result.success("https://firebasestorage.googleapis.com/placeholder/module_$moduleId.jpg")
    }

    override suspend fun getModulesForMap(
        bbox: String?,
        type: ModuleType?,
        status: ModuleStatus?,
        sectorId: Long?,
    ): Result<List<Module>> {
        return try {
            val modules = fetchAllModules()
            val filtered = applyFilters(modules, null, type, status, sectorId)
            Result.success(filtered)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun exportModules(format: String): Result<String> {
        // Placeholder: la exportación real requiere lógica adicional
        return Result.success("/export/modules.$format")
    }

    // ── Helpers privados ─────────────────────────────────────────────────────

    private suspend fun fetchAllModules(): List<Module> {
        val moduleDocs = firestore.collection("modules").get().await()
        val vendorIds = moduleDocs.documents.mapNotNull { it.getLong("vendorId") }.distinct()

        // Cargar todos los vendedores necesarios en un solo batch
        val vendorMap = vendorIds.associate { vendorId ->
            val vDoc = firestore.collection("vendors").document(vendorId.toString()).get().await()
            vendorId to if (vDoc.exists()) vDoc.toVendor() else null
        }

        return moduleDocs.documents.mapNotNull { doc ->
            val vendorId = doc.getLong("vendorId") ?: return@mapNotNull null
            val vendor = vendorMap[vendorId] ?: return@mapNotNull null
            doc.toModule(vendor)
        }
    }

    private fun applyFilters(
        modules: List<Module>,
        search: String?,
        type: ModuleType?,
        status: ModuleStatus?,
        sectorId: Long?,
    ): List<Module> = modules.filter { m ->
        (search == null || m.name.contains(search, ignoreCase = true) ||
            m.code.contains(search, ignoreCase = true) ||
            m.vendor.fullName.contains(search, ignoreCase = true) ||
            m.vendor.idNumber.contains(search)) &&
            (type == null || m.type == type) &&
            (status == null || m.status == status) &&
            (sectorId == null || m.location.sectorId == sectorId)
    }

    private fun moduleToMap(module: Module): Map<String, Any?> = mapOf(
        "id" to module.id,
        "code" to module.code,
        "name" to module.name,
        "type" to module.type.name,
        "category" to module.category,
        "status" to module.status.name,
        "vendorId" to module.vendor.id,
        "location" to geoLocationToMap(module.location),
        "areaM2" to module.areaM2,
        "widthM" to module.widthM,
        "lengthM" to module.lengthM,
        "photoUrl" to module.photoUrl,
        "validUntil" to module.validUntil,
        "lastVerifiedAt" to module.lastVerifiedAt,
        "observations" to module.observations,
        "permits" to module.permits.map { permitToMap(it) },
        "documents" to module.documents.map { documentToMap(it) },
        "sanctions" to module.sanctions.map { sanctionToMap(it) },
    )

    private fun geoLocationToMap(loc: GeoLocation): Map<String, Any?> = mapOf(
        "address" to loc.address,
        "latitude" to loc.latitude,
        "longitude" to loc.longitude,
        "sectorId" to loc.sectorId,
        "zone" to loc.zone,
    )

    private fun permitToMap(permit: Permit): Map<String, Any?> = mapOf(
        "id" to permit.id,
        "type" to permit.type,
        "number" to permit.number,
        "issuedAt" to permit.issuedAt,
        "expiresAt" to permit.expiresAt,
        "isActive" to permit.isActive,
    )

    private fun documentToMap(doc: Document): Map<String, Any?> = mapOf(
        "id" to doc.id,
        "type" to doc.type.name,
        "name" to doc.name,
        "url" to doc.url,
        "uploadedAt" to doc.uploadedAt,
    )

    private fun sanctionToMap(sanction: Sanction): Map<String, Any?> = mapOf(
        "id" to sanction.id,
        "type" to sanction.type.name,
        "description" to sanction.description,
        "issuedAt" to sanction.issuedAt,
        "resolvedAt" to sanction.resolvedAt,
        "isActive" to sanction.isActive,
    )
}
