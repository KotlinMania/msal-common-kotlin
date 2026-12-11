// port-lint: source crypto/DpopProofGenerator.rs
package io.github.kotlinmania.msal.common.crypto.dpopproofgenerator

import io.github.kotlinmania.msal.common.crypto.dpopnonceutils.validateDpopNonce
import io.github.kotlinmania.msal.common.crypto.icrypto.JSON_WEB_TOKEN_ALGORITHMS
import io.github.kotlinmania.msal.common.crypto.joseheader.JoseHeader
import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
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
 * * RFC 9449 DPoP proof JWT payload claims.
 * * Not exported from any public package entry point.
 * * @internal
 */
public typealias DpopProofClaims = Value

/**
 * * Parameters for building a token-endpoint DPoP proof.
 * * @internal
 */
public typealias DpopTokenProofParams = Value

/**
 * * Parameters for building a resource-endpoint DPoP proof.
 * * @internal
 */
public typealias DpopResourceProofParams = Value

/**
 * * HTTP resource context used by a DPoP-bound request.
 * * @internal
 */
public typealias DpopResourceRequestContext = Value

/**
 * * Resource request context and access token used to generate a DPoP proof.
 * * Exported for use by MSAL Browser and unsupported for direct consumers.
 * * @internal
 */
public typealias GenerateDpopResourceProofParams = Value

public val DPOP_HTM_REGEX: Value = Value.Str("/^[!#\$%&'*+\\-.^_`|~0-9A-Za-z]+\$/")

public val DPOP_TOKEN_BINDING_KEY_TYPE: Value = Value.Str("dpop")

public val DPOP_JWT_HEADER_ALGORITHM: Value = getValue(JSON_WEB_TOKEN_ALGORITHMS, Value.Str("ES256"))

public fun buildProofHeader(publicJwk: Value, correlationId: Value): Value =
    JoseHeader.getDpopHeader(run {
        val m127 = Value.mapNew()
        setValue(m127, Value.Str("alg"), Value.from(DPOP_JWT_HEADER_ALGORITHM.clone()))
        setValue(m127, Value.Str("jwk"), Value.from(publicJwk.clone()))
        m127
    }, correlationId)

public fun normalizeHtm(htm: Value, correlationId: Value): Value {
    if (
        !when (htm) {
            is Value.Str -> true
            else -> false
        } || !isTrue(DPOP_HTM_REGEX.test(htm))
    ) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidDpopHtm")), correlationId))
    }
    return toUpperCase(htm)
}

/**
 * * Normalizes a URL for use as the DPoP htu claim.
 * * Per RFC 9449 §4.2, htu is the target URI without query and fragment components.
 * * WHATWG URL serialization handles RFC 3986 syntax- and scheme-based normalization
 * * such as lowercasing scheme/host and eliding default ports.
 */
public fun normalizeHtu(url: Value, correlationId: Value): Value {
    var parsedUrl: Value = Value.Null
    val tryResult =
        tsTry({
            parsedUrl = Value.urlNew(listOf(Value.from(url)))
        })
    if (tryResult != null) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("urlParseError")), correlationId))
    }
    if (!isTrue(Value.Str("/^https:\\/\\//i").test(url)) || !isEqual(getValue(parsedUrl, Value.Str("protocol")), Value.Str("https:")) || isTrue(getValue(parsedUrl, Value.Str("username"))) || isTrue(getValue(parsedUrl, Value.Str("password")))) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidDpopHtu")), correlationId))
    }
    setValue(parsedUrl, Value.Str("search"), Value.Str(""))
    setValue(parsedUrl, Value.Str("hash"), Value.Str(""))
    return getValue(parsedUrl, Value.Str("href"))
}

/**
 * * Validates and normalizes the HTTP resource context for a DPoP-bound request.
 * * @internal
 */
public fun normalizeDpopResourceRequestContext(context: Value, correlationId: Value): Value {
    var correlationId1 = correlationId
    if (isNull(correlationId1)) {
        correlationId1 = Value.from(Value.Str(""))
    }
    return run {
        val m129 = Value.mapNew()
        setValue(m129, Value.Str("htm"), Value.from(normalizeHtm(getValue(context, Value.Str("htm")), correlationId1)))
        setValue(m129, Value.Str("htu"), Value.from(normalizeHtu(getValue(context, Value.Str("htu")), correlationId1)))
        m129
    }
}

public open class DpopProofGenerator(
    public var cryptoUtils: Value,
    public var tokenBindingKeyManager: Value,
) {
    public open fun clone(): DpopProofGenerator = DpopProofGenerator(cryptoUtils, tokenBindingKeyManager)

    override fun toString(): String = "DpopProofGenerator(cryptoUtils=$cryptoUtils, tokenBindingKeyManager=$tokenBindingKeyManager)"

    public open fun constructor(args: List<Value>) {
        val cryptoUtils: Value = getArg(args, 0, Value.Null)
        val tokenBindingKeyManager: Value = getArg(args, 1, Value.Null)
        this.cryptoUtils = cryptoUtils
        this.tokenBindingKeyManager = tokenBindingKeyManager
    }

    /**
     * * Provisions a fresh DPoP key and returns the RFC 7638 JWK thumbprint used
     * * as `dpopJkt`.
     */
    public open fun generateJkt(correlationId: Value): Value {
        var correlationId1 = correlationId
        if (isNull(correlationId1)) {
            correlationId1 = Value.from(Value.Str(""))
        }
        return invokeMethod((this.tokenBindingKeyManager), "provisionTokenBindingKey", listOf(Value.from(run {
            val m130 = Value.mapNew()
            setValue(m130, Value.Str("tokenBindingKeyType"), Value.from(DPOP_TOKEN_BINDING_KEY_TYPE.clone()))
            setValue(m130, Value.Str("tokenBindingKeyAlgorithm"), Value.from(DPOP_JWT_HEADER_ALGORITHM.clone()))
            setValue(m130, Value.Str("correlationId"), Value.from(correlationId1.clone()))
            m130
        })))
    }

    /**
     * * Builds RFC 9449 claims for a token-endpoint DPoP proof.
     * * - htm is always "POST" because token endpoint requests use HTTP POST (RFC 9449 §5).
     * * - htu is the normalized token endpoint URI (query and fragment stripped).
     * * - jti is a fresh CSPRNG-backed unique identifier for every proof.
     */
    public open fun buildTokenProofClaims(params: Value, correlationId: Value): Value {
        var correlationId1 = correlationId
        if (isNull(correlationId1)) {
            correlationId1 = Value.from(Value.Str(""))
        }
        var claims: Value = run {
            val m131 = Value.mapNew()
            setValue(m131, Value.Str("jti"), Value.from(invokeMethod((this.cryptoUtils), "createNewGuid", listOf())))
            setValue(m131, Value.Str("htm"), Value.from(Value.Str("POST")))
            setValue(m131, Value.Str("htu"), Value.from(normalizeHtu(getValue(params, Value.Str("tokenEndpoint")), correlationId1)))
            setValue(m131, Value.Str("iat"), Value.from(nowSeconds()))
            m131
        }
        if ((getValue(params, Value.Str("nonce")) != Value.Null)) {
            setValue(claims, Value.Str("nonce"), validateDpopNonce(getValue(params, Value.Str("nonce")), correlationId1))
        }
        return claims
    }

    /**
     * * Builds and signs a compact DPoP proof JWT for a token-endpoint request.
     */
    public open fun generateTokenProof(params: Value, keyId: Value, correlationId: Value): Value {
        var correlationId1 = correlationId
        if (isNull(correlationId1)) {
            correlationId1 = Value.from(Value.Str(""))
        }
        return this.generateProof(this.buildTokenProofClaims(params, correlationId1.clone()), keyId, correlationId1.clone())
    }

    /**
     * * Builds RFC 9449 claims for a resource-endpoint DPoP proof.
     * * - htm is uppercased per RFC 9449 §4.2.
     * * - htu is the normalized resource URI (query and fragment stripped).
     * * - ath is the base64url-encoded SHA-256 hash of the ASCII access token.
     * * - jti is a fresh CSPRNG-backed unique identifier for every proof.
     */
    public open fun buildResourceProofClaims(params: Value, correlationId: Value): Value {
        var correlationId1 = correlationId
        if (isNull(correlationId1)) {
            correlationId1 = Value.from(Value.Str(""))
        }
        val resourceContext: Value = normalizeDpopResourceRequestContext(params, correlationId1)
        var claims: Value = run {
            val m132 = Value.mapNew()
            setValue(m132, Value.Str("jti"), Value.from(invokeMethod((this.cryptoUtils), "createNewGuid", listOf())))
            setValue(m132, Value.Str("htm"), Value.from(getValue(resourceContext, Value.Str("htm"))))
            setValue(m132, Value.Str("htu"), Value.from(getValue(resourceContext, Value.Str("htu"))))
            setValue(m132, Value.Str("ath"), Value.from(getValue(params, Value.Str("ath"))))
            setValue(m132, Value.Str("iat"), Value.from(nowSeconds()))
            m132
        }
        if ((getValue(params, Value.Str("nonce")) != Value.Null)) {
            setValue(claims, Value.Str("nonce"), validateDpopNonce(getValue(params, Value.Str("nonce")), correlationId1))
        }
        return claims
    }

    /**
     * * Builds and signs a compact DPoP proof JWT for a resource request.
     */
    public open fun generateResourceProof(params: Value, keyId: Value, correlationId: Value): Value {
        var correlationId1 = correlationId
        if (isNull(correlationId1)) {
            correlationId1 = Value.from(Value.Str(""))
        }
        val objDestr133: Value = params
        val htu: Value = getValue(objDestr133, Value.Str("htu"))
        val htm: Value = getValue(objDestr133, Value.Str("htm"))
        val nonce: Value = getValue(objDestr133, Value.Str("nonce"))
        if (!isTrue(htu) || !isTrue(htm)) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("dpopMissingResourceContext")), correlationId1))
        }
        val ath: Value = invokeMethod((this.cryptoUtils), "hashString", listOf(Value.from(getValue(params, Value.Str("accessToken")))))
        return this.generateProof(this.buildResourceProofClaims(run {
            val m134 = Value.mapNew()
            setValue(m134, Value.Str("htu"), Value.from(htu.clone()))
            setValue(m134, Value.Str("htm"), Value.from(htm.clone()))
            setValue(m134, Value.Str("ath"), Value.from(ath.clone()))
            setValue(m134, Value.Str("nonce"), Value.from(nonce.clone()))
            m134
        }, correlationId1.clone()), keyId, correlationId1.clone())
    }

    public open fun generateProof(claims: Value, keyId: Value, correlationId: Value): Value {
        val publicJwk: Value = invokeMethod((this.tokenBindingKeyManager), "getTokenBindingPublicKeyJwk", listOf(Value.from(keyId), Value.from(correlationId)))
        return invokeMethod((this.cryptoUtils), "signTokenBindingJwt", listOf(Value.from(buildProofHeader(publicJwk, correlationId)), Value.from(claims), Value.from(keyId), Value.from(correlationId)))
    }

    public companion object {
        public fun newInstance(args: List<Value>): DpopProofGenerator {
            val instance = DpopProofGenerator(cryptoUtils = Value.Null, tokenBindingKeyManager = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = DpopProofGenerator.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "generateJkt" -> Value.from(instance.generateJkt(getValue(a, Value.Int(0L))))
                        "buildTokenProofClaims" -> Value.from(instance.buildTokenProofClaims(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "generateTokenProof" -> Value.from(instance.generateTokenProof(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "buildResourceProofClaims" -> Value.from(instance.buildResourceProofClaims(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "generateResourceProof" -> Value.from(instance.generateResourceProof(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "generateProof" -> Value.from(instance.generateProof(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "cryptoUtils" -> instance.cryptoUtils.clone()
                        "tokenBindingKeyManager" -> instance.tokenBindingKeyManager.clone()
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
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
