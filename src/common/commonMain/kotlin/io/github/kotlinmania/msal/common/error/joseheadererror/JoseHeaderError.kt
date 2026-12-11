// port-lint: source error/JoseHeaderError.rs
package io.github.kotlinmania.msal.common.error.joseheadererror

import io.github.kotlinmania.msal.common.error.autherror.AuthError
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

public open class JoseHeaderError(
    public var name: Value,
    public var superRef: Value,
) {
    public open fun clone(): JoseHeaderError = JoseHeaderError(name, superRef)

    override fun toString(): String = "JoseHeaderError(name=$name, superRef=$superRef)"

    public open fun constructor(args: List<Value>) {
        val errorCode: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        val errorMessage: Value = getArg(args, 2, Value.Null)
        run {
            this.superRef = AuthError.new(listOf(Value.from(errorCode), Value.from(correlationId), Value.from(errorMessage)))
            run {
                val sv = getValue(this.superRef, Value.Str("name"))
                if (!isNull(sv)) {
                    this.name = sv
                }
            }
        }
        this.name = Value.Str("JoseHeaderError")
    }

    public companion object {
        public fun newInstance(args: List<Value>): JoseHeaderError {
            val instance = JoseHeaderError(name = Value.Null, superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = JoseHeaderError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "name" -> instance.name.clone()
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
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
 * Returns JoseHeaderError object
 */
public fun createJoseHeaderError(code: Value, correlationId: Value): Value = Value.from(Value.from(JoseHeaderError.new(listOf(Value.from(code), Value.from(correlationId)))))
