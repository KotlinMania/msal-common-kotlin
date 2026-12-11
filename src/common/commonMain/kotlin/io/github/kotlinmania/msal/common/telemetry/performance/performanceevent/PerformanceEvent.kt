// port-lint: source telemetry/performance/PerformanceEvent.rs
package io.github.kotlinmania.msal.common.telemetry.performance.performanceevent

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

/**
 * * State of the performance event.
 * *
 * * @export
 * * @enum (number)
 */
public val PERFORMANCE_EVENT_STATUS: Value =
    run {
        val m287 = Value.mapNew()
        setValue(m287, Value.Str("NotStarted"), Value.from(Value.Int(0L)))
        setValue(m287, Value.Str("InProgress"), Value.from(Value.Int(1L)))
        setValue(m287, Value.Str("Completed"), Value.from(Value.Int(2L)))
        m287
    }

public typealias SubMeasurement = Value

/**
 * * Performance measurement taken by the library, including metadata about the request and application.
 * *
 * * @export
 * * @typedef (PerformanceEvent)
 */
public typealias PerformanceEvent = Value

public typealias PerformanceEventContext = Value

public typealias PerformanceEventStackedContext = Value

/**
 * * Prefix used to mark telemetry field names as dynamic.
 * * Fields with this prefix in addFields/incrementFields calls will be routed
 * * to the PerformanceEvent.ext sub-object.
 */
public val EXT_FIELD_PREFIX: Value = Value.Str("ext.")

public val INT_FIELDS: Value = Value.setNew()
