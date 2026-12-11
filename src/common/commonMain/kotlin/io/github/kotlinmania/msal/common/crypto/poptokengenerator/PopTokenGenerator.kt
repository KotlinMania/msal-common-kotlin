// port-lint: source crypto/PopTokenGenerator.rs
package io.github.kotlinmania.msal.common.crypto.poptokengenerator

import io.github.kotlinmania.msal.common.crypto.icrypto.JSON_WEB_TOKEN_ALGORITHMS
import io.github.kotlinmania.msal.common.crypto.joseheader.JoseHeader
import io.github.kotlinmania.msal.common.url.urlstring.UrlString
import io.github.kotlinmania.msal.common.utils.timeutils.nowSeconds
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
 * * See eSTS docs for more info.
 * * - A kid element, with the value containing an RFC 7638-compliant JWK thumbprint that is base64 encoded.
 * * -  xmsKsl element, representing the storage location of the key's secret component on the client device. One of two values:
 * *      - sw: software storage
 * *      - uhw: hardware storage
 */
public typealias ReqCnf = Value

public typealias ReqCnfData = Value

public val KEY_LOCATION: Value =
    run {
        val m143 = Value.mapNew()
        setValue(m143, Value.Str("SW"), Value.from(Value.Str("sw")))
        setValue(m143, Value.Str("UHW"), Value.from(Value.Str("uhw")))
        m143
    }

public val SHR_TOKEN_BINDING_KEY_TYPE: Value = Value.Str("shr")

public val SHR_TOKEN_BINDING_KEY_ALGORITHM: Value = getValue(JSON_WEB_TOKEN_ALGORITHMS, Value.Str("RS256"))

public open class PopTokenGenerator(
    public var cryptoUtils: Value,
    public var tokenBindingKeyManager: Value,
    public var performanceClient: Value,
) {
    public open fun clone(): PopTokenGenerator = PopTokenGenerator(cryptoUtils, tokenBindingKeyManager, performanceClient)

    override fun toString(): String = "PopTokenGenerator(cryptoUtils=$cryptoUtils, tokenBindingKeyManager=$tokenBindingKeyManager, performanceClient=$performanceClient)"

    public open fun constructor(args: List<Value>) {
        val cryptoUtils: Value = getArg(args, 0, Value.Null)
        val tokenBindingKeyManager: Value = getArg(args, 1, Value.Null)
        val performanceClient: Value = getArg(args, 2, Value.Null)
        this.cryptoUtils = cryptoUtils
        this.tokenBindingKeyManager = tokenBindingKeyManager
        this.performanceClient = performanceClient
    }

    /**
     * * Generates the reqCnf validated at the RP in the POP protocol for SHR parameters
     * * and returns an object containing the keyid, the full reqCnf string and the reqCnf string hash
     * * @param request
     * * @returns
     */
    public open fun generateCnf(request: Value, logger: Value): Value {
        val reqCnf: Value = this.generateKid(request.clone())
        val reqCnfString: Value = invokeMethod((this.cryptoUtils), "base64UrlEncode", listOf(Value.from(jsonStringify(reqCnf))))
        return run {
            val m144 = Value.mapNew()
            setValue(m144, Value.Str("kid"), Value.from(getValue(reqCnf, Value.Str("kid"))))
            setValue(m144, Value.Str("reqCnfString"), Value.from(reqCnfString.clone()))
            m144
        }
    }

    /**
     * * Generates keyId for a SHR token request
     * * @param request
     * * @returns
     */
    public open fun generateKid(request: Value): Value {
        var kidThumbprint: Value =
            invokeMethod((this.tokenBindingKeyManager), "provisionTokenBindingKey", listOf(Value.from(run {
                val m145 = Value.mapNew()
                setValue(m145, Value.Str("correlationId"), Value.from(getValue(request, Value.Str("correlationId"))))
                setValue(m145, Value.Str("tokenBindingKeyType"), Value.from(SHR_TOKEN_BINDING_KEY_TYPE.clone()))
                setValue(m145, Value.Str("tokenBindingKeyAlgorithm"), Value.from(SHR_TOKEN_BINDING_KEY_ALGORITHM.clone()))
                m145
            })))
        return run {
            val m146 = Value.mapNew()
            setValue(m146, Value.Str("kid"), Value.from(kidThumbprint.clone()))
            setValue(m146, Value.Str("xms_ksl"), Value.from(getValue(KEY_LOCATION, Value.Str("SW"))))
            m146
        }
    }

    /**
     * * Signs the POP accessToken with the local generated key-pair
     * * @param accessToken
     * * @param request
     * * @returns
     */
    public open fun signPopToken(accessToken: Value, keyId: Value, request: Value): Value = this.signPayload(accessToken.clone(), keyId.clone(), request.clone(), Value.Null)

    /**
     * * Utility function to generate the signed JWT for an accessToken
     * * @param payload
     * * @param kid
     * * @param request
     * * @param claims
     * * @returns
     */
    public open fun signPayload(payload: Value, keyId: Value, request: Value, claims: Value): Value {
        // Deconstruct request to extract SHR parameters
        val objDestr147: Value = request
        val resourceRequestMethod: Value = getValue(objDestr147, Value.Str("resourceRequestMethod"))
        val resourceRequestUri: Value = getValue(objDestr147, Value.Str("resourceRequestUri"))
        val shrClaims: Value = getValue(objDestr147, Value.Str("shrClaims"))
        val shrNonce: Value = getValue(objDestr147, Value.Str("shrNonce"))
        val shrOptions: Value = getValue(objDestr147, Value.Str("shrOptions"))
        var resourceUrlString: Value =
            (if (isTrue(resourceRequestUri)) {
                UrlString.new(listOf(Value.from(resourceRequestUri), Value.from(getValue(request, Value.Str("correlationId")))))
            } else {
                Value.Null
            })
        val resourceUrlComponents: Value = invokeMethod((resourceUrlString), "getUrlComponents", listOf())
        val publicKeyJwk: Value = invokeMethod((this.tokenBindingKeyManager), "getTokenBindingPublicKeyJwk", listOf(Value.from(keyId), Value.from(getValue(request, Value.Str("correlationId")))))
        var encodedKeyIdThumbprint: Value =
            invokeMethod((this.cryptoUtils), "base64UrlEncode", listOf(Value.from(jsonStringify(run {
                val m149 = Value.mapNew()
                setValue(m149, Value.Str("kid"), Value.from(keyId.clone()))
                m149
            }))))
        var shrAlgorithm: Value = run {
            val orL = Value.from(isTrue(getValue(getValue(shrOptions, Value.Str("header")), Value.Str("alg"))) || isTrue(getValue(publicKeyJwk, Value.Str("alg"))))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(SHR_TOKEN_BINDING_KEY_ALGORITHM)
            }
        }
        var shrHeader: Value =
            JoseHeader.getShrHeader(run {
                val m150 = Value.mapNew()
                mergeObject(m150, (getValue(shrOptions, Value.Str("header"))))
                setValue(m150, Value.Str("alg"), Value.from(shrAlgorithm.clone()))
                setValue(m150, Value.Str("kid"), Value.from(encodedKeyIdThumbprint.clone()))
                m150
            }, getValue(request, Value.Str("correlationId")))
        var shrPayload: Value = run {
            val m152 = Value.mapNew()
            setValue(m152, Value.Str("at"), Value.from(payload.clone()))
            setValue(m152, Value.Str("ts"), Value.from(nowSeconds()))
            setValue(m152, Value.Str("m"), Value.from(toUpperCase(resourceRequestMethod)))
            setValue(m152, Value.Str("u"), Value.from(getValue(resourceUrlComponents, Value.Str("HostNameAndPort"))))
            setValue(m152, Value.Str("nonce"), Value.from(run {
                val orL1 = Value.from(shrNonce)
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(invokeMethod((this.cryptoUtils), "createNewGuid", listOf()))
                }
            }))
            setValue(m152, Value.Str("p"), Value.from(getValue(resourceUrlComponents, Value.Str("AbsolutePath"))))
            setValue(m152, Value.Str("q"), Value.from((if (isTrue(getValue(resourceUrlComponents, Value.Str("QueryString")))) {
                Value.arrayFrom(listOf(Value.from(Value.arrayNew()), Value.from(getValue(resourceUrlComponents, Value.Str("QueryString")))))
            } else {
                Value.Null
            })))
            setValue(m152, Value.Str("client_claims"), Value.from(run {
                val orL2 = Value.from(shrClaims)
                if (isTrue(orL2)) {
                    orL2
                } else {
                    Value.from(Value.Null)
                }
            }))
            mergeObject(m152, (claims))
            setValue(m152, Value.Str("cnf"), Value.from(run {
                val m153 = Value.mapNew()
                setValue(m153, Value.Str("jwk"), Value.from(publicKeyJwk.clone()))
                m153
            }))
            m152
        }
        return invokeMethod((this.cryptoUtils), "signTokenBindingJwt", listOf(Value.from(shrHeader), Value.from(shrPayload), Value.from(keyId), Value.from(getValue(request, Value.Str("correlationId")))))
    }

    public companion object {
        public fun newInstance(args: List<Value>): PopTokenGenerator {
            val instance = PopTokenGenerator(cryptoUtils = Value.Null, tokenBindingKeyManager = Value.Null, performanceClient = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = PopTokenGenerator.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "generateCnf" -> Value.from(instance.generateCnf(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "generateKid" -> Value.from(instance.generateKid(getValue(a, Value.Int(0L))))
                        "signPopToken" -> Value.from(instance.signPopToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "signPayload" -> Value.from(instance.signPayload(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "cryptoUtils" -> instance.cryptoUtils.clone()
                        "tokenBindingKeyManager" -> instance.tokenBindingKeyManager.clone()
                        "performanceClient" -> instance.performanceClient.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "cryptoUtils" -> {
                            instance.cryptoUtils = v
                        }
                        "tokenBindingKeyManager" -> {
                            instance.tokenBindingKeyManager = v
                        }
                        "performanceClient" -> {
                            instance.performanceClient = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
