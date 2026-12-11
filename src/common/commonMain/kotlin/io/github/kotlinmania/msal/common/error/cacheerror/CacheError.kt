// port-lint: source error/CacheError.rs
package io.github.kotlinmania.msal.common.error.cacheerror

import io.github.kotlinmania.msal.common.error.autherror.getDefaultErrorMessage
import io.github.kotlinmania.msal.common.error.cacheerrorcodes.CACHE_ERROR_CODES_NS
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

public open class CacheError(
    public var errorCode: Value,
    public var errorMessage: Value,
    public var name: Value,
) {
    public open fun clone(): CacheError = CacheError(errorCode, errorMessage, name)

    override fun toString(): String = "CacheError(errorCode=$errorCode, errorMessage=$errorMessage, name=$name)"

    public open fun constructor(args: List<Value>) {
        val errorCode: Value = getArg(args, 0, Value.Null)
        val errorMessage: Value = getArg(args, 1, Value.Null)
        var message: Value = run {
            val orL = Value.from(errorMessage)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getDefaultErrorMessage(errorCode))
            }
        }
        this.name = Value.Str("CacheError")
        this.errorCode = errorCode
        this.errorMessage = message
    }

    public companion object {
        public fun newInstance(args: List<Value>): CacheError {
            val instance = CacheError(errorCode = Value.Null, errorMessage = Value.Null, name = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = CacheError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "errorCode" -> instance.errorCode.clone()
                        "errorMessage" -> instance.errorMessage.clone()
                        "name" -> instance.name.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "errorCode" -> {
                            instance.errorCode = v
                        }
                        "errorMessage" -> {
                            instance.errorMessage = v
                        }
                        "name" -> {
                            instance.name = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

/**
 * * Helper function to wrap browser errors in a CacheError object
 * * @param e
 * * @returns
 */
public fun createCacheError(e: Value): Value {
    if (!isTrue((isInstance(e, Error)))) {
        return Value.from(Value.from(CacheError.new(listOf(Value.from(getValue(CACHE_ERROR_CODES_NS, Value.Str("cacheErrorUnknown")))))))
    }
    if (isEqual(getValue(e, Value.Str("name")), Value.Str("QuotaExceededError")) || isEqual(getValue(e, Value.Str("name")), Value.Str("NS_ERROR_DOM_QUOTA_REACHED")) || isTrue((contains(getValue(e, Value.Str("message")), Value.Str("exceeded the quota"))))) {
        return Value.from(Value.from(CacheError.new(listOf(Value.from(getValue(CACHE_ERROR_CODES_NS, Value.Str("cacheQuotaExceeded")))))))
    } else {
        return Value.from(Value.from(CacheError.new(listOf(Value.from(getValue(e, Value.Str("name"))), Value.from(getValue(e, Value.Str("message")))))))
    }
    return Value.Null
}
