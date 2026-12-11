// port-lint: source telemetry/performance/StubPerformanceClient.rs
package io.github.kotlinmania.msal.common.telemetry.performance.stubperformanceclient

import io.github.kotlinmania.msal.common.telemetry.performance.performanceevent.PERFORMANCE_EVENT_STATUS
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.tsruntime.*
import io.github.kotlinmania.tsruntime.AbortController
import io.github.kotlinmania.tsruntime.Buffer
import io.github.kotlinmania.tsruntime.Error
import io.github.kotlinmania.tsruntime.Headers
import io.github.kotlinmania.tsruntime.JSON
import io.github.kotlinmania.tsruntime.Math
import io.github.kotlinmania.tsruntime.Number
import io.github.kotlinmania.tsruntime.Object
import io.github.kotlinmania.tsruntime.Promise
import io.github.kotlinmania.tsruntime.URLSearchParams
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.WeakMap
import io.github.kotlinmania.tsruntime.WeakSet

public open class StubPerformanceMeasurement(
    public var tsMarker: Value,
) {
    public open fun clone(): StubPerformanceMeasurement = StubPerformanceMeasurement(tsMarker)

    override fun toString(): String = "StubPerformanceMeasurement(tsMarker=$tsMarker)"

    public open fun startMeasurement() {
        return
    }

    public open fun endMeasurement() {
        return
    }

    public open fun flushMeasurement(): Value = Value.Null

    public companion object {
        public fun newInstance(args: List<Value>): StubPerformanceMeasurement = StubPerformanceMeasurement(tsMarker = Value.Null)

        public fun new(args: List<Value>): Value {
            val instance = StubPerformanceMeasurement.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "startMeasurement" -> {
                            instance.startMeasurement()
                            Value.Null
                        }
                        "endMeasurement" -> {
                            instance.endMeasurement()
                            Value.Null
                        }
                        "flushMeasurement" -> Value.from(instance.flushMeasurement())
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

public open class StubPerformanceClient(
    public var tsMarker: Value,
) {
    public open fun clone(): StubPerformanceClient = StubPerformanceClient(tsMarker)

    override fun toString(): String = "StubPerformanceClient(tsMarker=$tsMarker)"

    public open fun generateId(): Value = Value.Str("callback-id")

    public open fun startMeasurement(measureName: Value, correlationId: Value): Value =
        run {
            val m288 = Value.mapNew()
            setValue(m288, Value.Str("end"), Value.from({ Value.Null }))
            setValue(m288, Value.Str("discard"), Value.from({}))
            setValue(m288, Value.Str("add"), Value.from({}))
            setValue(m288, Value.Str("increment"), Value.from({}))
            setValue(m288, Value.Str("event"), Value.from(run {
                val m289 = Value.mapNew()
                setValue(m289, Value.Str("eventId"), Value.from(this.generateId()))
                setValue(m289, Value.Str("status"), Value.from(getValue(PERFORMANCE_EVENT_STATUS, Value.Str("InProgress"))))
                setValue(m289, Value.Str("authority"), Value.from(Value.Str("")))
                setValue(m289, Value.Str("libraryName"), Value.from(Value.Str("")))
                setValue(m289, Value.Str("libraryVersion"), Value.from(Value.Str("")))
                setValue(m289, Value.Str("clientId"), Value.from(Value.Str("")))
                setValue(m289, Value.Str("name"), Value.from(measureName.clone()))
                setValue(m289, Value.Str("startTimeMs"), Value.from(Value.Int(dateNowMs())))
                setValue(m289, Value.Str("correlationId"), Value.from(run {
                    val orL = Value.from(correlationId)
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                m289
            }))
            m288
        }

    public open fun endMeasurement(): Value = Value.Null

    public open fun discardMeasurements() {
        return
    }

    public open fun removePerformanceCallback(): Value = Value.Bool(true)

    public open fun addPerformanceCallback(): Value = Value.Str("")

    public open fun emitEvents() {
        return
    }

    public open fun addFields() {
        return
    }

    public open fun addGlobalFields() {
        return
    }

    public open fun incrementFields() {
        return
    }

    public open fun cacheEventByCorrelationId() {
        return
    }

    public companion object {
        public fun newInstance(args: List<Value>): StubPerformanceClient = StubPerformanceClient(tsMarker = Value.Null)

        public fun new(args: List<Value>): Value {
            val instance = StubPerformanceClient.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "generateId" -> Value.from(instance.generateId())
                        "startMeasurement" -> Value.from(instance.startMeasurement(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "endMeasurement" -> Value.from(instance.endMeasurement())
                        "discardMeasurements" -> {
                            instance.discardMeasurements()
                            Value.Null
                        }
                        "removePerformanceCallback" -> Value.from(instance.removePerformanceCallback())
                        "addPerformanceCallback" -> Value.from(instance.addPerformanceCallback())
                        "emitEvents" -> {
                            instance.emitEvents()
                            Value.Null
                        }
                        "addFields" -> {
                            instance.addFields()
                            Value.Null
                        }
                        "addGlobalFields" -> {
                            instance.addGlobalFields()
                            Value.Null
                        }
                        "incrementFields" -> {
                            instance.incrementFields()
                            Value.Null
                        }
                        "cacheEventByCorrelationId" -> {
                            instance.cacheEventByCorrelationId()
                            Value.Null
                        }
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
