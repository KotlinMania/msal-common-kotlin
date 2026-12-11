// port-lint: source error/PlatformBrokerError.rs
package io.github.kotlinmania.msal.common.error.platformbrokererror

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

/**
 * * Converts a numeric tag from MSAL Runtime to a 5-character string representation.
 * * Tags are encoded as 30-bit values (6 bits per character) using a custom symbol space.
 * * @param tag - The numeric tag to convert
 * * @returns The string representation of the tag
 */
public fun tagToString(tag: Value): Value {
    if (isEqual(tag, Value.Int(0L))) {
        return Value.Str("UNTAG")
    }
    val tagSymbolSpace: Value = Value.Str("abcdefghijklmnopqrstuvwxyz0123456789****************************")
    var tagBuffer: Value = Value.Str("*****")
    var chars: Value =
        Value.arrayFrom(listOf(
            Value.from(getValue(tagSymbolSpace, bitAnd((bitShr(tag, Value.Int(24L))), Value.Int(63L)))),
            Value.from(getValue(tagSymbolSpace, bitAnd((bitShr(tag, Value.Int(18L))), Value.Int(63L)))),
            Value.from(getValue(tagSymbolSpace, bitAnd((bitShr(tag, Value.Int(12L))), Value.Int(63L)))),
            Value.from(getValue(tagSymbolSpace, bitAnd((bitShr(tag, Value.Int(6L))), Value.Int(63L)))),
            Value.from(getValue(tagSymbolSpace, bitAnd((bitShr(tag, Value.Int(0L))), Value.Int(63L)))),
        ))
    tagBuffer = join(chars, Value.Str(""))
    return tagBuffer
}

public open class PlatformBrokerError(
    public var statusCode: Value,
    public var tag: Value,
    public var name: Value,
    public var superRef: Value,
) {
    public open fun clone(): PlatformBrokerError = PlatformBrokerError(statusCode, tag, name, superRef)

    override fun toString(): String = "PlatformBrokerError(statusCode=$statusCode, tag=$tag, name=$name, superRef=$superRef)"

    public open fun constructor(args: List<Value>) {
        val errorStatus: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        val errorContext: Value = getArg(args, 2, Value.Null)
        val errorCode: Value = getArg(args, 3, Value.Null)
        val errorTag: Value = getArg(args, 4, Value.Null)
        val tagString: Value = tagToString(errorTag)
        var enhancedErrorContext: Value =
            (if (isTrue(errorContext)) {
                Value.strFrom(RustAllocString.from("$errorContext (Error Code: $errorCode, Tag: $tagString)"))
            } else {
                Value.strFrom(RustAllocString.from("(Error Code: $errorCode, Tag: $tagString)"))
            })
        run {
            this.superRef = AuthError.new(listOf(Value.from(errorStatus), Value.from(correlationId), Value.from(enhancedErrorContext)))
            run {
                val sv = getValue(this.superRef, Value.Str("statusCode"))
                if (!isNull(sv)) {
                    this.statusCode = sv
                }
            }
            run {
                val sv1 = getValue(this.superRef, Value.Str("tag"))
                if (!isNull(sv1)) {
                    this.tag = sv1
                }
            }
            run {
                val sv2 = getValue(this.superRef, Value.Str("name"))
                if (!isNull(sv2)) {
                    this.name = sv2
                }
            }
        }
        this.name = Value.Str("PlatformBrokerError")
        this.statusCode = errorCode
        this.tag = tagString
    }

    public companion object {
        public fun newInstance(args: List<Value>): PlatformBrokerError {
            val instance = PlatformBrokerError(statusCode = Value.Null, tag = Value.Null, name = Value.Null, superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = PlatformBrokerError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "statusCode" -> instance.statusCode.clone()
                        "tag" -> instance.tag.clone()
                        "name" -> instance.name.clone()
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "statusCode" -> {
                            instance.statusCode = v
                        }
                        "tag" -> {
                            instance.tag = v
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
