// port-lint: source request/RequestParameterBuilder.rs
package io.github.kotlinmania.msal.common.request.requestparameterbuilder

import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.serializeAttributeTokens
import io.github.kotlinmania.msal.common.constants.aadserverparamkeys.AAD_SERVER_PARAM_KEYS_NS
import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.request.scopeset.ScopeSet
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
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

public fun instrumentBrokerParams(parameters: Value, correlationId: Value, performanceClient: Value) {
    if (!isTrue(correlationId)) {
        return
    }
    val clientId: Value = parameters.get(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_ID")))
    if (isTrue(clientId) && isTrue(parameters.has(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("BROKER_CLIENT_ID"))))) {
        performanceClient.addFields(run {
            val m224 = Value.mapNew()
            setValue(m224, Value.Str("embeddedClientId"), Value.from(clientId.clone()))
            setValue(m224, Value.Str("embeddedRedirectUri"), Value.from(parameters.get(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("REDIRECT_URI")))))
            m224
        }, correlationId)
    }
}

/**
 * * Add the given responseType
 * * @param parameters
 * * @param responseType
 */
public fun addResponseType(parameters: Value, responseType: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("RESPONSE_TYPE")), responseType)
}

/**
 * * add responseMode. defaults to query.
 * * @param responseMode
 */
public fun addResponseMode(parameters: Value, responseMode: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("RESPONSE_MODE")), (if (isTrue(responseMode)) {
        responseMode.clone()
    } else {
        getValue(getValue(CONSTANTS_NS, Value.Str("ResponseMode")), Value.Str("QUERY"))
    }))
}

/**
 * * Add flag to indicate STS should attempt to use WAM if available
 */
public fun addNativeBroker(parameters: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("NATIVE_BROKER")), Value.Str("1"))
}

/**
 * * add scopes. set addOidcScopes to false to prevent default scopes in non-user scenarios
 * * @param scopeSet
 * * @param addOidcScopes
 */
public fun addScopes(parameters: Value, scopes: Value, correlationId: Value, addOidcScopes: Value, defaultScopes: Value) {
    var addOidcScopes1 = addOidcScopes
    var defaultScopes1 = defaultScopes
    if (isNull(addOidcScopes1)) {
        addOidcScopes1 = Value.from(Value.Bool(true))
    }
    if (isNull(defaultScopes1)) {
        defaultScopes1 = Value.from(getValue(CONSTANTS_NS, Value.Str("OIDC_DEFAULT_SCOPES")))
    }
    // Always add openid to the scopes when adding OIDC scopes
    if (addOidcScopes1.asBool() == true && !isTrue((contains(defaultScopes1, Value.Str("openid")))) && !isTrue((contains(scopes, Value.Str("openid"))))) {
        appendToArray(defaultScopes1, Value.Str("openid"))
    }
    var requestScopes: Value =
        (if (addOidcScopes1.asBool() == true) {
            Value.arrayFrom(listOf(Value.from((run {
                val orL = Value.from(scopes)
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.arrayNew())
                }
            })), Value.from(defaultScopes1)))
        } else {
            run {
                val orL1 = Value.from(scopes)
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(Value.arrayNew())
                }
            }
        })
    val scopeSet = ScopeSet.new(listOf(Value.from(requestScopes), Value.from(correlationId)))
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("SCOPE")), invokeMethod((scopeSet), "printScopes", listOf()))
}

/**
 * * add clientId
 * * @param clientId
 */
public fun addClientId(parameters: Value, clientId: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_ID")), clientId)
}

/**
 * * add redirectUri
 * * @param redirectUri
 */
public fun addRedirectUri(parameters: Value, redirectUri: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("REDIRECT_URI")), redirectUri)
}

/**
 * * add post logout redirectUri
 * * @param redirectUri
 */
public fun addPostLogoutRedirectUri(parameters: Value, redirectUri: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("POST_LOGOUT_URI")), redirectUri)
}

/**
 * * add idTokenHint to logout request
 * * @param idTokenHint
 */
public fun addIdTokenHint(parameters: Value, idTokenHint: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("ID_TOKEN_HINT")), idTokenHint)
}

/**
 * * add domainHint
 * * @param domainHint
 */
public fun addDomainHint(parameters: Value, domainHint: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("DOMAIN_HINT")), domainHint)
}

/**
 * * add loginHint
 * * @param loginHint
 */
public fun addLoginHint(parameters: Value, loginHint: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("LOGIN_HINT")), loginHint)
}

/**
 * * Adds the CCS (Cache Credential Service) query parameter for loginHint
 * * @param loginHint
 */
public fun addCcsUpn(parameters: Value, loginHint: Value) {
    parameters.set(getValue(getValue(CONSTANTS_NS, Value.Str("HeaderNames")), Value.Str("CCS_HEADER")), Value.strFrom(RustAllocString.from("UPN:$loginHint")))
}

/**
 * * Adds the CCS (Cache Credential Service) query parameter for account object
 * * @param loginHint
 */
public fun addCcsOid(parameters: Value, clientInfo: Value) {
    parameters.set(getValue(getValue(CONSTANTS_NS, Value.Str("HeaderNames")), Value.Str("CCS_HEADER")), Value.strFrom(RustAllocString.from("Oid:" + (getValue(clientInfo, Value.Str("uid"))) + "@" + (getValue(clientInfo, Value.Str("utid"))))))
}

/**
 * * add sid
 * * @param sid
 */
public fun addSid(parameters: Value, sid: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("SID")), sid)
}

/**
 * * Adds claims to request parameters, conditionally excluding clientCapabilities
 * * when skipBrokerClaims is true and a brokered flow is in effect.
 * * @param parameters - The request parameters map
 * * @param correlationId - The request correlation id
 * * @param claims - The claims string from the request
 * * @param clientCapabilities - The client capabilities from configuration
 * * @param skipBrokerClaims - When true and BROKER_CLIENT_ID is present, excludes clientCapabilities from claims
 * * @param claimsToMerge - Optional client-originated claims JSON string (e.g. `claimsFromClient`) deep-merged into `claims` with precedence on conflicts
 */
public fun addClaims(parameters: Value, correlationId: Value, claims: Value, clientCapabilities: Value, skipBrokerClaims: Value, claimsToMerge: Value) {
    // Skip clientCapabilities if skipBrokerClaims is set to true and this is a brokered authentication flow
    var configClaims: Value =
        (if (skipBrokerClaims.asBool() == true && isTrue(parameters.has(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("BROKER_CLIENT_ID"))))) {
            Value.Null
        } else {
            clientCapabilities.clone()
        })
    val mergedClaims: Value = buildMergedClaims(claims, configClaims, correlationId, claimsToMerge)
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLAIMS")), mergedClaims)
}

/**
 * * add correlationId
 * * @param correlationId
 */
public fun addCorrelationId(parameters: Value, correlationId: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_REQUEST_ID")), correlationId)
}

/**
 * * add library info query params
 * * @param libraryInfo
 */
public fun addLibraryInfo(parameters: Value, libraryInfo: Value) {
    // Telemetry Info
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_CLIENT_SKU")), getValue(libraryInfo, Value.Str("sku")))
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_CLIENT_VER")), getValue(libraryInfo, Value.Str("version")))
    if (isTrue(getValue(libraryInfo, Value.Str("os")))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_CLIENT_OS")), getValue(libraryInfo, Value.Str("os")))
    }
    if (isTrue(getValue(libraryInfo, Value.Str("cpu")))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_CLIENT_CPU")), getValue(libraryInfo, Value.Str("cpu")))
    }
}

/**
 * * Add client telemetry parameters
 * * @param appTelemetry
 */
public fun addApplicationTelemetry(parameters: Value, appTelemetry: Value) {
    if (isTrue(getValue(appTelemetry, Value.Str("appName")))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_APP_NAME")), getValue(appTelemetry, Value.Str("appName")))
    }
    if (isTrue(getValue(appTelemetry, Value.Str("appVersion")))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_APP_VER")), getValue(appTelemetry, Value.Str("appVersion")))
    }
}

/**
 * * add prompt
 * * @param prompt
 */
public fun addPrompt(parameters: Value, prompt: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("PROMPT")), prompt)
}

/**
 * * add state
 * * @param state
 */
public fun addState(parameters: Value, state: Value) {
    if (isTrue(state)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("STATE")), state)
    }
}

/**
 * * add nonce
 * * @param nonce
 */
public fun addNonce(parameters: Value, nonce: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("NONCE")), nonce)
}

/**
 * * add codeChallenge and codeChallengeMethod
 * * - throw if either of them are not passed
 * * @param codeChallenge
 * * @param codeChallengeMethod
 */
public fun addCodeChallengeParams(parameters: Value, codeChallenge: Value, codeChallengeMethod: Value) {
    if (isTrue(codeChallenge) && isTrue(codeChallengeMethod)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CODE_CHALLENGE")), codeChallenge)
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CODE_CHALLENGE_METHOD")), codeChallengeMethod)
    } else {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("pkceParamsMissing")), Value.Str("")))
    }
}

/**
 * * add the `authorizationCode` passed by the user to exchange for a token
 * * @param code
 */
public fun addAuthorizationCode(parameters: Value, code: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CODE")), code)
}

/**
 * * add the `authorizationCode` passed by the user to exchange for a token
 * * @param code
 */
public fun addDeviceCode(parameters: Value, code: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("DEVICE_CODE")), code)
}

/**
 * * add the `refreshToken` passed by the user
 * * @param refreshToken
 */
public fun addRefreshToken(parameters: Value, refreshToken: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("REFRESH_TOKEN")), refreshToken)
}

/**
 * * add the `codeVerifier` passed by the user to exchange for a token
 * * @param codeVerifier
 */
public fun addCodeVerifier(parameters: Value, codeVerifier: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CODE_VERIFIER")), codeVerifier)
}

/**
 * * add clientSecret
 * * @param clientSecret
 */
public fun addClientSecret(parameters: Value, clientSecret: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_SECRET")), clientSecret)
}

/**
 * * add clientAssertion for confidential client flows
 * * @param clientAssertion
 */
public fun addClientAssertion(parameters: Value, clientAssertion: Value) {
    if (isTrue(clientAssertion)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_ASSERTION")), clientAssertion)
    }
}

/**
 * * add clientAssertionType for confidential client flows
 * * @param clientAssertionType
 */
public fun addClientAssertionType(parameters: Value, clientAssertionType: Value) {
    if (isTrue(clientAssertionType)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_ASSERTION_TYPE")), clientAssertionType)
    }
}

/**
 * * add OBO assertion for confidential client flows
 * * @param clientAssertion
 */
public fun addOboAssertion(parameters: Value, oboAssertion: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("OBO_ASSERTION")), oboAssertion)
}

/**
 * * add grant type
 * * @param grantType
 */
public fun addRequestTokenUse(parameters: Value, tokenUse: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("REQUESTED_TOKEN_USE")), tokenUse)
}

/**
 * * add grant type
 * * @param grantType
 */
public fun addGrantType(parameters: Value, grantType: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("GRANT_TYPE")), grantType)
}

/**
 * * add client info
 * *
 */
public fun addClientInfo(parameters: Value) {
    parameters.set(getValue(CONSTANTS_NS, Value.Str("CLIENT_INFO")), Value.Str("1"))
}

/**
 * * add clidata=1 to request to indicate client data support
 */
public fun addCliData(parameters: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLI_DATA")), Value.Str("1"))
}

public fun addInstanceAware(parameters: Value) {
    if (!isTrue(parameters.has(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("INSTANCE_AWARE"))))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("INSTANCE_AWARE")), Value.Str("true"))
    }
}

/**
 * * Adds `pocd = 1`, telling the STS that the client verified the popup driving
 * * this request cannot be reached by an untrusted window, so the
 * * Cross-Origin-Opener-Policy response header may be omitted.
 * *
 * * Only ever added when the check passed — a negative result is signalled by
 * * omitting the parameter, which keeps the STS default (apply COOP) and stays
 * * compatible with library versions that never send it.
 */
public fun addPopupOriginCheckDone(parameters: Value) {
    if (!isTrue(parameters.has(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("POPUP_ORIGIN_CHECK_DONE"))))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("POPUP_ORIGIN_CHECK_DONE")), Value.Str("1"))
    }
}

/**
 * * Add extraParameters
 * * @param extraParams - String dictionary containing extra parameters to be added.
 */
public fun addExtraParameters(parameters: Value, extraParams: Value) {
    Object.entries(extraParams).forEach({ p0: Value ->
        var key: Value = getValue(p0, Value.Int(0L))
        var value: Value = getValue(p0, Value.Int(1L))
        if (!isTrue(parameters.has(key)) && isTrue(value)) {
            parameters.set(key, value)
        }
    })
}

/**
 * * Default optional idToken claims requested on all auth requests.
 * * signinState enables KMSI detection; loginHint enables login hint propagation;
 * * tenantRegionSubScope identifies the sovereign enclave a tenant belongs to.
 */
public val DEFAULT_ID_TOKEN_CLAIMS: Value =
    run {
        val m226 = Value.mapNew()
        setValue(m226, Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("SIGNIN_STATE"))), Value.from(run {
            val m227 = Value.mapNew()
            setValue(m227, Value.Str("essential"), Value.from(Value.Bool(false)))
            m227
        }))
        setValue(m226, Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("LOGIN_HINT"))), Value.from(run {
            val m228 = Value.mapNew()
            setValue(m228, Value.Str("essential"), Value.from(Value.Bool(false)))
            m228
        }))
        setValue(m226, Value.from(getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("TENANT_REGION_SUB_SCOPE"))), Value.from(run {
            val m229 = Value.mapNew()
            setValue(m229, Value.Str("essential"), Value.from(Value.Bool(false)))
            m229
        }))
        m226
    }

/**
 * * Parses a claims JSON string into an object, throwing a ClientConfigurationError
 * * (error code `invalidClaims`) if the value is not a valid JSON object. The raw
 * * claims value is never included in the error - it may contain sensitive data.
 * * @param claims - Claims JSON string. Must be valid JSON representing an object.
 * * @param correlationId - The request correlation id
 * * @returns The parsed claims object
 */
public fun parseClaims(claims: Value, correlationId: Value): Value {
    var correlationId1 = correlationId
    if (isNull(correlationId1)) {
        correlationId1 = Value.from(Value.Str(""))
    }
    var parsed: Value = Value.Null
    val tryResult =
        tsTry({
            parsed = jsonParse(claims)
        })
    if (tryResult != null) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidClaims")), correlationId1))
    }
    if (!isTrue(isPlainObject(parsed))) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidClaims")), correlationId1))
    }
    return parsed
}

/**
 * * Type guard for a non-null, non-array object (a JSON "object" value).
 * * @param value - The value to test
 * * @returns True when value is a plain object that can be deep-merged
 */
public fun isPlainObject(value: Value): Value =
    Value.from(Value.Bool(when (value) {
        is Value.Map -> true
        else -> false
    } && (value != Value.Null) &&
    !(when (value) {
        is Value.Array -> true
        else -> false
    })))

/**
 * * Recursively deep-merges two parsed claims objects. Nested objects are merged key-by-key;
 * * for any other value type (arrays, scalars, null) the value from `claimsToMerge` replaces
 * * the base. This mirrors the deep merge used by msal-dotnet so that, for example, a server
 * * `accessToken` challenge and a client-originated `accessToken` claim are combined rather
 * * than one clobbering the other.
 * * @param baseClaims - The parsed base claims object
 * * @param claimsToMerge - The parsed claims object merged in with precedence
 * * @returns The deep-merged claims object
 */
public fun deepMergeClaims(baseClaims: Value, claimsToMerge: Value): Value {
    var merged: Value = run {
        val m230 = Value.mapNew()
        mergeObject(m230, (baseClaims))
        m230
    }
    for (item in iterValues((Object.entries(claimsToMerge)))) {
        val key: Value = getValue(item, Value.Int(0L))
        val mergeInValue: Value = getValue(item, Value.Int(1L))
        val baseValue: Value = getValue(merged, key)
        if (isTrue(isPlainObject(baseValue)) && isTrue(isPlainObject(mergeInValue))) {
            addElementToObject(merged, key, deepMergeClaims(baseValue, mergeInValue))
        } else {
            addElementToObject(merged, key, mergeInValue.clone())
        }
    }
    return merged
}

/**
 * * Parses claims JSON, optionally deep-merges a second client-originated claims string
 * * (`claimsToMerge`, e.g. `claimsFromClient`) with precedence on conflicting keys, merges
 * * default optional idToken claims (signinState, loginHint, tenantRegionSubScope), and appends client
 * * capabilities (xmsCc) to the accessToken section
 * * Does not overwrite idToken claims already specified by the caller.
 * * @param claims - Existing claims JSON string from the request (may be undefined)
 * * @param clientCapabilities - Client capabilities array from configuration
 * * @param correlationId - The request correlation id
 * * @param claimsToMerge - Optional second claims JSON string (e.g. client-originated `claimsFromClient`)
 * * deep-merged into `claims` with precedence on conflicts; parsed and validated when present. Nested
 * * objects are merged recursively; arrays and scalar values are replaced.
 * * @returns Merged claims JSON string
 */
public fun buildMergedClaims(claims: Value, clientCapabilities: Value, correlationId: Value, claimsToMerge: Value): Value {
    var correlationId1 = correlationId
    if (isNull(correlationId1)) {
        correlationId1 = Value.from(Value.Str(""))
    }
    // Parse provided claims into JSON object or initialize empty object
    var mergedClaims: Value =
        (if (isTrue(claims)) {
            parseClaims(claims, correlationId1)
        } else {
            Value.mapNew()
        })
    // Deep-merge client-originated claims (e.g. `claimsFromClient`) with precedence on conflicts
    if (isTrue(trim(claimsToMerge))) {
        mergedClaims = deepMergeClaims(mergedClaims, parseClaims(claimsToMerge, correlationId1))
    }
    // Add default optional idToken claims
    if (!isTrue(mergedClaims.hasOwnProperty(getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("ID_TOKEN"))))) {
        addElementToObject(mergedClaims, getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("ID_TOKEN")), Value.mapNew())
    }
    val idTokenClaims: Value = getValue(mergedClaims, getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("ID_TOKEN")))
    for (item in iterValues((Object.entries(DEFAULT_ID_TOKEN_CLAIMS)))) {
        val key: Value = getValue(item, Value.Int(0L))
        val value: Value = getValue(item, Value.Int(1L))
        if (!isTrue((inOp(key, idTokenClaims)))) {
            addElementToObject(idTokenClaims, key, value.clone())
        }
    }
    // Add client capabilities
    if (isTrue(clientCapabilities) && isGreaterThan(Value.Int(clientCapabilities.len().toLong()), Value.Int(0L))) {
        if (!isTrue(mergedClaims.hasOwnProperty(getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("ACCESS_TOKEN"))))) {
            // Add accessToken key to claims object
            addElementToObject(mergedClaims, getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("ACCESS_TOKEN")), Value.mapNew())
        }
        // Add xmsCc claim with provided clientCapabilities to accessToken key
        addElementToObject(getValueMut(mergedClaims, getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("ACCESS_TOKEN"))), getValue(getValue(CONSTANTS_NS, Value.Str("ClaimsRequestKeys")), Value.Str("XMS_CC")), run {
            val m231 = Value.mapNew()
            setValue(m231, Value.Str("values"), Value.from(clientCapabilities.clone()))
            m231
        })
    }
    return jsonStringify(mergedClaims)
}

/**
 * * adds `username` for Password Grant flow
 * * @param username
 */
public fun addUsername(parameters: Value, username: Value) {
    parameters.set(getValue(getValue(CONSTANTS_NS, Value.Str("PasswordGrantConstants")), Value.Str("username")), username)
}

/**
 * * adds `password` for Password Grant flow
 * * @param password
 */
public fun addPassword(parameters: Value, password: Value) {
    parameters.set(getValue(getValue(CONSTANTS_NS, Value.Str("PasswordGrantConstants")), Value.Str("password")), password)
}

/**
 * * add popJwk to query params
 * * @param cnfString
 */
public fun addPopToken(parameters: Value, cnfString: Value) {
    if (isTrue(cnfString)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("TOKEN_TYPE")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("POP")))
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("REQ_CNF")), cnfString)
    }
}

/**
 * * add SSH JWK and key ID to query params
 */
public fun addSshJwk(parameters: Value, sshJwkString: Value) {
    if (isTrue(sshJwkString)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("TOKEN_TYPE")), getValue(getValue(CONSTANTS_NS, Value.Str("AuthenticationScheme")), Value.Str("SSH")))
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("REQ_CNF")), sshJwkString)
    }
}

/**
 * * add server telemetry fields
 * * @param serverTelemetryManager
 * * @internal
 */
public fun addServerTelemetry(parameters: Value, serverTelemetryManager: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_CLIENT_CURR_TELEM")), invokeMethod((serverTelemetryManager), "generateCurrentRequestHeaderValue", listOf()))
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_CLIENT_LAST_TELEM")), invokeMethod((serverTelemetryManager), "generateLastRequestHeaderValue", listOf()))
}

/**
 * * Adds parameter that indicates to the server that throttling is supported
 */
public fun addThrottling(parameters: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("X_MS_LIB_CAPABILITY")), getValue(CONSTANTS_NS, Value.Str("X_MS_LIB_CAPABILITY_VALUE")))
}

/**
 * * Adds logoutHint parameter for "silent" logout which prevent server account picker
 */
public fun addLogoutHint(parameters: Value, logoutHint: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("LOGOUT_HINT")), logoutHint)
}

public fun addBrokerParameters(parameters: Value, brokerClientId: Value, brokerRedirectUri: Value) {
    if (!isTrue(parameters.has(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("BROKER_CLIENT_ID"))))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("BROKER_CLIENT_ID")), brokerClientId)
    }
    if (!isTrue(parameters.has(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("BROKER_REDIRECT_URI"))))) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("BROKER_REDIRECT_URI")), brokerRedirectUri)
    }
}

/**
 * * Add EAR (Encrypted Authorize Response) request parameters
 * * @param parameters
 * * @param jwk
 * * @param jweCrypto - Base64-encoded encryption metadata; defaults to symmetric EAR.
 */
public fun addEARParameters(parameters: Value, jwk: Value, jweCrypto: Value) {
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("EAR_JWK")), encodeURIComponent(jwk))
    // Default symmetric EAR metadata; asymmetric requests supply their APV.
    val jweCryptoB64Encoded: Value = Value.Str("eyJhbGciOiJkaXIiLCJlbmMiOiJBMjU2R0NNIn0")
    parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("EAR_JWE_CRYPTO")), coalesce(jweCrypto, jweCryptoB64Encoded))
}

public fun addResource(parameters: Value, resource: Value) {
    if (isTrue(resource)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("RESOURCE")), resource)
    }
}

/**
 * * Add the `attributeTokens` parameter to a /token request body.
 * *
 * * When `attributeTokens` is a non-empty array the values are sorted lexicographically and joined
 * * with a single space, then written to the request body. When `attributeTokens` is an empty array
 * * the parameter is deleted from the request body.
 * *
 * * @param parameters - request parameter map that will be serialized into the /token body
 * * @param attributeTokens - caller-provided attribute token strings
 */
public fun addAttributeTokens(parameters: Value, attributeTokens: Value) {
    val serialized: Value = serializeAttributeTokens(attributeTokens)
    if (isTrue(serialized)) {
        parameters.set(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("ATTRIBUTE_TOKENS")), serialized)
    } else {
        parameters.delete(getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("ATTRIBUTE_TOKENS")))
    }
}

public val REQUEST_PARAMETER_BUILDER_NS: Value = Value.mapNew()
