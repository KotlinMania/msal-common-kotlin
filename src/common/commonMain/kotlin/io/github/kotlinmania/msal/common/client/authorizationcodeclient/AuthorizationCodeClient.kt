// port-lint: source client/AuthorizationCodeClient.rs
package io.github.kotlinmania.msal.common.client.authorizationcodeclient

import io.github.kotlinmania.msal.common.account.ccscredential.CCS_CREDENTIAL_TYPE
import io.github.kotlinmania.msal.common.account.clientinfo.buildClientInfo
import io.github.kotlinmania.msal.common.account.clientinfo.buildClientInfoFromHomeAccountId
import io.github.kotlinmania.msal.common.authority.authorityfactory.createDiscoveredInstance
import io.github.kotlinmania.msal.common.config.clientconfiguration.buildClientConfiguration
import io.github.kotlinmania.msal.common.config.clientconfiguration.isOidcProtocolMode
import io.github.kotlinmania.msal.common.constants.aadserverparamkeys.AAD_SERVER_PARAM_KEYS_NS
import io.github.kotlinmania.msal.common.crypto.poptokengenerator.PopTokenGenerator
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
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
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addAuthorizationCode
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addBrokerParameters
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCcsOid
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCcsUpn
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClaims
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientAssertion
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientAssertionType
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientId
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientInfo
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientSecret
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCodeVerifier
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCorrelationId
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addExtraParameters
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addGrantType
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addIdTokenHint
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addInstanceAware
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addLibraryInfo
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addLogoutHint
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addPopToken
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addPopupOriginCheckDone
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addPostLogoutRedirectUri
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addRedirectUri
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addResource
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addScopes
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addServerTelemetry
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addSshJwk
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addState
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addThrottling
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.instrumentBrokerParams
import io.github.kotlinmania.msal.common.response.responsehandler.ResponseHandler
import io.github.kotlinmania.msal.common.url.urlstring.UrlString
import io.github.kotlinmania.msal.common.utils.clientassertionutils.getClientAssertion
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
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

public open class AuthorizationCodeClient(
    public var includeRedirectUri: Value,
    public var oidcDefaultScopes: Value,
    public var logger: Value,
    public var config: Value,
    public var cryptoUtils: Value,
    public var cacheManager: Value,
    public var networkClient: Value,
    public var serverTelemetryManager: Value,
    public var authority: Value,
    public var performanceClient: Value,
) {
    public open fun clone(): AuthorizationCodeClient = AuthorizationCodeClient(includeRedirectUri, oidcDefaultScopes, logger, config, cryptoUtils, cacheManager, networkClient, serverTelemetryManager, authority, performanceClient)

    override fun toString(): String = "AuthorizationCodeClient(includeRedirectUri=$includeRedirectUri, oidcDefaultScopes=$oidcDefaultScopes, logger=$logger, config=$config, cryptoUtils=$cryptoUtils, cacheManager=$cacheManager, networkClient=$networkClient, serverTelemetryManager=$serverTelemetryManager, authority=$authority, performanceClient=$performanceClient)"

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
        this.oidcDefaultScopes = getValue(getValue(getValue(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("authority")), Value.Str("options")), Value.Str("OIDCOptions")), Value.Str("defaultScopes"))
    }

    /**
     * * API to acquire a token in exchange of authorization_code` acquired by the user in the first leg of the
     * * authorizationCodeGrant
     * * @param request
     */
    public open fun acquireToken(request: Value, apiId: Value, authCodePayload: Value): Value {
        if (!isTrue(getValue(request, Value.Str("code")))) {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("requestCannotBeMade")), getValue(request, Value.Str("correlationId")), Value.Null))
        }
        // Check for new cloud instance
        if (isEqual(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("instanceAware")), Value.Bool(true)) && isTrue(getValue(authCodePayload, Value.Str("cloud_instance_host_name")))) {
            this.updateTokenEndpointAuthority(getValue(authCodePayload, Value.Str("cloud_instance_host_name")), getValue(request, Value.Str("correlationId")))
        }
        val reqTimestamp: Value = nowSeconds()
        val response: Value = this.executeTokenRequest(this.authority, request.clone(), this.serverTelemetryManager)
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
        // Validate response. This function throws a server error if an error is returned by the server.
        invokeMethod((responseHandler), "validateTokenResponse", listOf(Value.from(getValue(response, Value.Str("body"))), Value.from(getValue(request, Value.Str("correlationId")))))
        return invokeMethod((responseHandler), "handleServerTokenResponse", listOf(
            Value.from(getValue(response, Value.Str("body"))),
            Value.from(this.authority),
            Value.from(reqTimestamp),
            Value.from(request),
            Value.from(apiId),
            Value.from(authCodePayload),
            Value.from(Value.Null),
            Value.from(Value.Null),
            Value.from(Value.Null),
            Value.from(requestId),
            Value.from(Value.Null),
        ))
    }

    /**
     * * Used to log out the current user, and redirect the user to the postLogoutRedirectUri.
     * * Default behaviour is to redirect the user to `window.location.href`.
     * * @param authorityUri
     */
    public open fun getLogoutUri(logoutRequest: Value): Value {
        // Throw error if logoutRequest is null/undefined
        if (!isTrue(logoutRequest)) {
            jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("logoutRequestEmpty")), Value.Str("")))
        }
        val queryString: Value = this.createLogoutUrlQueryString(logoutRequest)
        return UrlString.appendQueryString(getValue(this.authority, Value.Str("endSessionEndpoint")), queryString)
    }

    /**
     * * Executes POST request to token endpoint
     * * @param authority
     * * @param request
     */
    public open fun executeTokenRequest(authority: Value, request: Value, serverTelemetryManager: Value): Value {
        val queryParametersString: Value = createTokenQueryParameters(request, getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("redirectUri")), this.performanceClient)
        val endpoint: Value = UrlString.appendQueryString(getValueK(authority, "tokenEndpoint"), queryParametersString)
        val requestBody: Value = this.createTokenRequestBody(request.clone())
        var ccsCredential: Value = Value.Null
        if (isTrue(getValue(request, Value.Str("clientInfo")))) {
            val tryResult =
                tsTry({
                    var clientInfo: Value = buildClientInfo(getValue(request, Value.Str("clientInfo")), getValue(this.cryptoUtils, Value.Str("base64Decode")))
                    ccsCredential = run {
                        val m95 = Value.mapNew()
                        setValue(m95, Value.Str("credential"), Value.from(Value.strFrom(RustAllocString.from((getValue(clientInfo, Value.Str("uid"))).toString() + (getValue(CONSTANTS_NS, Value.Str("CLIENT_INFO_SEPARATOR"))) + (getValue(clientInfo, Value.Str("utid")))))))
                        setValue(m95, Value.Str("type"), Value.from(getValue(CCS_CREDENTIAL_TYPE, Value.Str("HOME_ACCOUNT_ID"))))
                        m95
                    }
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val e: Value = tryErr.clone()
                this.logger.verbose(Value.strFrom(RustAllocString.from("Could not parse client info for CCS Header: '$e'")), getValue(request, Value.Str("correlationId")))
            }
        }
        var headers: Value =
            createTokenRequestHeaders(this.logger, getValue(getValue(this.config, Value.Str("systemOptions")), Value.Str("preventCorsPreflight")), run {
                val orL = Value.from(ccsCredential)
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(getValue(request, Value.Str("ccsCredential")))
                }
            })
        addDpopTokenProofHeader(headers, request, endpoint, this.cryptoUtils, getValue(this.config, Value.Str("tokenBindingKeyManager")))
        val thumbprint: Value = getRequestThumbprint(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), request, Value.Null)
        return executePostToTokenEndpoint(endpoint, requestBody, headers, thumbprint, getValue(request, Value.Str("correlationId")), this.cacheManager, this.networkClient, this.logger, this.performanceClient, serverTelemetryManager)
    }

    /**
     * * Generates a map for all the params to be sent to the service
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
        //
        // For hybrid spa flow, there will be a code but no verifier
        // In this scenario, don't include redirect uri as auth code will not be bound to redirect URI
        //
        if (!isTrue(this.includeRedirectUri)) {
            // Just validate
            if (!isTrue(getValue(request, Value.Str("redirectUri")))) {
                jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("redirectUriEmpty")), getValue(request, Value.Str("correlationId"))))
            }
        } else {
            // Validate and include redirect uri
            addRedirectUri(parameters, getValue(request, Value.Str("redirectUri")))
        }
        // Add scope array, parameter builder will add default scopes and dedupe
        addScopes(parameters, getValue(request, Value.Str("scopes")), getValue(request, Value.Str("correlationId")), Value.Bool(true), this.oidcDefaultScopes)
        addResource(parameters, getValue(request, Value.Str("resource")))
        if (isTrue(getValue(request, Value.Str("attributeTokens")))) {
            addAttributeTokens(parameters, getValue(request, Value.Str("attributeTokens")))
        }
        this.performanceClient.addFields(run {
            val m96 = Value.mapNew()
            setValue(m96, Value.Str("hasAttributeTokens"), Value.from(!!isTrue(Value.Int(getValue(request, Value.Str("attributeTokens")).len().toLong()))))
            m96
        }, getValue(request, Value.Str("correlationId")))
        // add code: user set, not validated
        addAuthorizationCode(parameters, getValue(request, Value.Str("code")))
        // Add library metadata
        addLibraryInfo(parameters, getValue(this.config, Value.Str("libraryInfo")))
        addApplicationTelemetry(parameters, getValue(getValue(this.config, Value.Str("telemetry")), Value.Str("application")))
        addThrottling(parameters)
        if (isTrue(this.serverTelemetryManager) && !isTrue(isOidcProtocolMode(this.config))) {
            addServerTelemetry(parameters, this.serverTelemetryManager)
        }
        // add codeVerifier if passed
        if (isTrue(getValue(request, Value.Str("codeVerifier")))) {
            addCodeVerifier(parameters, getValue(request, Value.Str("codeVerifier")))
        }
        if (isTrue(getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientSecret")))) {
            addClientSecret(parameters, getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientSecret")))
        }
        if (isTrue(getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientAssertion")))) {
            val clientAssertion: Value = getValue(getValue(this.config, Value.Str("clientCredentials")), Value.Str("clientAssertion"))
            addClientAssertion(parameters, getClientAssertion(getValue(clientAssertion, Value.Str("assertion")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), getValue(request, Value.Str("resourceRequestUri")), Value.Null))
            addClientAssertionType(parameters, getValue(clientAssertion, Value.Str("assertionType")))
        }
        addGrantType(parameters, getValue(getValue(CONSTANTS_NS, Value.Str("GrantType")), Value.Str("AUTHORIZATION_CODE_GRANT")))
        addClientInfo(parameters)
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
        var ccsCred: Value = Value.Null
        if (isTrue(getValue(request, Value.Str("clientInfo")))) {
            val tryResult =
                tsTry({
                    var clientInfo: Value = buildClientInfo(getValue(request, Value.Str("clientInfo")), getValue(this.cryptoUtils, Value.Str("base64Decode")))
                    ccsCred = run {
                        val m100 = Value.mapNew()
                        setValue(m100, Value.Str("credential"), Value.from(Value.strFrom(RustAllocString.from((getValue(clientInfo, Value.Str("uid"))).toString() + (getValue(CONSTANTS_NS, Value.Str("CLIENT_INFO_SEPARATOR"))) + (getValue(clientInfo, Value.Str("utid")))))))
                        setValue(m100, Value.Str("type"), Value.from(getValue(CCS_CREDENTIAL_TYPE, Value.Str("HOME_ACCOUNT_ID"))))
                        m100
                    }
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val e: Value = tryErr.clone()
                this.logger.verbose(Value.strFrom(RustAllocString.from("Could not parse client info for CCS Header: '$e'")), getValue(request, Value.Str("correlationId")))
            }
        } else {
            ccsCred = getValue(request, Value.Str("ccsCredential"))
        }
        // Adds these as parameters in the request instead of headers to prevent CORS preflight request
        if (isTrue(getValue(getValue(this.config, Value.Str("systemOptions")), Value.Str("preventCorsPreflight"))) && isTrue(ccsCred)) {
            run {
                val matchVal = (getValue(ccsCred, Value.Str("type")))
                when {
                    matchVal == (getValue(CCS_CREDENTIAL_TYPE, Value.Str("HOME_ACCOUNT_ID"))) -> {
                        val tryResult1 =
                            tsTry({
                                var clientInfo: Value = buildClientInfoFromHomeAccountId(getValue(ccsCred, Value.Str("credential")))
                                addCcsOid(parameters, clientInfo)
                            })
                        if (tryResult1 != null) {
                            val tryErr1 = tryResult1
                            val e1: Value = tryErr1.clone()
                            this.logger.verbose(Value.strFrom(RustAllocString.from("Could not parse home account ID for CCS Header: '$e1'")), getValue(request, Value.Str("correlationId")))
                        }
                    }
                    matchVal == (getValue(CCS_CREDENTIAL_TYPE, Value.Str("UPN"))) -> {
                        addCcsUpn(parameters, getValue(ccsCred, Value.Str("credential")))
                    }
                    else -> {}
                }
            }
        }
        if (isTrue(getValue(request, Value.Str("embeddedClientId")))) {
            addBrokerParameters(parameters, getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientId")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("redirectUri")))
        }
        if (isTrue(getValue(request, Value.Str("extraParameters")))) {
            addExtraParameters(parameters, getValue(request, Value.Str("extraParameters")))
        }
        // Add hybrid spa parameters if not already provided
        if (isTrue(getValue(request, Value.Str("enableSpaAuthorizationCode"))) && isTrue((!isTrue(getValue(request, Value.Str("extraParameters"))) || !isTrue(getValue(getValue(request, Value.Str("extraParameters")), getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("RETURN_SPA_CODE"))))))) {
            addExtraParameters(parameters, run {
                val m1011 = Value.mapNew()
                setValue(m1011, Value.from(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("RETURN_SPA_CODE"))), Value.from(Value.Str("1")))
                m1011
            })
        }
        instrumentBrokerParams(parameters, getValue(request, Value.Str("correlationId")), this.performanceClient)
        addClaims(parameters, getValue(request, Value.Str("correlationId")), getValue(request, Value.Str("claims")), getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("clientCapabilities")), getValue(request, Value.Str("skipBrokerClaims")), Value.Null)
        return mapToQueryString(parameters)
    }

    /**
     * * This API validates the `EndSessionRequest` and creates a URL
     * * @param request
     */
    public open fun createLogoutUrlQueryString(request: Value): Value {
        val parameters = Value.mapNew()
        if (isTrue(getValue(request, Value.Str("postLogoutRedirectUri")))) {
            addPostLogoutRedirectUri(parameters, getValue(request, Value.Str("postLogoutRedirectUri")))
        }
        if (isTrue(getValue(request, Value.Str("correlationId")))) {
            addCorrelationId(parameters, getValue(request, Value.Str("correlationId")))
        }
        if (isTrue(getValue(request, Value.Str("idTokenHint")))) {
            addIdTokenHint(parameters, getValue(request, Value.Str("idTokenHint")))
        }
        if (isTrue(getValue(request, Value.Str("state")))) {
            addState(parameters, getValue(request, Value.Str("state")))
        }
        if (isTrue(getValue(request, Value.Str("logoutHint")))) {
            addLogoutHint(parameters, getValue(request, Value.Str("logoutHint")))
        }
        if (isTrue(getValue(request, Value.Str("popupOriginCheckDone")))) {
            addPopupOriginCheckDone(parameters)
        }
        if (isTrue(getValue(request, Value.Str("extraQueryParameters")))) {
            addExtraParameters(parameters, getValue(request, Value.Str("extraQueryParameters")))
        }
        if (isTrue(getValue(getValue(this.config, Value.Str("authOptions")), Value.Str("instanceAware")))) {
            addInstanceAware(parameters)
        }
        return mapToQueryString(parameters)
    }

    /**
     * * Updates the authority to the cloud instance provided in the authorization response
     * * @param cloudInstanceHostName - cloud instance host name from authorization code payload
     * * @param correlationId - request correlation id
     */
    public open fun updateTokenEndpointAuthority(cloudInstanceHostName: Value, correlationId: Value) {
        val cloudInstanceAuthorityUri: Value = Value.strFrom(RustAllocString.from("https://" + cloudInstanceHostName + "/" + (getValue(this.authority, Value.Str("tenant"))) + "/"))
        val cloudInstanceAuthority: Value = createDiscoveredInstance(cloudInstanceAuthorityUri, this.networkClient, this.cacheManager, getValue(this.authority, Value.Str("options")), this.logger, correlationId, this.performanceClient)
        this.authority = cloudInstanceAuthority
    }

    public companion object {
        public fun newInstance(args: List<Value>): AuthorizationCodeClient {
            val instance = AuthorizationCodeClient(includeRedirectUri = Value.Bool(true), oidcDefaultScopes = Value.Null, logger = Value.Null, config = Value.Null, cryptoUtils = Value.Null, cacheManager = Value.Null, networkClient = Value.Null, serverTelemetryManager = Value.Null, authority = Value.Null, performanceClient = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AuthorizationCodeClient.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "acquireToken" -> Value.from(instance.acquireToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "getLogoutUri" -> Value.from(instance.getLogoutUri(getValue(a, Value.Int(0L))))
                        "executeTokenRequest" -> Value.from(instance.executeTokenRequest(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        "createTokenRequestBody" -> Value.from(instance.createTokenRequestBody(getValue(a, Value.Int(0L))))
                        "createLogoutUrlQueryString" -> Value.from(instance.createLogoutUrlQueryString(getValue(a, Value.Int(0L))))
                        "updateTokenEndpointAuthority" -> {
                            instance.updateTokenEndpointAuthority(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)))
                            Value.Null
                        }
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "includeRedirectUri" -> instance.includeRedirectUri.clone()
                        "oidcDefaultScopes" -> instance.oidcDefaultScopes.clone()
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
                        "includeRedirectUri" -> {
                            instance.includeRedirectUri = v
                        }
                        "oidcDefaultScopes" -> {
                            instance.oidcDefaultScopes = v
                        }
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
