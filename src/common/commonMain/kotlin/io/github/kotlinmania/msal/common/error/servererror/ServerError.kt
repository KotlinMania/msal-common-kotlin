// port-lint: source error/ServerError.rs
package io.github.kotlinmania.msal.common.error.servererror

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

public open class ServerError(
    public var errorNo: Value,
    public var status: Value,
    public var name: Value,
    public var superRef: Value,
) {
    public open fun clone(): ServerError = ServerError(errorNo, status, name, superRef)

    override fun toString(): String = "ServerError(errorNo=$errorNo, status=$status, name=$name, superRef=$superRef)"

    public open fun constructor(args: List<Value>) {
        val errorCode: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        val errorMessage: Value = getArg(args, 2, Value.Null)
        val subError: Value = getArg(args, 3, Value.Null)
        val errorNo: Value = getArg(args, 4, Value.Null)
        val status: Value = getArg(args, 5, Value.Null)
        run {
            this.superRef = AuthError.new(listOf(Value.from(errorCode), Value.from(correlationId), Value.from(errorMessage), Value.from(subError)))
            run {
                val sv = getValue(this.superRef, Value.Str("errorNo"))
                if (!isNull(sv)) {
                    this.errorNo = sv
                }
            }
            run {
                val sv1 = getValue(this.superRef, Value.Str("status"))
                if (!isNull(sv1)) {
                    this.status = sv1
                }
            }
            run {
                val sv2 = getValue(this.superRef, Value.Str("name"))
                if (!isNull(sv2)) {
                    this.name = sv2
                }
            }
        }
        this.name = Value.Str("ServerError")
        this.errorNo = errorNo
        this.status = status
    }

    public companion object {
        public fun newInstance(args: List<Value>): ServerError {
            val instance = ServerError(errorNo = Value.Null, status = Value.Null, name = Value.Null, superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = ServerError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "errorNo" -> instance.errorNo.clone()
                        "status" -> instance.status.clone()
                        "name" -> instance.name.clone()
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "errorNo" -> {
                            instance.errorNo = v
                        }
                        "status" -> {
                            instance.status = v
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
