package co.gov.tulua.espaciopublico

import android.app.Application
import co.gov.tulua.espaciopublico.core.map.OsmConfig
import co.gov.tulua.espaciopublico.data.firebase.FirestoreSeeder
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class TuluaApp : Application() {

    @Inject
    lateinit var firestore: FirebaseFirestore

    override fun onCreate() {
        super.onCreate()
        OsmConfig.init(this)

        // Seed Firestore con datos iniciales si esta vacio (solo en prod)
        if (!BuildConfig.USE_MOCK) {
            CoroutineScope(Dispatchers.IO).launch {
                FirestoreSeeder.seedIfEmpty(firestore)
            }
        }
    }
}
