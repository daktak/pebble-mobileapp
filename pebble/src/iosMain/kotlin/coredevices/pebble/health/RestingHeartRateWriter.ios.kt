package coredevices.pebble.health

import io.rebble.libpebblecommon.connection.AppContext

/** Health Connect scoped: resting heart rate is not written to Apple Health in this change. */
internal actual fun supportsRestingHeartRateWriting(): Boolean = false

internal actual suspend fun writeRestingHeartRate(
    appContext: AppContext,
    dayStartEpochSec: Long,
    bpm: Int,
): Boolean = false
