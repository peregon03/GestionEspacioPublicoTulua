package co.gov.tulua.espaciopublico.data.firebase

import co.gov.tulua.espaciopublico.domain.model.DocumentType
import co.gov.tulua.espaciopublico.domain.model.EventStatus
import co.gov.tulua.espaciopublico.domain.model.ModuleStatus
import co.gov.tulua.espaciopublico.domain.model.ModuleType
import co.gov.tulua.espaciopublico.domain.model.RequestStatus
import co.gov.tulua.espaciopublico.domain.model.RequestType
import co.gov.tulua.espaciopublico.domain.model.SanctionType
import co.gov.tulua.espaciopublico.domain.model.SaturationLevel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.tasks.await

object FirestoreSeeder {

    suspend fun seedIfEmpty(firestore: FirebaseFirestore) {
        val existing = firestore.collection("vendors").limit(1).get().await()
        if (!existing.isEmpty) return  // Ya hay datos, no sembrar de nuevo

        seedVendors(firestore)
        seedSectors(firestore)
        seedModules(firestore)
        seedEvents(firestore)
        seedRequests(firestore)
    }

    // ── Vendors ──────────────────────────────────────────────────────────────

    private suspend fun seedVendors(firestore: FirebaseFirestore) {
        val vendors = listOf(
            mapOf("id" to 1L, "fullName" to "María Elena Gómez", "idNumber" to "31.987.654", "phone" to "3156789012", "email" to "maria.gomez@email.com", "association" to "Asovencedores"),
            mapOf("id" to 2L, "fullName" to "Carlos Alberto Muñoz", "idNumber" to "14.325.678", "phone" to "3209876543", "email" to null, "association" to null),
            mapOf("id" to 3L, "fullName" to "Luz Dary Ospina", "idNumber" to "66.543.210", "phone" to "3178901234", "email" to null, "association" to "Asoventas Tuluá"),
            mapOf("id" to 4L, "fullName" to "Jorge Iván Castaño", "idNumber" to "16.789.012", "phone" to "3145678901", "email" to "jorge.castano@email.com", "association" to null),
            mapOf("id" to 5L, "fullName" to "Ana Milena Ríos", "idNumber" to "31.456.789", "phone" to "3167890123", "email" to null, "association" to "Asovencedores"),
            mapOf("id" to 6L, "fullName" to "Pedro Nel García", "idNumber" to "14.678.901", "phone" to "3198765432", "email" to null, "association" to null),
            mapOf("id" to 7L, "fullName" to "Sandra Patricia Mejía", "idNumber" to "66.890.123", "phone" to "3121234567", "email" to "sandra.mejia@email.com", "association" to "Asoventas Tuluá"),
            mapOf("id" to 8L, "fullName" to "Diego Fernando López", "idNumber" to "16.012.345", "phone" to "3132345678", "email" to null, "association" to null),
            mapOf("id" to 9L, "fullName" to "Gloria Esperanza Vargas", "idNumber" to "31.234.567", "phone" to "3143456789", "email" to null, "association" to "Asovencedores"),
            mapOf("id" to 10L, "fullName" to "Héctor Fabio Ramírez", "idNumber" to "14.456.789", "phone" to "3154567890", "email" to "hector.ramirez@email.com", "association" to null),
            mapOf("id" to 11L, "fullName" to "Claudia Marcela Torres", "idNumber" to "66.678.901", "phone" to "3165678901", "email" to null, "association" to "Asoventas Tuluá"),
            mapOf("id" to 12L, "fullName" to "Luis Eduardo Sánchez", "idNumber" to "16.890.123", "phone" to "3176789012", "email" to null, "association" to null),
            mapOf("id" to 13L, "fullName" to "Martha Lucía Henao", "idNumber" to "31.012.345", "phone" to "3187890123", "email" to null, "association" to null),
            mapOf("id" to 14L, "fullName" to "Fabio Andrés Quintero", "idNumber" to "14.234.567", "phone" to "3198901234", "email" to "fabio.quintero@email.com", "association" to "Asovencedores"),
            mapOf("id" to 15L, "fullName" to "Yolanda del Carmen Ortiz", "idNumber" to "66.456.789", "phone" to "3109012345", "email" to null, "association" to null),
            mapOf("id" to 16L, "fullName" to "Rubén Darío Agudelo", "idNumber" to "16.678.901", "phone" to "3120123456", "email" to null, "association" to "Asoventas Tuluá"),
            mapOf("id" to 17L, "fullName" to "Patricia Elena Salazar", "idNumber" to "31.890.123", "phone" to "3131234567", "email" to null, "association" to null),
            mapOf("id" to 18L, "fullName" to "Óscar Javier Montoya", "idNumber" to "14.012.345", "phone" to "3142345678", "email" to "oscar.montoya@email.com", "association" to null),
            mapOf("id" to 19L, "fullName" to "Adriana María Bedoya", "idNumber" to "66.234.567", "phone" to "3153456789", "email" to null, "association" to "Asovencedores"),
            mapOf("id" to 20L, "fullName" to "William de Jesús Cardona", "idNumber" to "16.456.789", "phone" to "3164567890", "email" to null, "association" to null),
        )
        writeBatch(firestore, "vendors", vendors) { it["id"].toString() }
    }

    // ── Sectors ───────────────────────────────────────────────────────────────

    private suspend fun seedSectors(firestore: FirebaseFirestore) {
        val sectors = listOf(
            mapOf("id" to 1L, "name" to "Carrera 25", "description" to "Corredor comercial principal del centro de Tuluá", "moduleCount" to 48L, "occupancyPercent" to 85f, "saturationLevel" to SaturationLevel.ALTA.name),
            mapOf("id" to 2L, "name" to "Galería y Plaza de Mercado", "description" to "Zona de comercio tradicional y abastecimiento", "moduleCount" to 62L, "occupancyPercent" to 92f, "saturationLevel" to SaturationLevel.CRITICA.name),
            mapOf("id" to 3L, "name" to "Parque Boyacá", "description" to "Parque central con comercio informal circundante", "moduleCount" to 25L, "occupancyPercent" to 60f, "saturationLevel" to SaturationLevel.MEDIA.name),
            mapOf("id" to 4L, "name" to "Parque Céspedes", "description" to "Zona de esparcimiento con ventas ambulantes los fines de semana", "moduleCount" to 18L, "occupancyPercent" to 40f, "saturationLevel" to SaturationLevel.BAJA.name),
            mapOf("id" to 5L, "name" to "Plaza de Mercado Central", "description" to "Centro de acopio y distribución de alimentos", "moduleCount" to 55L, "occupancyPercent" to 78f, "saturationLevel" to SaturationLevel.ALTA.name),
        )
        writeBatch(firestore, "sectors", sectors) { it["id"].toString() }
    }

    // ── Modules ───────────────────────────────────────────────────────────────

    private suspend fun seedModules(firestore: FirebaseFirestore) {
        val modules = buildModuleData()
        // Escribir en lotes de 500 (límite de Firestore)
        modules.chunked(500).forEach { chunk ->
            writeBatch(firestore, "modules", chunk) { it["id"].toString() }
        }
    }

    private fun buildModuleData(): List<Map<String, Any?>> {
        // Mapa vendorId -> nombre para referencias rápidas
        val vendorNames = mapOf(
            1L to "María Elena Gómez", 2L to "Carlos Alberto Muñoz",
            3L to "Luz Dary Ospina", 4L to "Jorge Iván Castaño",
            5L to "Ana Milena Ríos", 6L to "Pedro Nel García",
            7L to "Sandra Patricia Mejía", 8L to "Diego Fernando López",
            9L to "Gloria Esperanza Vargas", 10L to "Héctor Fabio Ramírez",
            11L to "Claudia Marcela Torres", 12L to "Luis Eduardo Sánchez",
            13L to "Martha Lucía Henao", 14L to "Fabio Andrés Quintero",
            15L to "Yolanda del Carmen Ortiz", 16L to "Rubén Darío Agudelo",
            17L to "Patricia Elena Salazar", 18L to "Óscar Javier Montoya",
            19L to "Adriana María Bedoya", 20L to "William de Jesús Cardona",
        )

        fun m(
            id: Long, code: String, name: String,
            type: ModuleType, category: String, status: ModuleStatus,
            vendorId: Long, addr: String, lat: Double, lng: Double, sector: Long,
            area: Double, validUntil: String?,
        ): Map<String, Any?> {
            val vendorName = vendorNames[vendorId] ?: ""
            val permits = if (status == ModuleStatus.APROBADO) listOf(
                mapOf(
                    "id" to id, "type" to "Ocupación", "number" to "PER-$code",
                    "issuedAt" to "2025-01-15", "expiresAt" to (validUntil ?: "2026-06-30"),
                    "isActive" to true,
                )
            ) else emptyList<Map<String, Any?>>()

            val documents = listOf(
                mapOf(
                    "id" to id, "type" to DocumentType.CEDULA.name,
                    "name" to "Cédula de $vendorName", "url" to null,
                    "uploadedAt" to "2025-01-10",
                )
            )

            val sanctions = if (status == ModuleStatus.SUSPENDIDO) listOf(
                mapOf(
                    "id" to id, "type" to SanctionType.SUSPENSION_TEMPORAL.name,
                    "description" to "Incumplimiento de normas sanitarias",
                    "issuedAt" to "2025-09-01", "resolvedAt" to null, "isActive" to true,
                )
            ) else emptyList<Map<String, Any?>>()

            return mapOf(
                "id" to id, "code" to code, "name" to name,
                "type" to type.name, "category" to category, "status" to status.name,
                "vendorId" to vendorId,
                "location" to mapOf(
                    "address" to addr, "latitude" to lat, "longitude" to lng,
                    "sectorId" to sector, "zone" to null,
                ),
                "areaM2" to area, "widthM" to null, "lengthM" to null,
                "photoUrl" to null, "validUntil" to validUntil,
                "lastVerifiedAt" to "2025-10-15", "observations" to null,
                "permits" to permits, "documents" to documents, "sanctions" to sanctions,
            )
        }

        return listOf(
            // Sector 1: Carrera 25
            m(1, "MOD-2025-0001", "Puesto de frutas La Esquina", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 1, "Cra 25 #25-10", 4.0855, -76.1958, 1, 4.0, "2026-06-30"),
            m(2, "MOD-2025-0002", "Caseta de jugos naturales", ModuleType.FORMAL, "Bebidas", ModuleStatus.APROBADO, 2, "Cra 25 #25-32", 4.0857, -76.1960, 1, 3.5, "2026-06-30"),
            m(3, "MOD-2025-0003", "Venta de ropa deportiva", ModuleType.INFORMAL, "Ropa", ModuleStatus.EN_REVISION, 3, "Cra 25 #26-05", 4.0860, -76.1962, 1, 5.0, null),
            m(4, "MOD-2025-0004", "Artesanías del Valle", ModuleType.FORMAL, "Artesanías", ModuleStatus.APROBADO, 4, "Cra 25 #26-18", 4.0862, -76.1963, 1, 6.0, "2026-12-31"),
            m(5, "MOD-2025-0005", "Accesorios y bisutería", ModuleType.INFORMAL, "Accesorios", ModuleStatus.RECHAZADO, 5, "Cra 25 #26-40", 4.0864, -76.1965, 1, 2.5, null),
            m(6, "MOD-2025-0006", "Punto de empanadas Doña María", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 6, "Cra 25 #27-02", 4.0867, -76.1967, 1, 3.0, "2026-08-15"),
            m(7, "MOD-2025-0007", "Venta de calzado", ModuleType.INFORMAL, "Calzado", ModuleStatus.EN_REVISION, 7, "Cra 25 #27-15", 4.0869, -76.1968, 1, 4.5, null),
            m(8, "MOD-2025-0008", "Dulcería y confitería", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 8, "Cra 25 #27-30", 4.0871, -76.1970, 1, 3.0, "2026-09-30"),
            // Sector 2: Galería y Plaza de Mercado
            m(9, "MOD-2025-0009", "Puesto de verduras frescas", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 9, "Cll 26 #25-05", 4.0848, -76.1952, 2, 5.5, "2026-06-30"),
            m(10, "MOD-2025-0010", "Carnicería La Esperanza", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 10, "Cll 26 #25-12", 4.0849, -76.1953, 2, 8.0, "2026-12-31"),
            m(11, "MOD-2025-0011", "Pescadería del Pacífico", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 11, "Cll 26 #25-20", 4.0850, -76.1954, 2, 6.0, "2026-06-30"),
            m(12, "MOD-2025-0012", "Hierbas medicinales", ModuleType.INFORMAL, "Naturismo", ModuleStatus.EN_REVISION, 12, "Cll 26 #25-28", 4.0851, -76.1955, 2, 2.0, null),
            m(13, "MOD-2025-0013", "Granos y abarrotes El Triunfo", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 13, "Cll 26 #25-35", 4.0852, -76.1956, 2, 7.0, "2026-10-31"),
            m(14, "MOD-2025-0014", "Flores y plantas ornamentales", ModuleType.INFORMAL, "Flores", ModuleStatus.APROBADO, 14, "Cll 26 #25-42", 4.0853, -76.1957, 2, 4.0, "2026-04-30"),
            m(15, "MOD-2025-0015", "Lácteos y quesos del campo", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 15, "Cll 27 #25-05", 4.0846, -76.1950, 2, 5.0, "2026-06-30"),
            m(16, "MOD-2025-0016", "Venta de huevos y aves", ModuleType.FORMAL, "Alimentos", ModuleStatus.SUSPENDIDO, 16, "Cll 27 #25-12", 4.0847, -76.1951, 2, 4.5, "2026-06-30"),
            // Sector 3: Parque Boyacá
            m(17, "MOD-2025-0017", "Heladería ambulante", ModuleType.INFORMAL, "Bebidas", ModuleStatus.APROBADO, 17, "Cra 26 #26-01", 4.0840, -76.1945, 3, 1.5, "2026-05-31"),
            m(18, "MOD-2025-0018", "Venta de minutos y accesorios", ModuleType.INFORMAL, "Telecomunicaciones", ModuleStatus.APROBADO, 18, "Cra 26 #26-10", 4.0841, -76.1946, 3, 2.0, "2026-07-31"),
            m(19, "MOD-2025-0019", "Café y aromáticas", ModuleType.FORMAL, "Bebidas", ModuleStatus.APROBADO, 19, "Cra 26 #26-18", 4.0842, -76.1947, 3, 3.5, "2026-11-30"),
            m(20, "MOD-2025-0020", "Puesto de lotería y chance", ModuleType.FORMAL, "Juegos de azar", ModuleStatus.APROBADO, 20, "Cra 26 #26-25", 4.0843, -76.1948, 3, 2.0, "2026-06-30"),
            m(21, "MOD-2025-0021", "Lustrada de zapatos Don Pedro", ModuleType.INFORMAL, "Servicios", ModuleStatus.EN_REVISION, 1, "Cra 26 #26-30", 4.0844, -76.1949, 3, 1.0, null),
            m(22, "MOD-2025-0022", "Venta de periódicos y revistas", ModuleType.FORMAL, "Medios", ModuleStatus.APROBADO, 2, "Cra 27 #26-05", 4.0838, -76.1943, 3, 2.5, "2026-08-31"),
            m(23, "MOD-2025-0023", "Algodones y crispetas", ModuleType.INFORMAL, "Alimentos", ModuleStatus.APROBADO, 3, "Cra 27 #26-12", 4.0839, -76.1944, 3, 1.5, "2026-06-30"),
            m(24, "MOD-2025-0024", "Fotografía instantánea", ModuleType.INFORMAL, "Servicios", ModuleStatus.RECHAZADO, 4, "Cra 27 #26-20", 4.0837, -76.1942, 3, 2.0, null),
            // Sector 4: Parque Céspedes
            m(25, "MOD-2025-0025", "Chontaduro y cocadas", ModuleType.INFORMAL, "Alimentos", ModuleStatus.APROBADO, 5, "Cll 27 #27-01", 4.0832, -76.1938, 4, 1.5, "2026-06-30"),
            m(26, "MOD-2025-0026", "Manualidades y tejidos", ModuleType.INFORMAL, "Artesanías", ModuleStatus.APROBADO, 6, "Cll 27 #27-10", 4.0833, -76.1939, 4, 3.0, "2026-09-30"),
            m(27, "MOD-2025-0027", "Venta de sombreros y gorras", ModuleType.INFORMAL, "Accesorios", ModuleStatus.EN_REVISION, 7, "Cll 27 #27-18", 4.0834, -76.1940, 4, 2.0, null),
            m(28, "MOD-2025-0028", "Libros usados El Saber", ModuleType.FORMAL, "Cultura", ModuleStatus.APROBADO, 8, "Cll 27 #27-25", 4.0835, -76.1941, 4, 4.0, "2026-12-31"),
            m(29, "MOD-2025-0029", "Punto de agua y gaseosas", ModuleType.INFORMAL, "Bebidas", ModuleStatus.APROBADO, 9, "Cll 28 #27-05", 4.0830, -76.1936, 4, 1.0, "2026-05-31"),
            m(30, "MOD-2025-0030", "Globos y juguetes", ModuleType.INFORMAL, "Entretenimiento", ModuleStatus.APROBADO, 10, "Cll 28 #27-12", 4.0831, -76.1937, 4, 2.0, "2026-07-31"),
            // Sector 5: Plaza de Mercado Central
            m(31, "MOD-2025-0031", "Frutería tropical", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 11, "Cra 24 #27-01", 4.0825, -76.1930, 5, 6.0, "2026-06-30"),
            m(32, "MOD-2025-0032", "Especias y condimentos", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 12, "Cra 24 #27-08", 4.0826, -76.1931, 5, 3.5, "2026-11-30"),
            m(33, "MOD-2025-0033", "Panadería artesanal", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 13, "Cra 24 #27-15", 4.0827, -76.1932, 5, 8.0, "2026-12-31"),
            m(34, "MOD-2025-0034", "Ropa de segunda mano", ModuleType.INFORMAL, "Ropa", ModuleStatus.EN_REVISION, 14, "Cra 24 #27-22", 4.0828, -76.1933, 5, 4.0, null),
            m(35, "MOD-2025-0035", "Utensilios de cocina", ModuleType.FORMAL, "Hogar", ModuleStatus.APROBADO, 15, "Cra 24 #27-30", 4.0829, -76.1934, 5, 5.5, "2026-08-31"),
            m(36, "MOD-2025-0036", "Productos de aseo", ModuleType.FORMAL, "Hogar", ModuleStatus.APROBADO, 16, "Cra 25 #27-01", 4.0823, -76.1928, 5, 4.0, "2026-06-30"),
            m(37, "MOD-2025-0037", "Mechas y extensiones", ModuleType.INFORMAL, "Belleza", ModuleStatus.RECHAZADO, 17, "Cra 25 #27-08", 4.0824, -76.1929, 5, 2.5, null),
            m(38, "MOD-2025-0038", "Ferretería popular", ModuleType.FORMAL, "Ferretería", ModuleStatus.APROBADO, 18, "Cra 25 #27-15", 4.0822, -76.1927, 5, 10.0, "2026-12-31"),
            m(39, "MOD-2025-0039", "Comidas rápidas El Paisa", ModuleType.FORMAL, "Alimentos", ModuleStatus.APROBADO, 19, "Cra 25 #27-22", 4.0821, -76.1926, 5, 6.0, "2026-09-30"),
            m(40, "MOD-2025-0040", "Papelería y miscelánea", ModuleType.FORMAL, "Papelería", ModuleStatus.SUSPENDIDO, 20, "Cra 25 #27-30", 4.0820, -76.1925, 5, 5.0, "2026-06-30"),
        )
    }

    // ── Events ────────────────────────────────────────────────────────────────

    private suspend fun seedEvents(firestore: FirebaseFirestore) {
        val events = listOf(
            buildEvent(1, "RAD-EV-2024-041", "Feria Artesanal de Tuluá", EventStatus.PROGRAMADA, "2026-12-10", "2026-12-15", "Parque Boyacá, Cra 26 #26-01", 4.0840, -76.1945, 3L, "Secretaría de Cultura", "Comuna 1", 45, 32, 3L),
            buildEvent(2, "RAD-EV-2024-042", "Mercado Campesino Navideño", EventStatus.PROGRAMADA, "2026-12-20", "2026-12-24", "Plaza de Mercado Central, Cra 24 #27-01", 4.0825, -76.1930, 5L, "Secretaría de Gobierno", "Comuna 1", 60, 45, 5L),
            buildEvent(3, "RAD-EV-2024-043", "Festival Gastronómico del Valle", EventStatus.EN_CURSO, "2026-11-15", "2026-11-22", "Parque Céspedes, Cll 27 #27-01", 4.0832, -76.1938, 4L, "Cámara de Comercio de Tuluá", "Comuna 2", 30, 30, 4L),
            buildEvent(4, "RAD-EV-2024-044", "Feria del Libro y la Cultura", EventStatus.EN_CURSO, "2026-11-18", "2026-11-25", "Parque Boyacá, Cra 26 #26-18", 4.0842, -76.1947, 3L, "Biblioteca Municipal", "Comuna 1", 20, 18, 3L),
            buildEvent(5, "RAD-EV-2024-045", "Expo Emprendedores Tuluá", EventStatus.PROGRAMADA, "2027-01-15", "2027-01-20", "Carrera 25 #25-10", 4.0855, -76.1958, 1L, "SENA Regional Valle", "Comuna 1", 50, 12, 1L),
            buildEvent(6, "RAD-EV-2024-046", "Noche de Velitas Comunitaria", EventStatus.PROGRAMADA, "2026-12-07", "2026-12-07", "Parque Céspedes, Cll 27 #27-10", 4.0833, -76.1939, 4L, "Junta de Acción Comunal", "Comuna 2", 15, 10, 4L),
            buildEvent(7, "RAD-EV-2024-047", "Feria Agropecuaria del Centro Valle", EventStatus.FINALIZADA, "2026-10-01", "2026-10-05", "Galería, Cll 26 #25-05", 4.0848, -76.1952, 2L, "Secretaría de Agricultura", "Comuna 1", 40, 40, 2L),
            buildEvent(8, "RAD-EV-2024-048", "Bazar Escolar Fin de Año", EventStatus.FINALIZADA, "2026-10-20", "2026-10-22", "Carrera 25 #26-05", 4.0860, -76.1962, 1L, "Secretaría de Educación", "Comuna 1", 25, 25, 1L),
        )
        writeBatch(firestore, "events", events) { it["id"].toString() }

        // Sembrar subcollection spots para evento 3 (en curso, lleno)
        seedSpotsForEvent(firestore, 3L, 30) { i ->
            val label = "${('A' + (i - 1) / 10)}-${String.format("%02d", (i - 1) % 10 + 1)}"
            buildSpot(i.toLong(), 3L, label, ((i - 1) % 20 + 1).toLong(), "Comerciante $i")
        }

        // Sembrar subcollection spots para evento 1 (parcialmente lleno)
        seedSpotsForEvent(firestore, 1L, 32) { i ->
            val label = "${('A' + (i - 1) / 15)}-${String.format("%02d", (i - 1) % 15 + 1)}"
            val hasVendor = i <= 20
            buildSpot(
                id = 100L + i,
                eventId = 1L,
                spotLabel = label,
                vendorId = if (hasVendor) ((i - 1) % 20 + 1).toLong() else null,
                vendorName = if (hasVendor) "Comerciante $i" else null,
            )
        }
    }

    private fun buildEvent(
        id: Long, code: String, name: String, status: EventStatus,
        startDate: String, endDate: String,
        addr: String, lat: Double, lng: Double, sectorId: Long,
        organizer: String, comuna: String,
        totalSpots: Int, assignedSpots: Int, zoneId: Long,
    ): Map<String, Any?> = mapOf(
        "id" to id, "code" to code, "name" to name,
        "status" to status.name, "startDate" to startDate, "endDate" to endDate,
        "location" to mapOf(
            "address" to addr, "latitude" to lat, "longitude" to lng,
            "sectorId" to sectorId, "zone" to null,
        ),
        "organizer" to organizer, "comuna" to comuna,
        "totalSpots" to totalSpots.toLong(), "assignedSpots" to assignedSpots.toLong(),
        "zoneId" to zoneId,
    )

    private fun buildSpot(
        id: Long, eventId: Long, spotLabel: String,
        vendorId: Long?, vendorName: String?,
    ): Map<String, Any?> = mapOf(
        "id" to id, "eventId" to eventId, "spotLabel" to spotLabel,
        "vendorId" to vendorId, "vendorName" to vendorName, "moduleId" to null,
    )

    private suspend fun seedSpotsForEvent(
        firestore: FirebaseFirestore,
        eventId: Long,
        count: Int,
        spotBuilder: (Int) -> Map<String, Any?>,
    ) {
        val spots = (1..count).map { spotBuilder(it) }
        spots.chunked(500).forEach { chunk ->
            val batch: WriteBatch = firestore.batch()
            chunk.forEach { spot ->
                val ref = firestore
                    .collection("events")
                    .document(eventId.toString())
                    .collection("spots")
                    .document(spot["id"].toString())
                batch.set(ref, spot)
            }
            batch.commit().await()
        }
    }

    // ── Requests ──────────────────────────────────────────────────────────────

    private suspend fun seedRequests(firestore: FirebaseFirestore) {
        val requests = listOf(
            buildRequest(1, "RAD-2024-0512", RequestType.PERMISO_OCUPACION, "Permiso para venta de alimentos en Carrera 25", "María Elena Gómez", "31.987.654", "Cra 25 #25-10", 4.0855, -76.1958, 1L, "2026-11-10T08:30:00", "2026-11-25T23:59:59", RequestStatus.PENDIENTE, null),
            buildRequest(2, "RAD-2024-0513", RequestType.RENOVACION, "Renovación permiso caseta de jugos", "Carlos Alberto Muñoz", "14.325.678", "Cra 25 #25-32", 4.0857, -76.1960, 1L, "2026-11-12T10:15:00", "2026-11-22T23:59:59", RequestStatus.PENDIENTE, null),
            buildRequest(3, "RAD-2024-0514", RequestType.NUEVO_MODULO, "Solicitud nuevo módulo de artesanías", "Luz Dary Ospina", "66.543.210", "Parque Boyacá, Cra 26", 4.0840, -76.1945, 3L, "2026-11-14T14:00:00", "2026-11-29T23:59:59", RequestStatus.PENDIENTE, null),
            buildRequest(4, "RAD-2024-0515", RequestType.TRASLADO, "Traslado de puesto de verduras a nuevo sector", "Gloria Esperanza Vargas", "31.234.567", "Cll 26 #25-05", 4.0848, -76.1952, 2L, "2026-11-15T09:00:00", "2026-11-30T23:59:59", RequestStatus.PENDIENTE, null),
            buildRequest(5, "RAD-2024-0516", RequestType.EVENTO_ESPECIAL, "Permiso para bazar navideño en Parque Céspedes", "Sandra Patricia Mejía", "66.890.123", "Parque Céspedes, Cll 27", 4.0832, -76.1938, 4L, "2026-11-16T11:30:00", "2026-12-01T23:59:59", RequestStatus.PENDIENTE, null),
            buildRequest(6, "RAD-2024-0517", RequestType.PERMISO_OCUPACION, "Permiso venta de café en la Plaza de Mercado", "Pedro Nel García", "14.678.901", "Plaza de Mercado Central", 4.0825, -76.1930, 5L, "2026-11-18T08:00:00", "2026-12-03T23:59:59", RequestStatus.PENDIENTE, null),
            buildRequest(7, "RAD-2024-0498", RequestType.PERMISO_OCUPACION, "Permiso puesto de frutas esquina Carrera 25", "Jorge Iván Castaño", "16.789.012", "Cra 25 #26-18", 4.0862, -76.1963, 1L, "2026-10-20T09:00:00", "2026-11-05T23:59:59", RequestStatus.APROBADA, null),
            buildRequest(8, "RAD-2024-0501", RequestType.RENOVACION, "Renovación permiso granos y abarrotes", "Martha Lucía Henao", "31.012.345", "Cll 26 #25-35", 4.0852, -76.1956, 2L, "2026-10-25T14:30:00", "2026-11-10T23:59:59", RequestStatus.APROBADA, null),
            buildRequest(9, "RAD-2024-0505", RequestType.NUEVO_MODULO, "Nuevo módulo de heladería en Parque Boyacá", "Patricia Elena Salazar", "31.890.123", "Cra 26 #26-01", 4.0840, -76.1945, 3L, "2026-10-28T10:00:00", "2026-11-12T23:59:59", RequestStatus.APROBADA, null),
            buildRequest(10, "RAD-2024-0508", RequestType.EVENTO_ESPECIAL, "Feria agropecuaria en la Galería", "Fabio Andrés Quintero", "14.234.567", "Galería, Cll 26 #25-05", 4.0848, -76.1952, 2L, "2026-09-15T16:00:00", "2026-09-30T23:59:59", RequestStatus.APROBADA, null),
            buildRequest(11, "RAD-2024-0490", RequestType.PERMISO_OCUPACION, "Permiso venta ambulante zona escolar", "Ana Milena Ríos", "31.456.789", "Cra 25 #26-40", 4.0864, -76.1965, 1L, "2026-10-05T08:00:00", "2026-10-20T23:59:59", RequestStatus.RECHAZADA, "La ubicación solicitada se encuentra en zona de exclusión escolar según el Decreto 045 de 2024."),
            buildRequest(12, "RAD-2024-0493", RequestType.NUEVO_MODULO, "Módulo de fotografía en Parque Boyacá", "Diego Fernando López", "16.012.345", "Cra 27 #26-20", 4.0837, -76.1942, 3L, "2026-10-10T11:00:00", "2026-10-25T23:59:59", RequestStatus.RECHAZADA, "El sector Parque Boyacá se encuentra en nivel de saturación media. No se autorizan nuevos módulos hasta reducir ocupación al 50%."),
            buildRequest(13, "RAD-2024-0496", RequestType.TRASLADO, "Traslado puesto de mechas a Galería", "Yolanda del Carmen Ortiz", "66.456.789", "Cra 25 #27-08", 4.0824, -76.1929, 5L, "2026-10-12T15:00:00", "2026-10-27T23:59:59", RequestStatus.RECHAZADA, "El sector destino (Galería) tiene saturación crítica del 92%. No se permiten traslados entrantes."),
            buildRequest(14, "RAD-2024-0499", RequestType.PERMISO_OCUPACION, "Permiso venta de licor en espacio público", "Rubén Darío Agudelo", "16.678.901", "Parque Céspedes, Cll 28", 4.0830, -76.1936, 4L, "2026-10-15T09:30:00", "2026-10-30T23:59:59", RequestStatus.RECHAZADA, "No se permite la venta de bebidas alcohólicas en zonas de esparcimiento público según la Resolución 123 de 2023."),
        )
        writeBatch(firestore, "requests", requests) { it["id"].toString() }
    }

    private fun buildRequest(
        id: Long, code: String, type: RequestType, title: String,
        applicant: String, applicantId: String,
        addr: String, lat: Double, lng: Double, sectorId: Long,
        createdAt: String, dueAt: String,
        status: RequestStatus, rejectionReason: String?,
    ): Map<String, Any?> = mapOf(
        "id" to id, "code" to code, "type" to type.name,
        "title" to title, "applicant" to applicant, "applicantId" to applicantId,
        "location" to mapOf(
            "address" to addr, "latitude" to lat, "longitude" to lng,
            "sectorId" to sectorId, "zone" to null,
        ),
        "createdAt" to createdAt, "dueAt" to dueAt,
        "status" to status.name, "rejectionReason" to rejectionReason,
        "attachments" to emptyList<String>(),
    )

    // ── Utility ───────────────────────────────────────────────────────────────

    private suspend fun writeBatch(
        firestore: FirebaseFirestore,
        collection: String,
        items: List<Map<String, Any?>>,
        idSelector: (Map<String, Any?>) -> String,
    ) {
        items.chunked(500).forEach { chunk ->
            val batch: WriteBatch = firestore.batch()
            chunk.forEach { item ->
                val ref = firestore.collection(collection).document(idSelector(item))
                batch.set(ref, item)
            }
            batch.commit().await()
        }
    }
}
