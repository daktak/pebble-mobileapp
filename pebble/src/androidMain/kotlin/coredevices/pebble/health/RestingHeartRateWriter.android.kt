package coredevices.pebble.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.RestingHeartRateRecord
import androidx.health.connect.client.records.metadata.Device
import androidx.health.connect.client.records.metadata.Metadata
import io.rebble.libpebblecommon.connection.AppContext
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

/**
 * Platform-specific resting heart rate writer for Android Health Connect.
 *
 * health-kmp 1.7.0 has no resting heart rate record type, so this writes
 * [RestingHeartRateRecord] directly via the AndroidX Health Connect client
 * (already a transitive dependency). health-kmp writeData cannot be used for
 * this type.
 */
internal actual suspend fun writeRestingHeartRate(
    appContext: AppContext,
    dayStartEpochSec: Long,
    bpm: Int,
): Boolean = withContext(Dispatchers.IO) {
    val context: Context = appContext.context
    val client = HealthConnectClient.getOrCreate(context)
    val instant = java.time.Instant.ofEpochSecond(dayStartEpochSec)
    val device = Device(
        type = Device.TYPE_WATCH,
        manufacturer = "Pebble",
        model = "Watch",
    )
    val metadata = Metadata.autoRecordedWithId(
        id = "pebble-rhr-$dayStartEpochSec",
        device = device,
    )
    val record = RestingHeartRateRecord(
        time = instant,
        zoneOffset = java.time.ZoneOffset.UTC,
        beatsPerMinute = bpm.toLong(),
        metadata = metadata,
    )
    try {
        client.insertRecords(listOf(record))
        true
    } catch (e: Exception) {
        false
    }
}

internal actual fun supportsRestingHeartRateWriting(): Boolean = true
