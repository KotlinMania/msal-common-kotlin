// port-lint: source error/AuthError.rs
package io.github.kotlinmania.msal.common.error.autherror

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

public fun getDefaultErrorMessage(code: Value): Value = Value.strFrom(RustAllocString.from("See https://aka.ms/msal.js.errors#$code for details"))

public open class AuthError(
    public var errorCode: Value,
    public var errorMessage: Value,
    public var subError: Value,
    public var correlationId: Value,
    public var platformBrokerError: Value,
    public var name: Value,
) {
    public open fun clone(): AuthError = AuthError(errorCode, errorMessage, subError, correlationId, platformBrokerError, name)

    override fun toString(): String = "AuthError(errorCode=$errorCode, errorMessage=$errorMessage, subError=$subError, correlationId=$correlationId, platformBrokerError=$platformBrokerError, name=$name)"

    public open fun constructor(args: List<Value>) {
        val errorCode: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        val errorMessage: Value = getArg(args, 2, Value.Null)
        val suberror: Value = getArg(args, 3, Value.Null)
        var message: Value = run {
            val orL = Value.from(errorMessage)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(((if (isTrue(errorCode)) {
                    getDefaultErrorMessage(errorCode)
                } else {
                    Value.Str("")
                })))
            }
        }
        var errorString: Value =
            (if (isTrue(message)) {
                Value.strFrom(RustAllocString.from("$errorCode: $message"))
            } else {
                errorCode.clone()
            })
        this.errorCode = run {
            val orL1 = Value.from(errorCode)
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.errorMessage = run {
            val orL2 = Value.from(message)
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.subError = run {
            val orL3 = Value.from(suberror)
            if (isTrue(orL3)) {
                orL3
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.correlationId = correlationId
        this.name = Value.Str("AuthError")
    }

    public companion object {
        public fun newInstance(args: List<Value>): AuthError {
            val instance = AuthError(errorCode = Value.Null, errorMessage = Value.Null, subError = Value.Null, correlationId = Value.Null, platformBrokerError = Value.Null, name = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AuthError.newInstance(args)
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
                        "subError" -> instance.subError.clone()
                        "correlationId" -> instance.correlationId.clone()
                        "platformBrokerError" -> instance.platformBrokerError.clone()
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
                        "subError" -> {
                            instance.subError = v
                        }
                        "correlationId" -> {
                            instance.correlationId = v
                        }
                        "platformBrokerError" -> {
                            instance.platformBrokerError = v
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

public fun createAuthError(code: Value, correlationId: Value, additionalMessage: Value): Value =
    Value.from(Value.from(AuthError.new(listOf(Value.from(code), Value.from(correlationId), Value.from(run {
        val orL = Value.from(additionalMessage)
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(getDefaultErrorMessage(code))
        }
    })))))
