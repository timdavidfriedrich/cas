package at.fhooe.sail.cas.domain.rules

import android.util.Log
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.memberFunctions

private const val TAG = "DynamicExecutor"

object DynamicExecutor {

    fun execute(instance: Any, methodName: String, vararg paramValues: String) {
        val kClass: KClass<out Any> = instance::class

        val function: KFunction<*> = kClass.memberFunctions.find {
            it.name == methodName && it.parameters.size == paramValues.size + 1
        } ?: run {
            Log.e(TAG, "execute() --> $methodName not found in ${kClass.qualifiedName}")
            throw IllegalArgumentException("Method not found: $methodName")
        }

        val convertedParams: List<Any> = paramValues.mapIndexed { i, raw ->
            val target: KParameter = function.parameters[i + 1]
            when (target.type.classifier) {
                String::class -> raw
                Int::class -> raw.toInt()
                else -> throw IllegalArgumentException("Unsupported parameter type for $methodName")
            }
        }
        function.call(instance, *convertedParams.toTypedArray())
    }
}
