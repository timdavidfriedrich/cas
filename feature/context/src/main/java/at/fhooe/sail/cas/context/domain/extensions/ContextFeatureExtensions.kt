package at.fhooe.sail.cas.context.domain.extensions

import android.util.Log
import at.fhooe.sail.android.dsl_parser.tree.context.ContextDaytime
import at.fhooe.sail.android.dsl_parser.tree.context.ContextObject
import at.fhooe.sail.cas.context.domain.entities.ContextFeature
import at.fhooe.sail.cas.context.domain.entities.ContextValue

private const val TAG = "ContextFeatureExtensions"

private const val TYPE_DAYTIME = 5000

fun ContextFeature.toContextObject(): ContextObject? = when (type) {
    TYPE_DAYTIME -> {
        val v = value
        if (v is ContextValue.StringValue) {
            ContextDaytime(v.v)
        } else {
            Log.e(TAG, "toContextObject() wrong value type for daytime context")
            null
        }
    }

    else -> null
}
