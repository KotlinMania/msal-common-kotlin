// port-lint: source client/RefreshTokenClient.rs
package io.github.kotlinmania.msal.common.client.refreshtokenclient

import io.github.kotlinmania.msal.common.account.ccscredential.CCS_CREDENTIAL_TYPE
import io.github.kotlinmania.msal.common.account.clientinfo.buildClientInfoFromHomeAccountId
import io.github.kotlinmania.msal.common.config.clientconfiguration.buildClientConfiguration
import io.github.kotlinmania.msal.common.config.clientconfiguration.isOidcProtocolMode
import io.github.kotlinmania.msal.common.constants.aadserverparamkeys.AAD_SERVER_PARAM_KEYS_NS
import io.github.kotlinmania.msal.common.crypto.dpopproofgenerator.DpopProofGenerator
import io.github.kotlinmania.msal.common.crypto.poptokengenerator.PopTokenGenerator
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.interactionrequiredautherror.InteractionRequiredAuthError
import io.github.kotlinmania.msal.common.error.interactionrequiredautherror.createInteractionRequiredAuthError
import io.github.kotlinmania.msal.common.error.interactionrequiredautherrorcodes.INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.servererror.ServerError
import io.github.kotlinmania.msal.common.logger.logger.Logger
import io.github.kotlinmania.msal.common.network.requestthumbprint.getRequestThumbprint
import io.github.kotlinmania.msal.common.packagemetadata.NAME
import io.github.kotlinmania.msal.common.packagemetadata.VERSION
import io.github.kotlinmania.msal.common.protocol.token.addDpopTokenProofHeader
import io.github.kotlinmania.msal.common.protocol.token.createTokenQueryParameters
import io.github.kotlinmania.msal.common.protocol.token.createTokenRequestHeaders
import io.github.kotlinmania.msal.common.protocol.token.executePostToTokenEndpoint
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addApplicationTelemetry
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addAttributeTokens
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addBrokerParameters
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCcsOid
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCcsUpn
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClaims
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientAssertion
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientAssertionType
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientId
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientInfo
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientSecret
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addExtraParameters
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addGrantType
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addLibraryInfo
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addPopToken
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addRedirectUri
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addRefreshToken
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addResource
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addScopes
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addServerTelemetry
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addSshJwk
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addThrottling
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.instrumentBrokerParams
import io.github.kotlinmania.msal.common.response.responsehandler.ResponseHandler
import io.github.kotlinmania.msal.common.url.urlstring.UrlString
import io.github.kotlinmania.msal.common.utils.clientassertionutils.getClientAssertion
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
import io.github.kotlinmania.msal.common.utils.timeutils.isTokenExpired
import io.github.kotlinmania.msal.common.utils.timeutils.nowSeconds
import io.github.kotlinmania.msal.common.utils.urlutils.mapToQueryString
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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

public val DEFAULT_REFRESH_TOKEN_EXPIRATION_OFFSET_SECONDS: Value = Value.Int(300L)

// 5 Minutes
public open class RefreshTokenClient(
    public var logger: Value,
    public var config: Value,
    public var cryptoUtils: Value,
    public var cacheManager: Value,
    public var networkClient: Value,
    public var serverTelemetryManager: Value,
    public var authority: Value,
    public var performanceClient: Value,
) {
    public open fun clone(): RefreshTokenClient = RefreshTokenClient(logger, config, cryptoUtils, cacheManager, networkClient, serverTelemetryManager, authority, performanceClient)

    override fun toString(): String = "RefreshTokenClient(logger=$logger, config=$config, cryptoUtils=$cryptoUtils, cacheManager=$cacheManager, networkClient=$networkClient, serverTelemetryManager=$serverTelemetryManager, authority=$authority, performanceClient=$performanceClient)"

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

    public open fun acquireToken(request: Value, apiId: Value): Value {
        val reqTimestamp: Value = nowSeconds()
        val response: Value = this.executeTokenRequest(request.clone(), this.authority)
        // Retrieve requestId from response headers
        val requestId: Value = getValue(getValue(response, Value.Str("headers")), getValue(getValue(CONSTANTS_NS, Value.Str("HeaderNames")), Value.Str("X_MS_REQUEST_ID")))
        var responseHandler =
            ResponseHandler.new(listOf(
                Value.from(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId"))),
                Value.from(this.cacheManager),
                Value.from(this.cryptoUtils),
                Value.from(this.logger),
                Value.from(this.performanceClient),
                Value.from(getValue(this.config, Value.Str("serializableCache"))),
                Value.from(getValue(this.config, Value.Str("persistencePlugin"))),
                Value.from(getValue(this.config, Value.Str("tokenBindingKeyManager"))),
                Value.from(getValue(this.config, Value.Str("dpopNonceProvider"))),
            ))
        invokeMethod((responseHandler), "validateTokenResponse", listOf(Value.from(getValue(response, Value.Str("body"))), Value.from(getValue(request, Value.Str("correlationId")))))
        return invokeMethod((responseHandler), "handleServerTokenResponse", listOf(
            Value.from(getValue(response, Value.Str("body"))),
            Value.from(this.authority),
            Value.from(reqTimestamp),
            Value.from(request),
            Value.from(apiId),
            Value.from(Value.Null),
            Value.from(Value.Null),
            Value.from(Value.Bool(true)),
            Value.from(getValue(request, Value.Str("forceCache"))),
            Value.from(requestId),
            Value.from(Value.Null),
        ))
    }

    /**
     * * Gets cached refresh token and attaches to request, then calls acquireToken API
     * * @param request
     */
    public open fun acquireTokenByRefreshToken(request: Value, apiId: Value): Value {
        // Cannot renew token if no request object is given.
        if (!isTrue(request)) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("tokenRequestEmpty")), Value.Str("")))
        }
        // We currently do not support silent flow for account === null use cases; This will be revisited for confidential flow usecases
        if (!isTrue(getValue(request, Value.Str("account")))) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("noAccountInSilentRequest")), getValue(request, Value.Str("correlationId")), Value.Null))
        }
        // try checking if FOCI is enabled for the given application
        val isFOCI: Value = invokeMethod((this.cacheManager), "isAppMetadataFOCI", listOf(Value.from(getValue(getValue(request, Value.Str("account")), Value.Str("environment"))), Value.from(getValue(request, Value.Str("correlationId")))))
        // if the app is part of the family, retrive a Family refresh token if present and make a refreshTokenRequest
        if (isTrue(isFOCI)) {
            var tryRet11: Value = Value.Null
            var tryDidRet11: Boolean = false
            val tryResult =
                tsTry(closure@{
                    tryRet11 = Value.from(this.acquireTokenWithCachedRefreshToken(request.clone(), Value.Bool(true), apiId.clone()))
                    tryDidRet11 = true
                    return@closure Value.Null
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val e: Value = tryErr.clone()
                var noFamilyRTInCache: Value = run {
                    val andL = Value.from(isInstance(e, InteractionRequiredAuthError))
                    if (isTrue(andL)) {
                        Value.from(isEqual(getValue(e, Value.Str("errorCode")), getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("noTokensFound"))))
                    } else {
                        andL
                    }
                }
                var clientMismatchErrorWithFamilyRT: Value = run {
                    val andL1 = Value.from(isTrue(isInstance(e, ServerError)) && isEqual(getValue(e, Value.Str("errorCode")), getValue(CONSTANTS_NS, Value.Str("INVALID_GRANT_ERROR"))))
                    if (isTrue(andL1)) {
                        Value.from(isEqual(getValue(e, Value.Str("subError")), getValue(CONSTANTS_NS, Value.Str("CLIENT_MISMATCH_ERROR"))))
                    } else {
                        andL1
                    }
                }
                // if family Refresh Token (FRT) cache acquisition fails or if clientMismatch error is seen with FRT, reattempt with application Refresh Token (ART)
                if (isTrue(noFamilyRTInCache) || isTrue(clientMismatchErrorWithFamilyRT)) {
                    return this.acquireTokenWithCachedRefreshToken(request.clone(), Value.Bool(false), apiId.clone())
                } else {
                    jsThrow(e)
                }
            }
            if (tryDidRet11) {
                return tryRet11
            }
        }
        return this.acquireTokenWithCachedRefreshToken(request.clone(), Value.Bool(false), apiId.clone())
    }

    /**
     * * makes a network call to acquire tokens by exchanging RefreshToken available in userCache; throws if refresh token is not cached
     * * @param request
     */
    public open fun acquireTokenWithCachedRefreshToken(request: Value, foci: Value, apiId: Value): Value {
        // fetches family RT or application RT based on FOCI value
        val refreshToken: Value = invokeMethod((this.cacheManager), "getRefreshToken", listOf(Value.from(getValue(request, Value.Str("account"))), Value.from(foci), Value.from(getValue(request, Value.Str("correlationId"))), Value.from(Value.Null)))
        if (!isTrue(refreshToken)) {
            jsThrow(createInteractionRequiredAuthError(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("noTokensFound")), getValue(request, Value.Str("correlationId")), Value.Null))
        }
        if (isTrue(getValue(refreshToken, Value.Str("expiresOn")))) {
            var offset: Value = run {
                val orL = Value.from(getValue(request, Value.Str("refreshTokenExpirationOffsetSeconds")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(DEFAULT_REFRESH_TOKEN_EXPIRATION_OFFSET_SECONDS)
                }
            }
            this.performanceClient.addFields(run {
                val m102 = Value.mapNew()
                setValue(m102, Value.Str("cacheRtExpiresOnSeconds"), Value.from(toJsNumber(getValue(refreshToken, Value.Str("expiresOn")))))
                setValue(m102, Value.Str("rtOffsetSeconds"), Value.from(offset.clone()))
                m102
            }, getValue(request, Value.Str("correlationId")))
            if (isTrue(isTokenExpired(getValue(refreshToken, Value.Str("expiresOn")), offset))) {
                jsThrow(createInteractionRequiredAuthError(getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("refreshTokenExpired")), getValue(request, Value.Str("correlationId")), Value.Null))
            }
        }
        // attach cached RT size to the current measurement
        var refreshTokenRequest: Value = run {
            val m104 = Value.mapNew()
            mergeObject(m104, (request))
            setValue(m104, Value.Str("refreshToken"), Value.from(getValue(refreshToken, Value.Str("secret"))))
            setValue(m104, Value.Str("authenticationScheme"), Value.from(run {
                val orL1 = Value.from(getValue(request, Value.Str("authenticationScheme")))
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("BEARER")))
                }
            }))
            setValue(m104, Value.Str("ccsCredential"), Value.from(run {
                val m105 = Value.mapNew()
                setValue(m105, Value.Str("credential"), Value.from(getValue(getValue(request, Value.Str("account")), Value.Str("homeAccountId"))))
                setValue(m105, Value.Str("type"), Value.from(getValue(CCS_CREDENTIAL_TYPE, Value.Str("HOME_ACCOUNT_ID"))))
                m105
            }))
            m104
        }
        if (isEqual(getValue(refreshTokenRequest, Value.Str("authenticationScheme")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("DPOP"))) && !isTrue(getValue(refreshTokenRequest, Value.Str("dpopJkt")))) {
            val dpopProofGenerator = DpopProofGenerator.new(listOf(Value.from(this.cryptoUtils), Value.from(getValue(this.config, Value.Str("tokenBindingKeyManager")))))
            setValue(refreshTokenRequest, Value.Str("dpopJkt"), invokeMethod((dpopProofGenerator), "generateJkt", listOf(Value.from(getValue(request, Value.Str("correlationId"))))))
        }
        var tryRet12: Value = Value.Null
        var tryDidRet12: Boolean = false
        val tryResult =
            tsTry(closure1@{
                tryRet12 = Value.from(this.acquireToken(refreshTokenRequest.clone(), apiId.clone()))
                tryDidRet12 = true
                return@closure1 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            if (isTrue(isInstance(e, InteractionRequiredAuthError))) {
                if (isEqual(getValue(e, Value.Str("subError")), getValue(INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS, Value.Str("badToken")))) {
                    // Remove bad refresh token from cache
                    this.logger.verbose(Value.Str("acquireTokenWithRefreshToken: bad refresh token, removing from cache"), getValue(request, Value.Str("correlationId")))
                    val badRefreshTokenKey: Value = invokeMethod((this.cacheManager), "generateCredentialKey", listOf(Value.from(refreshToken)))
                    invokeMethod((this.cacheManager), "removeRefreshToken", listOf(Value.from(badRefreshTokenKey), Value.from(getValue(request, Value.Str("correlationId")))))
                }
            }
            jsThrow(e)
        }
        if (tryDidRet12) {
            return tryRet12
        }
        return Value.Null
    }

    /**
     * * Constructs the network message and makes a NW call to the underlying secure token service
     * * @param request
     * * @param authority
     */
    public open fun executeTokenRequest(request: Value, authority: Value): Value {
        val queryParametersString: Value = createTokenQueryParameters(request, getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("redirectUri")), this.performanceClient)
        val endpoint: Value = UrlString.appendQueryString(getValueK(authority, "tokenEndpoint"), queryParametersString)
        val requestBody: Value = this.createTokenRequestBody(request.clone())
        val headers: Value = createTokenRequestHeaders(this.logger, getValue(getValue(this.config, Value.Str("systemOptions")), Value.Str("preventCorsPreflight")), getValue(request, Value.Str("ccsCredential")))
        addDpopTokenProofHeader(headers, request, endpoint, this.cryptoUtils, getValue(this.config, Value.Str("tokenBindingKeyManager")))
        val thumbprint: Value = getRequestThumbprint(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), request, Value.Null)
        return executePostToTokenEndpoint(endpoint, requestBody, headers, thumbprint, getValue(request, Value.Str("correlationId")), this.cacheManager, this.networkClient, this.logger, this.performanceClient, this.serverTelemetryManager)
    }

    /**
     * * Helper function to create the token request body
     * * @param request
     */
    public open fun createTokenRequestBody(request: Value): Value {
        val parameters = Value.mapNew()
        addClientId(parameters, run {
            val orL1 = Value.from(isTrue(getValue(request, Value.Str("embeddedClientId"))) || isTrue(getValue(getValue(request, Value.Str("extraParameters")), getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_ID")))))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")))
            }
        })
        if (isTrue(getValue(request, Value.Str("redirectUri")))) {
            addRedirectUri(parameters, getValue(request, Value.Str("redirectUri")))
        }
        addScopes(parameters, getValue(request, Value.Str("scopes")), getValue(request, Value.Str("correlationId")), Value.Bool(true), getValue(getValue(getValue(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("authority")), Value.Str("options")), Value.Str("OIDCOptions")), Value.Str("defaultScopes")))
        addResource(parameters, getValue(request, Value.Str("resource")))
        addGrantType(parameters, getValue(getValue(CONSTANTS_NS, Value.Str("GrantType")), Value.Str("REFRESH_TOKEN_GRANT")))
        addClientInfo(parameters)
        addLibraryInfo(parameters, getValue(this.config, Value.Str("libraryInfo")))
        addApplicationTelemetry(parameters, getValue(getValue(this.config, Value.Str("telemetry")), Value.Str("application")))
        addThrottling(parameters)
        if (isTrue(this.serverTelemetryManager) && !isTrue(isOidcProtocolMode(this.config))) {
            addServerTelemetry(parameters, this.serverTelemetryManager)
        }
        addRefreshToken(parameters, getValue(request, Value.Str("refreshToken")))
        if (isTrue(getValue(request, Value.Str("attributeTokens")))) {
            addAttributeTokens(parameters, getValue(request, Value.Str("attributeTokens")))
        }
        this.performanceClient.addFields(run {
            val m106 = Value.mapNew()
            setValue(m106, Value.Str("hasAttributeTokens"), Value.from(!!isTrue(Value.Int(getValue(request, Value.Str("attributeTokens")).len().toLong()))))
            m106
        }, getValue(request, Value.Str("correlationId")))
        if (isTrue(getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientSecret")))) {
            addClientSecret(parameters, getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientSecret")))
        }
        if (isTrue(getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientAssertion")))) {
            val clientAssertion: Value = getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientAssertion"))
            addClientAssertion(parameters, getClientAssertion(getValue(clientAssertion, Value.Str("assertion")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), getValue(request, Value.Str("resourceRequestUri")), Value.Null))
            addClientAssertionType(parameters, getValue(clientAssertion, Value.Str("assertionType")))
        }
        if (isEqual(getValue(request, Value.Str("authenticationScheme")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("POP")))) {
            val popTokenGenerator = PopTokenGenerator.new(listOf(Value.from(this.cryptoUtils), Value.from(getValue(this.config, Value.Str("tokenBindingKeyManager"))), Value.from(this.performanceClient)))
            var reqCnfData: Value = Value.Null
            if (!isTrue(getValue(request, Value.Str("popKid")))) {
                val generatedReqCnfData: Value = invokeMethod((popTokenGenerator), "generateCnf", listOf(Value.from(request), Value.from(this.logger)))
                reqCnfData = getValue(generatedReqCnfData, Value.Str("reqCnfString"))
            } else {
                reqCnfData = invokeMethod((this.cryptoUtils), "encodeKid", listOf(Value.from(getValue(request, Value.Str("popKid")))))
            }
            // SPA PoP requires full Base64Url encoded reqCnf string (unhashed)
            addPopToken(parameters, reqCnfData)
        } else if (isEqual(getValue(request, Value.Str("authenticationScheme")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("SSH")))) {
            if (isTrue(getValue(request, Value.Str("sshJwk")))) {
                addSshJwk(parameters, getValue(request, Value.Str("sshJwk")))
            } else {
                jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("missingSshJwk")), getValue(request, Value.Str("correlationId"))))
            }
        }
        if (isTrue(getValue(getValue(this.config, Value.Str("systemOptions")), Value.Str("preventCorsPreflight"))) && isTrue(getValue(request, Value.Str("ccsCredential")))) {
            run {
                val matchVal = (getValue(getValue(request, Value.Str("ccsCredential")), Value.Str("type")))
                when {
                    matchVal == (getValue(CCS_CREDENTIAL_TYPE, Value.Str("HOME_ACCOUNT_ID"))) -> {
                        val tryResult =
                            tsTry({
                                var clientInfo: Value = buildClientInfoFromHomeAccountId(getValue(getValue(request, Value.Str("ccsCredential")), Value.Str("credential")))
                                addCcsOid(parameters, clientInfo)
                            })
                        if (tryResult != null) {
                            val tryErr = tryResult
                            val e: Value = tryErr.clone()
                            this.logger.verbose(Value.strFrom(RustAllocString.from("Could not parse home account ID for CCS Header: '$e'")), getValue(request, Value.Str("correlationId")))
                        }
                    }
                    matchVal == (getValue(CCS_CREDENTIAL_TYPE, Value.Str("UPN"))) -> {
                        addCcsUpn(parameters, getValue(getValue(request, Value.Str("ccsCredential")), Value.Str("credential")))
                    }
                    else -> {}
                }
            }
        }
        if (isTrue(getValue(request, Value.Str("embeddedClientId")))) {
            addBrokerParameters(parameters, getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("redirectUri")))
        }
        if (isTrue(getValue(request, Value.Str("extraParameters")))) {
            addExtraParameters(parameters, run {
                val m1081 = Value.mapNew()
                mergeObject(m1081, (getValue(request, Value.Str("extraParameters"))))
                m1081
            })
        }
        instrumentBrokerParams(parameters, getValue(request, Value.Str("correlationId")), this.performanceClient)
        addClaims(parameters, getValue(request, Value.Str("correlationId")), getValue(request, Value.Str("claims")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientCapabilities")), getValue(request, Value.Str("skipBrokerClaims")), Value.Null)
        return mapToQueryString(parameters)
    }

    public companion object {
        public fun newInstance(args: List<Value>): RefreshTokenClient {
            val instance = RefreshTokenClient(logger = Value.Null, config = Value.Null, cryptoUtils = Value.Null, cacheManager = Value.Null, networkClient = Value.Null, serverTelemetryManager = Value.Null, authority = Value.Null, performanceClient = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = RefreshTokenClient.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "acquireToken" -> Value.from(instance.acquireToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "acquireTokenByRefreshToken" -> Value.from(instance.acquireTokenByRefreshToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "acquireTokenWithCachedRefreshToken" -> Value.from(instance.acquireTokenWithCachedRefreshToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "executeTokenRequest" -> Value.from(instance.executeTokenRequest(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "createTokenRequestBody" -> Value.from(instance.createTokenRequestBody(getValue(a, Value.Int(0L))))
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
