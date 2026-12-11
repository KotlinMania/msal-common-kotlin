// port-lint: source telemetry/performance/IPerformanceClient.rs
package io.github.kotlinmania.msal.common.telemetry.performance.iperformanceclient

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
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

public typealias PerformanceCallbackFunction = Value

public typealias InProgressPerformanceEvent = Value

public interface IPerformanceClient {
    public fun startMeasurement(measureName: RustAllocString, correlationId: RustAllocString?): Value

    public fun endMeasurement(event: Value): Value

    public fun discardMeasurements(correlationId: RustAllocString)

    public fun addFields(fields: Value, correlationId: RustAllocString)

    public fun addGlobalFields(fields: Value)

    public fun incrementFields(fields: Value, correlationId: RustAllocString)

    public fun removePerformanceCallback(callbackId: RustAllocString): Boolean

    public fun addPerformanceCallback(callback: Value): RustAllocString

    public fun emitEvents(events: Vec<Value, Global>, correlationId: RustAllocString)

    public fun generateId(): RustAllocString
}
