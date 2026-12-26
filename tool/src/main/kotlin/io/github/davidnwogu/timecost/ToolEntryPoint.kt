package io.github.davidnwogu.timecost

import com.thelightphone.sdk.EntryPoint
import com.thelightphone.sdk.LightEntryPoint
import com.thelightphone.sdk.shared.LightServerData
import kotlinx.coroutines.flow.StateFlow

/** Time Cost is fully offline: no server registration or push handling. */
@EntryPoint
object ToolEntryPoint : LightEntryPoint {
    override suspend fun onToolCreate(
        serverData: StateFlow<LightServerData?>,
    ) {
        // Nothing to initialise.
    }

    override suspend fun onPushNotification(
        data: ByteArray,
    ) {
        // No push notifications.
    }
}
