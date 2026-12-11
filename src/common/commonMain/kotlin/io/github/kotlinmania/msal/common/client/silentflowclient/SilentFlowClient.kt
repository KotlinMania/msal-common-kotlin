// port-lint: source client/SilentFlowClient.rs
package io.github.kotlinmania.msal.common.client.silentflowclient

import io.github.kotlinmania.msal.common.account.authtoken.extractTokenClaims
import io.github.kotlinmania.msal.common.authority.authority.getTenantFromAuthorityString
import io.github.kotlinmania.msal.common.config.clientconfiguration.buildClientConfiguration
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.logger.logger.Logger
import io.github.kotlinmania.msal.common.packagemetadata.NAME
import io.github.kotlinmania.msal.common.packagemetadata.VERSION
import io.github.kotlinmania.msal.common.response.responsehandler.ResponseHandler
import io.github.kotlinmania.msal.common.utils.constants.AUTHENTICATION_SCHEME
import io.github.kotlinmania.msal.common.utils.constants.CACHE_OUTCOME
import io.github.kotlinmania.msal.common.utils.stringutils.StringUtils
import io.github.kotlinmania.msal.common.utils.timeutils.isTokenExpired
import io.github.kotlinmania.msal.common.utils.timeutils.wasClockTurnedBack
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

public open class SilentFlowClient(
    public var logger: Value,
    public var config: Value,
    public var cryptoUtils: Value,
    public var cacheManager: Value,
    public var networkClient: Value,
    public var serverTelemetryManager: Value,
    public var authority: Value,
    public var performanceClient: Value,
) {
    public open fun clone(): SilentFlowClient = SilentFlowClient(logger, config, cryptoUtils, cacheManager, networkClient, serverTelemetryManager, authority, performanceClient)

    override fun toString(): String = "SilentFlowClient(logger=$logger, config=$config, cryptoUtils=$cryptoUtils, cacheManager=$cacheManager, networkClient=$networkClient, serverTelemetryManager=$serverTelemetryManager, authority=$authority, performanceClient=$performanceClient)"

    public open fun constructor(args: List<Value>) {
        val configuration: Value = getArg(args, 0, Value.Null)
        val performanceClient: Value = getArg(args, 1, Value.Null)
        // Set the configuration
        this.config = buildClientConfiguration(configuration)
        // Initialize the logger
        this.logger = Value.from(Logger.new(listOf(Value.from(getValue(this.config, Value.Str("loggerOptions"))), Value.from(NAME), Value.from(VERSION))))
        // Initialize crypto
        this.cryptoUtils = getValue(this.config, Value.Str("cryptoInterface"))
        // Initialize storage interface
        this.cacheManager = getValue(this.config, Value.Str("storageInterface"))
        // Set the network interface
        this.networkClient = getValue(this.config, Value.Str("networkInterface"))
        // Set TelemetryManager
        this.serverTelemetryManager = getValue(this.config, Value.Str("serverTelemetryManager"))
        // set Authority
        this.authority = getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("authority"))
        // set performance telemetry client
        this.performanceClient = performanceClient
    }

    /**
     * * Retrieves token from cache or throws an error if it must be refreshed.
     * * @param request
     */
    public open fun acquireCachedToken(request: Value): Value {
        var lastCacheOutcome: Value = getValue(CACHE_OUTCOME, Value.Str("NOT_APPLICABLE"))
        if (isTrue(getValue(request, Value.Str("forceRefresh"))) || !isTrue(StringUtils.isEmptyObj(getValue(request, Value.Str("claims"))))) {
            // Must refresh due to present forceRefresh flag.
            this.setCacheOutcome(getValue(CACHE_OUTCOME, Value.Str("FORCE_REFRESH_OR_CLAIMS")), getValue(request, Value.Str("correlationId")))
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenRefreshRequired")), getValue(request, Value.Str("correlationId")), Value.Null))
        }
        // We currently do not support silent flow for account === null use cases; This will be revisited for confidential flow usecases
        if (!isTrue(getValue(request, Value.Str("account")))) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("noAccountInSilentRequest")), getValue(request, Value.Str("correlationId")), Value.Null))
        }
        var requestTenantId: Value = run {
            val orL = Value.from(getValue(getValue(request, Value.Str("account")), Value.Str("tenantId")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getTenantFromAuthorityString(getValue(request, Value.Str("authority")), getValue(request, Value.Str("correlationId"))))
            }
        }
        val tokenKeys: Value = invokeMethod((this.cacheManager), "getTokenKeys", listOf())
        val cachedAccessToken: Value = invokeMethod((this.cacheManager), "getAccessToken", listOf(Value.from(getValue(request, Value.Str("account"))), Value.from(request), Value.from(tokenKeys), Value.from(requestTenantId)))
        if (!isTrue(cachedAccessToken)) {
            // must refresh due to non-existent accessToken
            this.setCacheOutcome(getValue(CACHE_OUTCOME, Value.Str("NO_CACHED_ACCESS_TOKEN")), getValue(request, Value.Str("correlationId")))
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenRefreshRequired")), getValue(request, Value.Str("correlationId")), Value.Null))
        } else if (isTrue(wasClockTurnedBack(getValue(cachedAccessToken, Value.Str("cachedAt")))) || isTrue(isTokenExpired(getValue(cachedAccessToken, Value.Str("expiresOn")), getValue(getValue(this.config, Value.Str("systemOptions")), Value.Str("tokenRenewalOffsetSeconds"))))) {
            // must refresh due to the expiresIn value
            this.setCacheOutcome(getValue(CACHE_OUTCOME, Value.Str("CACHED_ACCESS_TOKEN_EXPIRED")), getValue(request, Value.Str("correlationId")))
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenRefreshRequired")), getValue(request, Value.Str("correlationId")), Value.Null))
        } else if (isTrue(getValue(request, Value.Str("resource")))) {
            // cached access token must have a resource that matches the request resource for MCP scenarios
            if (!isEqual(getValue(cachedAccessToken, Value.Str("resource")), getValue(request, Value.Str("resource")))) {
                this.setCacheOutcome(getValue(CACHE_OUTCOME, Value.Str("NO_CACHED_ACCESS_TOKEN")), getValue(request, Value.Str("correlationId")))
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenRefreshRequired")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
        } else if (isTrue(getValue(cachedAccessToken, Value.Str("refreshOn"))) && isTrue(isTokenExpired(getValue(cachedAccessToken, Value.Str("refreshOn")), Value.Int(0L)))) {
            // must refresh (in the background) due to the refreshIn value
            lastCacheOutcome = getValue(CACHE_OUTCOME, Value.Str("PROACTIVELY_REFRESHED"))
        }
        val cachedAccessTokenType: Value = toLowerCase(getValue(cachedAccessToken, Value.Str("tokenType")))
        if (isEqual(cachedAccessTokenType, toLowerCase(getValue(AUTHENTICATION_SCHEME, Value.Str("DPOP"))))) {
            if (!isTrue(getValue(cachedAccessToken, Value.Str("keyId")))) {
                this.logger.info(Value.Str("SilentFlowClient:acquireCachedToken - Cached DPoP access token is missing keyId; refresh required"), getValue(request, Value.Str("correlationId")))
                this.setCacheOutcome(getValue(CACHE_OUTCOME, Value.Str("NO_CACHED_ACCESS_TOKEN")), getValue(request, Value.Str("correlationId")))
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenRefreshRequired")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
            val tryResult =
                tsTry({
                    invokeMethod((getValue(this.config, Value.Str("tokenBindingKeyManager"))), "getTokenBindingPublicKeyJwk", listOf(Value.from(getValue(cachedAccessToken, Value.Str("keyId"))), Value.from(getValue(request, Value.Str("correlationId")))))
                })
            if (tryResult != null) {
                this.logger.info(Value.Str("SilentFlowClient:acquireCachedToken - Local DPoP key was not found for cached access token; refresh required"), getValue(request, Value.Str("correlationId")))
                this.setCacheOutcome(getValue(CACHE_OUTCOME, Value.Str("NO_CACHED_ACCESS_TOKEN")), getValue(request, Value.Str("correlationId")))
                jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenRefreshRequired")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
        }
        var environment: Value = run {
            val orL1 = Value.from(getValue(request, Value.Str("authority")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(invokeMethod((this.authority), "getPreferredCache", listOf()))
            }
        }
        var cacheRecord: Value = run {
            val m109 = Value.mapNew()
            setValue(m109, Value.Str("account"), Value.from(invokeMethod((this.cacheManager), "getAccount", listOf(Value.from(invokeMethod((this.cacheManager), "generateAccountKey", listOf(Value.from(getValue(request, Value.Str("account")))))), Value.from(getValue(request, Value.Str("correlationId")))))))
            setValue(m109, Value.Str("accessToken"), Value.from(cachedAccessToken.clone()))
            setValue(m109, Value.Str("idToken"), Value.from(invokeMethod((this.cacheManager), "getIdToken", listOf(
                Value.from(getValue(request, Value.Str("account"))),
                Value.from(getValue(request, Value.Str("correlationId"))),
                Value.from(tokenKeys),
                Value.from(requestTenantId),
            ))))
            setValue(m109, Value.Str("refreshToken"), Value.from(Value.Null))
            setValue(m109, Value.Str("appMetadata"), Value.from(invokeMethod((this.cacheManager), "readAppMetadataFromCache", listOf(Value.from(environment), Value.from(getValue(request, Value.Str("correlationId")))))))
            m109
        }
        this.setCacheOutcome(lastCacheOutcome.clone(), getValue(request, Value.Str("correlationId")))
        if (isTrue(getValue(this.config, Value.Str("serverTelemetryManager")))) {
            invokeMethod((getValue(this.config, Value.Str("serverTelemetryManager"))), "incrementCacheHits", listOf())
        }
        return Value.arrayFrom(listOf(Value.from(this.generateResultFromCacheRecord(cacheRecord.clone(), request.clone())), Value.from(lastCacheOutcome)))
    }

    public open fun setCacheOutcome(cacheOutcome: Value, correlationId: Value) {
        invokeMethod((this.serverTelemetryManager), "setCacheOutcome", listOf(Value.from(cacheOutcome)))
        this.performanceClient.addFields(run {
            val m110 = Value.mapNew()
            setValue(m110, Value.Str("cacheOutcome"), Value.from(cacheOutcome.clone()))
            m110
        }, correlationId)
        if (!isEqual(cacheOutcome, getValue(CACHE_OUTCOME, Value.Str("NOT_APPLICABLE")))) {
            this.logger.info(Value.strFrom(RustAllocString.from("Token refresh is required due to cache outcome: '$cacheOutcome'")), correlationId)
        }
    }

    /**
     * * Helper function to build response object from the CacheRecord
     * * @param cacheRecord
     */
    public open fun generateResultFromCacheRecord(cacheRecord: Value, request: Value): Value {
        var idTokenClaims: Value = Value.Null
        if (isTrue(getValue(cacheRecord, Value.Str("idToken")))) {
            idTokenClaims = extractTokenClaims(getValue(getValue(cacheRecord, Value.Str("idToken")), Value.Str("secret")), getValue(getValue(this.config, Value.Str("cryptoInterface")), Value.Str("base64Decode")), getValue(request, Value.Str("correlationId")))
        }
        return ResponseHandler.generateAuthenticationResult(this.cryptoUtils, this.authority, cacheRecord, Value.Bool(true), request, this.performanceClient, run {
            val m112 = Value.mapNew()
            setValue(m112, Value.Str("idTokenClaims"), Value.from(idTokenClaims.clone()))
            setValue(m112, Value.Str("tokenBindingKeyManager"), Value.from(getValue(this.config, Value.Str("tokenBindingKeyManager"))))
            setValue(m112, Value.Str("dpopNonceProvider"), Value.from(getValue(this.config, Value.Str("dpopNonceProvider"))))
            m112
        })
    }

    public companion object {
        public fun newInstance(args: List<Value>): SilentFlowClient {
            val instance = SilentFlowClient(logger = Value.Null, config = Value.Null, cryptoUtils = Value.Null, cacheManager = Value.Null, networkClient = Value.Null, serverTelemetryManager = Value.Null, authority = Value.Null, performanceClient = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = SilentFlowClient.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "acquireCachedToken" -> Value.from(instance.acquireCachedToken(getValue(a, Value.Int(0L))))
                        "setCacheOutcome" -> {
                            instance.setCacheOutcome(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        "generateResultFromCacheRecord" -> Value.from(instance.generateResultFromCacheRecord(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "logger" -> instance.logger.clone()
                        "config" -> instance.config.clone()
                        "cryptoUtils" -> instance.cryptoUtils.clone()
                        "cacheManager" -> instance.cacheManager.clone()
                        "networkClient" -> instance.networkClient.clone()
                        "serverTelemetryManager" -> instance.serverTelemetryManager.clone()
                        "authority" -> instance.authority.clone()
                        "performanceClient" -> instance.performanceClient.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "logger" -> {
                            instance.logger = v
                        }
                        "config" -> {
                            instance.config = v
                        }
                        "cryptoUtils" -> {
                            instance.cryptoUtils = v
                        }
                        "cacheManager" -> {
                            instance.cacheManager = v
                        }
                        "networkClient" -> {
                            instance.networkClient = v
                        }
                        "serverTelemetryManager" -> {
                            instance.serverTelemetryManager = v
                        }
                        "authority" -> {
                            instance.authority = v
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
