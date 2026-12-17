package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.Document
import co.gov.tulua.espaciopublico.domain.model.DocumentType
import co.gov.tulua.espaciopublico.domain.model.Event
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.domain.model.GeoLocation
import co.gov.tulua.espaciopublico.domain.model.Module
import co.gov.tulua.espaciopublico.domain.model.ModuleStatus
import co.gov.tulua.espaciopublico.domain.model.ModuleType
import co.gov.tulua.espaciopublico.domain.model.Permit
import co.gov.tulua.espaciopublico.domain.model.Request
import co.gov.tulua.espaciopublico.domain.model.RequestStatus
import co.gov.tulua.espaciopublico.domain.model.RequestType
import co.gov.tulua.espaciopublico.domain.model.Sanction
import co.gov.tulua.espaciopublico.domain.model.SanctionType
import co.gov.tulua.espaciopublico.domain.model.SaturationLevel
import co.gov.tulua.espaciopublico.domain.model.Sector
import co.gov.tulua.espaciopublico.domain.model.SpotAssignment
import co.gov.tulua.espaciopublico.domain.model.Vendor
import com.google.firebase.firestore.DocumentSnapshot

// ── Vendor ───────────────────────────────────────────────────────────────────

fun DocumentSnapshot.toVendor(): Vendor = Vendor(
    id = getLong("id") ?: id.toLongOrNull() ?: 0L,
    fullName = getString("fullName") ?: "",
    idNumber = getString("idNumber") ?: "",
    phone = getString("phone"),
    email = getString("email"),
    association = getString("association"),
)

// ── Sector ───────────────────────────────────────────────────────────────────

fun DocumentSnapshot.toSector(): Sector = Sector(
    id = getLong("id") ?: id.toLongOrNull() ?: 0L,
    name = getString("name") ?: "",
    description = getString("description"),
    moduleCount = getLong("moduleCount")?.toInt() ?: 0,
    occupancyPercent = (get("occupancyPercent") as? Number)?.toFloat() ?: 0f,
    saturationLevel = safeEnumValueOf<SaturationLevel>(
        getString("saturationLevel"), SaturationLevel.BAJA
    ),
)

// ── Module ───────────────────────────────────────────────────────────────────

fun DocumentSnapshot.toModule(vendor: Vendor): Module = Module(
    id = getLong("id") ?: id.toLongOrNull() ?: 0L,
    code = getString("code") ?: "",
    name = getString("name") ?: "",
    type = safeEnumValueOf<ModuleType>(getString("type"), ModuleType.INFORMAL),
    category = getString("category") ?: "",
    status = safeEnumValueOf<ModuleStatus>(getString("status"), ModuleStatus.EN_REVISION),
    vendor = vendor,
    location = toGeoLocation("location"),
    areaM2 = (get("areaM2") as? Number)?.toDouble() ?: 0.0,
    widthM = (get("widthM") as? Number)?.toDouble(),
    lengthM = (get("lengthM") as? Number)?.toDouble(),
    photoUrl = getString("photoUrl"),
    validUntil = getString("validUntil"),
    lastVerifiedAt = getString("lastVerifiedAt"),
    observations = getString("observations"),
    permits = toPermitList("permits"),
    documents = toDocumentList("documents"),
    sanctions = toSanctionList("sanctions"),
)

// ── Event ────────────────────────────────────────────────────────────────────

fun DocumentSnapshot.toEvent(): Event = Event(
    id = getLong("id") ?: id.toLongOrNull() ?: 0L,
    code = getString("code") ?: "",
    name = getString("name") ?: "",
    status = safeEnumValueOf<EventStatus>(getString("status"), EventStatus.PROGRAMADA),
    startDate = getString("startDate") ?: "",
    endDate = getString("endDate") ?: "",
    location = toGeoLocation("location"),
    organizer = getString("organizer") ?: "",
    comuna = getString("comuna"),
    totalSpots = getLong("totalSpots")?.toInt() ?: 0,
    assignedSpots = getLong("assignedSpots")?.toInt() ?: 0,
    zoneId = getLong("zoneId"),
)

// ── Request ───────────────────────────────────────────────────────────────────

fun DocumentSnapshot.toRequest(): Request = Request(
    id = getLong("id") ?: id.toLongOrNull() ?: 0L,
    code = getString("code") ?: "",
    type = safeEnumValueOf<RequestType>(getString("type"), RequestType.PERMISO_OCUPACION),
    title = getString("title") ?: "",
    applicant = getString("applicant") ?: "",
    applicantId = getString("applicantId") ?: "",
    location = if (get("location") != null) toGeoLocation("location") else null,
    createdAt = getString("createdAt") ?: "",
    dueAt = getString("dueAt"),
    status = safeEnumValueOf<RequestStatus>(getString("status"), RequestStatus.PENDIENTE),
    rejectionReason = getString("rejectionReason"),
    attachments = (get("attachments") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
)

// ── SpotAssignment ────────────────────────────────────────────────────────────

fun DocumentSnapshot.toSpotAssignment(): SpotAssignment = SpotAssignment(
    id = getLong("id") ?: id.toLongOrNull() ?: 0L,
    eventId = getLong("eventId") ?: 0L,
    spotLabel = getString("spotLabel") ?: "",
    vendorId = getLong("vendorId"),
    vendorName = getString("vendorName"),
    moduleId = getLong("moduleId"),
)

// ── GeoLocation ───────────────────────────────────────────────────────────────

fun DocumentSnapshot.toGeoLocation(field: String = "location"): GeoLocation {
    @Suppress("UNCHECKED_CAST")
    val map = get(field) as? Map<String, Any?> ?: emptyMap()
    return GeoLocation(
        address = map["address"] as? String ?: "",
        latitude = (map["latitude"] as? Number)?.toDouble() ?: 0.0,
        longitude = (map["longitude"] as? Number)?.toDouble() ?: 0.0,
        sectorId = (map["sectorId"] as? Number)?.toLong(),
        zone = map["zone"] as? String,
    )
}

// ── Listas anidadas ──────────────────────────────────────────────────────────

@Suppress("UNCHECKED_CAST")
private fun DocumentSnapshot.toPermitList(field: String): List<Permit> {
    val raw = get(field) as? List<Map<String, Any?>> ?: return emptyList()
    return raw.mapNotNull { map ->
        try {
            Permit(
                id = (map["id"] as? Number)?.toLong() ?: 0L,
                type = map["type"] as? String ?: "",
                number = map["number"] as? String ?: "",
                issuedAt = map["issuedAt"] as? String ?: "",
                expiresAt = map["expiresAt"] as? String ?: "",
                isActive = map["isActive"] as? Boolean ?: false,
            )
        } catch (e: Exception) {
            null
        }
    }
}

@Suppress("UNCHECKED_CAST")
private fun DocumentSnapshot.toDocumentList(field: String): List<Document> {
    val raw = get(field) as? List<Map<String, Any?>> ?: return emptyList()
    return raw.mapNotNull { map ->
        try {
            Document(
                id = (map["id"] as? Number)?.toLong() ?: 0L,
                type = safeEnumValueOf<DocumentType>(map["type"] as? String, DocumentType.OTRO),
                name = map["name"] as? String ?: "",
                url = map["url"] as? String,
                uploadedAt = map["uploadedAt"] as? String ?: "",
            )
        } catch (e: Exception) {
            null
        }
    }
}

@Suppress("UNCHECKED_CAST")
private fun DocumentSnapshot.toSanctionList(field: String): List<Sanction> {
    val raw = get(field) as? List<Map<String, Any?>> ?: return emptyList()
    return raw.mapNotNull { map ->
        try {
            Sanction(
                id = (map["id"] as? Number)?.toLong() ?: 0L,
                type = safeEnumValueOf<SanctionType>(map["type"] as? String, SanctionType.AMONESTACION),
                description = map["description"] as? String ?: "",
                issuedAt = map["issuedAt"] as? String ?: "",
                resolvedAt = map["resolvedAt"] as? String,
                isActive = map["isActive"] as? Boolean ?: false,
            )
        } catch (e: Exception) {
            null
        }
    }
}

// ── Helper de conversión segura de enums ─────────────────────────────────────

private inline fun <reified T : Enum<T>> safeEnumValueOf(value: String?, default: T): T {
    if (value == null) return default
    return try {
        enumValueOf<T>(value)
    } catch (e: IllegalArgumentException) {
        default
    }
}
