package com.volttracker.obdpoc.hub

import android.content.res.Resources
import com.volttracker.obdpoc.R
import com.volttracker.obdpoc.widget.WidgetSnapshot
import com.volttracker.obdpoc.widget.WidgetStateFormatter

/**
 * The one line the Hub shows for the car. [level] is `ok` while the reading is current and
 * `unknown` otherwise; [asOfMs] is when it was read (epoch ms), null when nothing ever was.
 */
data class HubStatus(
    val level: String,
    val text: String,
    val asOfMs: Long?,
) {
    companion object {
        const val OK = "ok"
        const val UNKNOWN = "unknown"
    }
}

/** The Hub's line for the widget's [snapshot]. Charging is only claimed while readings still come in. */
fun hubStatus(
    snapshot: WidgetSnapshot,
    nowMs: Long,
    resources: Resources,
): HubStatus {
    val asOfMs = snapshot.freshnessAtMs().takeIf { snapshot.hasData() }
    if (!snapshot.hasSoc()) {
        return HubStatus(HubStatus.UNKNOWN, resources.getString(R.string.hub_status_no_charge), asOfMs)
    }
    val display = WidgetStateFormatter.format(snapshot, nowMs)
    val charging = display.status == WidgetStateFormatter.Status.CHARGING && snapshot.connected && !display.stale
    val text = if (charging) R.string.hub_status_charging else R.string.hub_status_charge
    return HubStatus(
        level = if (display.stale) HubStatus.UNKNOWN else HubStatus.OK,
        text = resources.getString(text, display.socText),
        asOfMs = asOfMs,
    )
}
