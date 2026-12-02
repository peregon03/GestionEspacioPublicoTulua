package co.gov.tulua.espaciopublico.ui.events.create

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.gov.tulua.espaciopublico.core.designsystem.TuluaTheme
import co.gov.tulua.espaciopublico.core.map.LatLng
import co.gov.tulua.espaciopublico.core.map.MapMarker
import co.gov.tulua.espaciopublico.core.map.OsmMapView
import co.gov.tulua.espaciopublico.core.map.TuluaMapDefaults

@Composable
fun LocationPickerMap(
    selectedLocation: LatLng?,
    onLocationSelected: (LatLng) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = "Ubicacion del evento",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(4.dp))

        OsmMapView(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            center = selectedLocation ?: TuluaMapDefaults.Center,
            zoom = 16.0,
            markers = if (selectedLocation != null) {
                listOf(
                    MapMarker(
                        id = "selected",
                        position = selectedLocation,
                        title = "Ubicacion seleccionada",
                    )
                )
            } else {
                emptyList()
            },
            onMapClick = { latLng -> onLocationSelected(latLng) },
        )

        Spacer(Modifier.height(4.dp))

        if (selectedLocation != null) {
            Text(
                text = "%.4f, %.4f".format(selectedLocation.latitude, selectedLocation.longitude),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = "Toca el mapa para seleccionar ubicacion",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationPickerMapPreview() {
    TuluaTheme {
        LocationPickerMap(
            selectedLocation = null,
            onLocationSelected = {},
        )
    }
}
