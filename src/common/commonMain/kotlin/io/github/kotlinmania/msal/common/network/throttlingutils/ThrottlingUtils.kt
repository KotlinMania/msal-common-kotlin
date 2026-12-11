// port-lint: source network/ThrottlingUtils.rs
package io.github.kotlinmania.msal.common.network.throttlingutils

import io.github.kotlinmania.msal.common.error.servererror.ServerError
import io.github.kotlinmania.msal.common.network.requestthumbprint.getRequestThumbprint
import io.github.kotlinmania.msal.common.network.responseheaders.getResponseHeader
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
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

public open class ThrottlingUtils(
    public var tsMarker: Value,
) {
    public open fun clone(): ThrottlingUtils = ThrottlingUtils(tsMarker)

    override fun toString(): String = "ThrottlingUtils(tsMarker=$tsMarker)"

    public companion object {
        public fun newInstance(args: List<Value>): ThrottlingUtils = ThrottlingUtils(tsMarker = Value.Null)

        public fun new(args: List<Value>): Value {
            val instance = ThrottlingUtils.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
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

        /**
         * * Prepares a RequestThumbprint to be stored as a key.
         * * @param thumbprint
         */
        public fun generateThrottlingStorageKey(thumbprint: Value): Value = Value.strFrom(RustAllocString.from((getValue(CONSTANTS_NS, Value.Str("THROTTLING_PREFIX"))).toString() + "." + (jsonStringify(thumbprint))))

        /**
         * * Performs necessary throttling checks before a network request.
         * * @param cacheManager
         * * @param thumbprint
         */
        public fun preProcess(cacheManager: Value, thumbprint: Value, correlationId: Value) {
            val key: Value = ThrottlingUtils.generateThrottlingStorageKey(thumbprint)
            val value: Value = invokeMethod((cacheManager), "getThrottlingCache", listOf(Value.from(key), Value.from(correlationId)))
            if (isTrue(value)) {
                if (isLessThan(getValue(value, Value.Str("throttleTime")), Value.Int(dateNowMs()))) {
                    invokeMethod((cacheManager), "removeItem", listOf(Value.from(key), Value.from(correlationId)))
                    return
                }
                jsThrow(Value.from(ServerError.new(listOf(Value.from(run {
                    val orL = Value.from(join(getValue(value, Value.Str("errorCodes")), Value.Str(" ")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.Str(""))
                    }
                }), Value.from(correlationId), Value.from(getValue(value, Value.Str("errorMessage"))), Value.from(getValue(value, Value.Str("subError")))))))
            }
        }

        /**
         * * Performs necessary throttling checks after a network request.
         * * @param cacheManager
         * * @param thumbprint
         * * @param response - Token response with case-insensitive header names.
         */
        public fun postProcess(cacheManager: Value, thumbprint: Value, response: Value, correlationId: Value) {
            val retryAfter: Value = getRetryAfterHeader(response)
            if (isTrue(ThrottlingUtils.checkResponseStatus(response)) || (retryAfter != Value.Null)) {
                var thumbprintValue: Value = run {
                    val m195 = Value.mapNew()
                    setValue(m195, Value.Str("throttleTime"), Value.from(ThrottlingUtils.calculateThrottleTime(
                        parseInt(run {
                            val orL = Value.from(retryAfter)
                            if (isTrue(orL)) {
                                orL
                            } else {
                                Value.from(Value.Str(""))
                            }
                        }),
                    )))
                    setValue(m195, Value.Str("error"), Value.from(getValue(getValue(response, Value.Str("body")), Value.Str("error"))))
                    setValue(m195, Value.Str("errorCodes"), Value.from(getValue(getValue(response, Value.Str("body")), Value.Str("error_codes"))))
                    setValue(m195, Value.Str("errorMessage"), Value.from(getValue(getValue(response, Value.Str("body")), Value.Str("error_description"))))
                    setValue(m195, Value.Str("subError"), Value.from(getValue(getValue(response, Value.Str("body")), Value.Str("suberror"))))
                    m195
                }
                invokeMethod((cacheManager), "setThrottlingCache", listOf(Value.from(ThrottlingUtils.generateThrottlingStorageKey(thumbprint)), Value.from(thumbprintValue), Value.from(correlationId)))
            }
        }

        /**
         * * Checks a NetworkResponse object's status codes against 429 or 5xx
         * * @param response
         */
        public fun checkResponseStatus(response: Value): Value =
            Value.from((run {
                val orL = Value.from(isEqual(getValue(response, Value.Str("status")), Value.Int(429L)))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from((isGreaterThanOrEqual(getValue(response, Value.Str("status")), Value.Int(500L)) && isLessThan(getValue(response, Value.Str("status")), Value.Int(600L))))
                }
            }))

        /**
         * * Checks a NetworkResponse object's RetryAfter header
         * * @param response - Token response with case-insensitive header names.
         */
        public fun checkResponseForRetryAfter(response: Value): Value = Value.from(Value.Bool(getRetryAfterHeader(response) != Value.Null))

        /**
         * * Calculates the Unix-time value for a throttle to expire given throttleTime in seconds.
         * * @param throttleTime
         */
        public fun calculateThrottleTime(throttleTime: Value): Value {
            var time: Value =
                (if (isLessThanOrEqual(throttleTime, Value.Int(0L))) {
                    Value.Int(0L)
                } else {
                    throttleTime.clone()
                })
            val currentSeconds: Value = divide(Value.Int(dateNowMs()), Value.Int(1000L))
            return mathFloor(multiply(Math.min(add(currentSeconds, (run {
                val orL1 = Value.from(time)
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(getValue(CONSTANTS_NS, Value.Str("DEFAULT_THROTTLE_TIME_SECONDS")))
                }
            })), add(currentSeconds, getValue(CONSTANTS_NS, Value.Str("DEFAULT_MAX_THROTTLE_TIME_SECONDS")))), Value.Int(1000L)))
        }

        public fun removeThrottle(cacheManager: Value, clientId: Value, request: Value, homeAccountIdentifier: Value) {
            val thumbprint: Value = getRequestThumbprint(clientId, request, homeAccountIdentifier)
            val key: Value = ThrottlingUtils.generateThrottlingStorageKey(thumbprint)
            invokeMethod((cacheManager), "removeItem", listOf(Value.from(key), Value.from(getValue(request, Value.Str("correlationId")))))
        }
    }
}

/**
 * Reads Retry-After only for non-success responses.
 */
public fun getRetryAfterHeader(response: Value): Value {
    if (isTrue((isLessThan(getValue(response, Value.Str("status")), Value.Int(200L)) || isGreaterThanOrEqual(getValue(response, Value.Str("status")), Value.Int(300L)))) && isTrue(getValue(response, Value.Str("headers")))) {
        return getResponseHeader(getValue(response, Value.Str("headers")), getValue(getValue(CONSTANTS_NS, Value.Str("HeaderNames")), Value.Str("RETRY_AFTER")))
    }
    return Value.Null
}
