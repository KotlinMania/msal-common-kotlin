// port-lint: source utils/FunctionWrappers.rs
package io.github.kotlinmania.msal.common.utils.functionwrappers

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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

// eslint-disable-next-line @typescript-eslint/no-explicit-any

/**
 * * Wraps a function with a performance measurement.
 * * Usage: invoke(functionToCall, performanceClient, "EventName", "correlationId")(...argsToPassToFunction)
 * * @param callback
 * * @param eventName
 * * @param logger
 * * @param telemetryClient
 * * @param correlationId
 * * @returns
 * * @internal
 */
public val INVOKE: Value =
    Value.from(closure@{ callback: Value, eventName: Value, logger: Value, telemetryClient: Value, correlationId: Value ->
        return@closure closure1@{ args: Value ->
            logger.trace(Value.strFrom(RustAllocString.from("Executing function '$eventName'")), correlationId)
            var inProgressEvent: Value = telemetryClient.startMeasurement(eventName, correlationId)
            if (isTrue(correlationId)) {
                // Track number of times this API is called in a single request
                telemetryClient.incrementFields(run {
                    val m325 = Value.mapNew()
                    setValue(m325, Value.from(Value.strFrom(RustAllocString.from("ext.${eventName}CallCount"))), Value.from(Value.Int(1L)))
                    m325
                }, correlationId)
            }
            var tryRet13: Value = Value.Null
            var tryDidRet13: Boolean = false
            val tryResult =
                tsTry(closure2@{
                    var result: Value = callback(args)
                    invokeMethod((inProgressEvent), "end", listOf(Value.from(run {
                        val m327 = Value.mapNew()
                        setValue(m327, Value.Str("success"), Value.from(Value.Bool(true)))
                        m327
                    })))
                    logger.trace(Value.strFrom(RustAllocString.from("Returning result from '$eventName'")), correlationId)
                    tryRet13 = Value.from(result)
                    tryDidRet13 = true
                    return@closure2 Value.Null
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val e: Value = tryErr.clone()
                logger.trace(Value.strFrom(RustAllocString.from("Error occurred in '$eventName'")), correlationId)
                val tryResult1 =
                    tsTry({
                        // Prevent numeric error details from being treated as minified log hashes.
                        logger.tracePii(Value.strFrom(RustAllocString.from("Error details: '${jsonStringify(e)}'")), correlationId)
                    })
                if (tryResult1 != null) {
                    logger.trace(Value.Str("Unable to print error message."), correlationId)
                }
                invokeMethod((inProgressEvent), "end", listOf(Value.from(run {
                    val m328 = Value.mapNew()
                    setValue(m328, Value.Str("success"), Value.from(Value.Bool(false)))
                    m328
                }), Value.from(e)))
                jsThrow(e)
            }
            if (tryDidRet13) {
                return@closure1 tryRet13
            }
        }
    })

// eslint-disable-next-line @typescript-eslint/no-explicit-any

/**
 * * Wraps an async function with a performance measurement.
 * * Usage: invokeAsync(functionToCall, performanceClient, "EventName", "correlationId")(...argsToPassToFunction)
 * * @param callback
 * * @param eventName
 * * @param logger
 * * @param telemetryClient
 * * @param correlationId
 * * @returns
 * * @internal
 * *
 */
public val INVOKE_ASYNC: Value =
    Value.from(closure3@{ callback: Value, eventName: Value, logger: Value, telemetryClient: Value, correlationId: Value ->
        return@closure3 closure4@{ args: Value ->
            logger.trace(Value.strFrom(RustAllocString.from("Executing function '$eventName'")), correlationId)
            var inProgressEvent: Value = telemetryClient.startMeasurement(eventName, correlationId)
            if (isTrue(correlationId)) {
                // Track number of times this API is called in a single request
                telemetryClient.incrementFields(run {
                    val m329 = Value.mapNew()
                    setValue(m329, Value.from(Value.strFrom(RustAllocString.from("ext.${eventName}CallCount"))), Value.from(Value.Int(1L)))
                    m329
                }, correlationId)
            }
            return@closure4 callback(args).then(
                closure5@{ response: Value ->
                    logger.trace(Value.strFrom(RustAllocString.from("Returning result from '$eventName'")), correlationId)
                    invokeMethod((inProgressEvent), "end", listOf(Value.from(run {
                        val m340 = Value.mapNew()
                        setValue(m340, Value.Str("success"), Value.from(Value.Bool(true)))
                        m340
                    })))
                    return@closure5 response
                },
            ).catch({ e: Value ->
                logger.trace(Value.strFrom(RustAllocString.from("Error occurred in '$eventName'")), correlationId)
                val tryResult =
                    tsTry({
                        logger.tracePii(Value.strFrom(RustAllocString.from("Error details: '${jsonStringify(e)}'")), correlationId)
                    })
                if (tryResult != null) {
                    logger.trace(Value.Str("Unable to print error message."), correlationId)
                }
                invokeMethod((inProgressEvent), "end", listOf(Value.from(run {
                    val m331 = Value.mapNew()
                    setValue(m331, Value.Str("success"), Value.from(Value.Bool(false)))
                    m331
                }), Value.from(e)))
                jsThrow(e)
            })
        }
    })
