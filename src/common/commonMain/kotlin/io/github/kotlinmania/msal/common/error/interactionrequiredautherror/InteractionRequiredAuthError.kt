// port-lint: source error/InteractionRequiredAuthError.rs
package io.github.kotlinmania.msal.common.error.interactionrequiredautherror

import io.github.kotlinmania.msal.common.error.autherror.AuthError
import io.github.kotlinmania.msal.common.error.interactionrequiredautherrorcodes.INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS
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
 * * InteractionRequiredServerErrorMessage contains string constants used by error codes and messages returned by the server indicating interaction is required
 */
public val INTERACTION_REQUIRED_SERVER_ERROR_MESSAGE: Value =
    Value.arrayFrom(listOf(
        Value.from(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("interactionRequired"))),
        Value.from(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("consentRequired"))),
        Value.from(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("loginRequired"))),
        Value.from(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("badToken"))),
        Value.from(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("uiNotAllowed"))),
        Value.from(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("interruptedUser"))),
    ))

public val INTERACTION_REQUIRED_AUTH_SUB_ERROR_MESSAGE: Value =
    Value.arrayFrom(listOf(
        Value.from(Value.Str("message_only")),
        Value.from(Value.Str("additional_action")),
        Value.from(Value.Str("basic_action")),
        Value.from(Value.Str("user_password_expired")),
        Value.from(Value.Str("consent_required")),
        Value.from(Value.Str("bad_token")),
        Value.from(Value.Str("ui_not_allowed")),
        Value.from(Value.Str("interrupted_user")),
    ))

public open class InteractionRequiredAuthError(
    public var timestamp: Value,
    public var traceId: Value,
    public var claims: Value,
    public var errorNo: Value,
    public var name: Value,
    public var superRef: Value,
) {
    public open fun clone(): InteractionRequiredAuthError = InteractionRequiredAuthError(timestamp, traceId, claims, errorNo, name, superRef)

    override fun toString(): String = "InteractionRequiredAuthError(timestamp=$timestamp, traceId=$traceId, claims=$claims, errorNo=$errorNo, name=$name, superRef=$superRef)"

    public open fun constructor(args: List<Value>) {
        val errorCode: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        val errorMessage: Value = getArg(args, 2, Value.Null)
        val subError: Value = getArg(args, 3, Value.Null)
        val timestamp: Value = getArg(args, 4, Value.Null)
        val traceId: Value = getArg(args, 5, Value.Null)
        val claims: Value = getArg(args, 6, Value.Null)
        val errorNo: Value = getArg(args, 7, Value.Null)
        run {
            this.superRef = AuthError.new(listOf(Value.from(errorCode), Value.from(correlationId), Value.from(errorMessage), Value.from(subError)))
            run {
                val sv = getValue(this.superRef, Value.Str("timestamp"))
                if (!isNull(sv)) {
                    this.timestamp = sv
                }
            }
            run {
                val sv1 = getValue(this.superRef, Value.Str("traceId"))
                if (!isNull(sv1)) {
                    this.traceId = sv1
                }
            }
            run {
                val sv2 = getValue(this.superRef, Value.Str("claims"))
                if (!isNull(sv2)) {
                    this.claims = sv2
                }
            }
            run {
                val sv3 = getValue(this.superRef, Value.Str("errorNo"))
                if (!isNull(sv3)) {
                    this.errorNo = sv3
                }
            }
            run {
                val sv4 = getValue(this.superRef, Value.Str("name"))
                if (!isNull(sv4)) {
                    this.name = sv4
                }
            }
        }
        this.timestamp = run {
            val orL = Value.from(timestamp)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.traceId = run {
            val orL1 = Value.from(traceId)
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.claims = run {
            val orL2 = Value.from(claims)
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(Value.Str(""))
            }
        }
        this.name = Value.Str("InteractionRequiredAuthError")
        this.errorNo = errorNo
    }

    public companion object {
        public fun newInstance(args: List<Value>): InteractionRequiredAuthError {
            val instance = InteractionRequiredAuthError(timestamp = Value.Null, traceId = Value.Null, claims = Value.Null, errorNo = Value.Null, name = Value.Null, superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = InteractionRequiredAuthError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "timestamp" -> instance.timestamp.clone()
                        "traceId" -> instance.traceId.clone()
                        "claims" -> instance.claims.clone()
                        "errorNo" -> instance.errorNo.clone()
                        "name" -> instance.name.clone()
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "timestamp" -> {
                            instance.timestamp = v
                        }
                        "traceId" -> {
                            instance.traceId = v
                        }
                        "claims" -> {
                            instance.claims = v
                        }
                        "errorNo" -> {
                            instance.errorNo = v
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
 * * Helper function used to determine if an error thrown by the server requires interaction to resolve
 * * @param errorCode
 * * @param errorString
 * * @param subError
 */
public fun isInteractionRequiredError(errorCode: Value, errorString: Value, subError: Value): Value {
    var isInteractionRequiredErrorCode: Value = run {
        val andL = Value.from(!!isTrue(errorCode))
        if (isTrue(andL)) {
            Value.from(isGreaterThan(indexOf(INTERACTION_REQUIRED_SERVER_ERROR_MESSAGE, errorCode), Value.Int(-1L)))
        } else {
            andL
        }
    }
    var isInteractionRequiredSubError: Value = run {
        val andL1 = Value.from(!!isTrue(subError))
        if (isTrue(andL1)) {
            Value.from(isGreaterThan(indexOf(INTERACTION_REQUIRED_AUTH_SUB_ERROR_MESSAGE, subError), Value.Int(-1L)))
        } else {
            andL1
        }
    }
    var isInteractionRequiredErrorDesc: Value = run {
        val andL2 = Value.from(!!isTrue(errorString))
        if (isTrue(andL2)) {
            Value.from(INTERACTION_REQUIRED_SERVER_ERROR_MESSAGE.some(
                closure@{ irErrorCode: Value ->
                    return@closure Value.from(isGreaterThan(indexOf(errorString, irErrorCode), Value.Int(-1L)))
                },
            ))
        } else {
            andL2
        }
    }
    return Value.from((run {
        val orL = Value.from(isTrue(isInteractionRequiredErrorCode) || isTrue(isInteractionRequiredErrorDesc))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(isInteractionRequiredSubError)
        }
    }))
}

/**
 * * Creates an InteractionRequiredAuthError
 */
public fun createInteractionRequiredAuthError(errorCode: Value, correlationId: Value, errorMessage: Value): Value = Value.from(Value.from(InteractionRequiredAuthError.new(listOf(Value.from(errorCode), Value.from(correlationId), Value.from(errorMessage)))))
