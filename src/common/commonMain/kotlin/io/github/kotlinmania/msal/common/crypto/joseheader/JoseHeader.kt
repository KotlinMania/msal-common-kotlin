// port-lint: source crypto/JoseHeader.rs
package io.github.kotlinmania.msal.common.crypto.joseheader

import io.github.kotlinmania.msal.common.error.joseheadererror.createJoseHeaderError
import io.github.kotlinmania.msal.common.error.joseheadererrorcodes.JOSE_HEADER_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.utils.constants.JSON_WEB_TOKEN_TYPES
import io.github.kotlinmania.msal.common.utils.objectutils.isPlainObject
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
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

public typealias JoseHeaderOptions = Value

public open class JoseHeader(
    public var typ: Value,
    public var alg: Value,
    public var kid: Value,
    public var jwk: Value,
) {
    public open fun clone(): JoseHeader = JoseHeader(typ, alg, kid, jwk)

    override fun toString(): String = "JoseHeader(typ=$typ, alg=$alg, kid=$kid, jwk=$jwk)"

    public open fun constructor(args: List<Value>) {
        val options: Value = getArg(args, 0, Value.Null)
        val correlationId: Value = getArg(args, 1, Value.Null)
        if (
            !when (getValue(options, Value.Str("alg"))) {
                is Value.Str -> true
                else -> false
            } || !isTrue(getValue(options, Value.Str("alg")))
        ) {
            jsThrow(createJoseHeaderError(getValue(JOSE_HEADER_ERROR_CODES_NS, Value.Str("missingAlgError")), correlationId))
        }
        this.typ = getValue(options, Value.Str("typ"))
        this.alg = getValue(options, Value.Str("alg"))
        this.kid = getValue(options, Value.Str("kid"))
        this.jwk = getValue(options, Value.Str("jwk"))
    }

    public companion object {
        public fun newInstance(args: List<Value>): JoseHeader {
            val instance = JoseHeader(typ = Value.Null, alg = Value.Null, kid = Value.Null, jwk = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = JoseHeader.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "typ" -> instance.typ.clone()
                        "alg" -> instance.alg.clone()
                        "kid" -> instance.kid.clone()
                        "jwk" -> instance.jwk.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "typ" -> {
                            instance.typ = v
                        }
                        "alg" -> {
                            instance.alg = v
                        }
                        "kid" -> {
                            instance.kid = v
                        }
                        "jwk" -> {
                            instance.jwk = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }

        /**
         * * Builds SignedHttpRequest formatted JOSE Header from the
         * * JOSE Header options provided or previously set on the object.
         * * Throws if keyId or algorithm aren't provided since they are required for Access Token Binding.
         * * @param shrHeaderOptions
         * * @param correlationId
         * * @returns
         */
        public fun getShrHeader(shrHeaderOptions: Value, correlationId: Value): Value {
            // KeyID is required on the SHR header
            if (!isTrue(getValue(shrHeaderOptions, Value.Str("kid")))) {
                jsThrow(createJoseHeaderError(getValue(JOSE_HEADER_ERROR_CODES_NS, Value.Str("missingKidError")), correlationId))
            }
            // Alg is required on the SHR header
            if (!isTrue(getValue(shrHeaderOptions, Value.Str("alg")))) {
                jsThrow(createJoseHeaderError(getValue(JOSE_HEADER_ERROR_CODES_NS, Value.Str("missingAlgError")), correlationId))
            }
            return Value.from(JoseHeader.new(listOf(Value.from(run {
                val m141 = Value.mapNew()
                setValue(m141, Value.Str("typ"), Value.from(run {
                    val orL = Value.from(getValue(shrHeaderOptions, Value.Str("typ")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(getValue(JSON_WEB_TOKEN_TYPES, Value.Str("Pop")))
                    }
                }))
                setValue(m141, Value.Str("kid"), Value.from(getValue(shrHeaderOptions, Value.Str("kid"))))
                setValue(m141, Value.Str("alg"), Value.from(getValue(shrHeaderOptions, Value.Str("alg"))))
                m141
            }), Value.from(correlationId))))
        }

        /**
         * * Builds a DPoP formatted JOSE Header from the JOSE Header options provided.
         * * Throws if public JWK or algorithm aren't provided since they are required for DPoP.
         * * @param dpopHeaderOptions
         * * @param correlationId
         * * @returns
         */
        public fun getDpopHeader(dpopHeaderOptions: Value, correlationId: Value): Value {
            if (!isTrue(isPlainObject(getValue(dpopHeaderOptions, Value.Str("jwk"))))) {
                jsThrow(createJoseHeaderError(getValue(JOSE_HEADER_ERROR_CODES_NS, Value.Str("missingJwkError")), correlationId))
            }
            if (!isTrue(getValue(dpopHeaderOptions, Value.Str("alg")))) {
                jsThrow(createJoseHeaderError(getValue(JOSE_HEADER_ERROR_CODES_NS, Value.Str("missingAlgError")), correlationId))
            }
            if (isEqual(Value.Int(objectKeys(getValue(dpopHeaderOptions, Value.Str("jwk"))).len().toLong()), Value.Int(0L))) {
                jsThrow(createJoseHeaderError(getValue(JOSE_HEADER_ERROR_CODES_NS, Value.Str("invalidJwkError")), correlationId))
            }
            return Value.from(JoseHeader.new(listOf(Value.from(run {
                val m142 = Value.mapNew()
                setValue(m142, Value.Str("typ"), Value.from(getValue(JSON_WEB_TOKEN_TYPES, Value.Str("Dpop"))))
                setValue(m142, Value.Str("alg"), Value.from(getValue(dpopHeaderOptions, Value.Str("alg"))))
                setValue(m142, Value.Str("jwk"), Value.from(getValue(dpopHeaderOptions, Value.Str("jwk"))))
                m142
            }), Value.from(correlationId))))
        }
    }
}
