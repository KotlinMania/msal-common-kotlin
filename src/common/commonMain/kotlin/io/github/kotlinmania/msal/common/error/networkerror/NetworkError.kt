// port-lint: source error/NetworkError.rs
package io.github.kotlinmania.msal.common.error.networkerror

import io.github.kotlinmania.msal.common.error.autherror.AuthError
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

public open class NetworkError(
    public var error: Value,
    public var httpStatus: Value,
    public var responseHeaders: Value,
    public var name: Value,
    public var superRef: Value,
) {
    public open fun clone(): NetworkError = NetworkError(error, httpStatus, responseHeaders, name, superRef)

    override fun toString(): String = "NetworkError(error=$error, httpStatus=$httpStatus, responseHeaders=$responseHeaders, name=$name, superRef=$superRef)"

    public open fun constructor(args: List<Value>) {
        val error: Value = getArg(args, 0, Value.Null)
        val httpStatus: Value = getArg(args, 1, Value.Null)
        val responseHeaders: Value = getArg(args, 2, Value.Null)
        run {
            this.superRef = AuthError.new(listOf(
                Value.from(getValueK(error, "errorCode")),
                Value.from(getValueK(error, "correlationId")),
                Value.from(getValueK(error, "errorMessage")),
                Value.from(getValueK(error, "subError")),
            ))
            run {
                val sv = getValue(this.superRef, Value.Str("error"))
                if (!isNull(sv)) {
                    this.error = sv
                }
            }
            run {
                val sv1 = getValue(this.superRef, Value.Str("httpStatus"))
                if (!isNull(sv1)) {
                    this.httpStatus = sv1
                }
            }
            run {
                val sv2 = getValue(this.superRef, Value.Str("responseHeaders"))
                if (!isNull(sv2)) {
                    this.responseHeaders = sv2
                }
            }
            run {
                val sv3 = getValue(this.superRef, Value.Str("name"))
                if (!isNull(sv3)) {
                    this.name = sv3
                }
            }
        }
        this.name = Value.Str("NetworkError")
        this.error = error
        this.httpStatus = httpStatus
        this.responseHeaders = responseHeaders
    }

    public companion object {
        public fun newInstance(args: List<Value>): NetworkError {
            val instance = NetworkError(error = Value.Null, httpStatus = Value.Null, responseHeaders = Value.Null, name = Value.Null, superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = NetworkError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "error" -> instance.error.clone()
                        "httpStatus" -> instance.httpStatus.clone()
                        "responseHeaders" -> instance.responseHeaders.clone()
                        "name" -> instance.name.clone()
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "error" -> {
                            instance.error = v
                        }
                        "httpStatus" -> {
                            instance.httpStatus = v
                        }
                        "responseHeaders" -> {
                            instance.responseHeaders = v
                        }
                        "name" -> {
                            instance.name = v
                        }
                        else -> {
                            setValue(instance.superRef, k, v)
                        }
                    }
                }
            val obj = makeTsObject(instance.clone(), inv, get, set)
            setValue(instance.superRef, Value.Str("__self"), obj.clone())
            return obj
        }
    }
}

/**
 * * Creates NetworkError object for a failed network request
 * * @param error - Error to be thrown back to the caller
 * * @param httpStatus - Status code of the network request
 * * @param responseHeaders - Response headers of the network request, when available
 * * @returns NetworkError object
 */
public fun createNetworkError(error: Value, httpStatus: Value, responseHeaders: Value, additionalError: Value): Value {
    setValue(error, Value.Str("errorMessage"), Value.strFrom(RustAllocString.from((getValue(error, Value.Str("errorMessage"))).toString() + ", additionalErrorInfo: error.name:" + (getValue(additionalError, Value.Str("name"))) + ", error.message:" + (getValue(additionalError, Value.Str("message"))))))
    return Value.from(Value.from(NetworkError.new(listOf(Value.from(error), Value.from(httpStatus), Value.from(responseHeaders)))))
}
