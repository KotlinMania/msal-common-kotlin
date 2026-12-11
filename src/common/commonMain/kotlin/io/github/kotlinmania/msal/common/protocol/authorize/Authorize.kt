// port-lint: source protocol/Authorize.rs
package io.github.kotlinmania.msal.common.protocol.authorize

import io.github.kotlinmania.msal.common.account.clientinfo.buildClientInfoFromHomeAccountId
import io.github.kotlinmania.msal.common.constants.aadserverparamkeys.AAD_SERVER_PARAM_KEYS_NS
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.error.interactionrequiredautherror.InteractionRequiredAuthError
import io.github.kotlinmania.msal.common.error.interactionrequiredautherror.isInteractionRequiredError
import io.github.kotlinmania.msal.common.error.servererror.ServerError
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addBrokerParameters
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCcsOid
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCcsUpn
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClaims
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCliData
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientId
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addClientInfo
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCorrelationId
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addDomainHint
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addInstanceAware
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addLoginHint
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addNonce
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addPopupOriginCheckDone
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addPrompt
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addRedirectUri
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addResource
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addResponseMode
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addScopes
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addSid
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addState
import io.github.kotlinmania.msal.common.url.urlstring.UrlString
import io.github.kotlinmania.msal.common.utils.constants.PROMPT_VALUE
import io.github.kotlinmania.msal.common.utils.urlutils.mapToQueryString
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

/**
 * * Returns map of parameters that are applicable to all calls to /authorize whether using PKCE or EAR
 * * @param config
 * * @param request
 * * @param logger
 * * @param performanceClient
 * * @returns
 * * @internal
 */
public fun getStandardAuthorizeRequestParameters(authOptions: Value, request: Value, logger: Value, performanceClient: Value): Value {
    // generate the correlationId if not set by the user and add
    val correlationId: Value = getValue(request, Value.Str("correlationId"))
    val parameters = Value.mapNew()
    addClientId(parameters, run {
        val orL1 = Value.from(isTrue(getValue(request, Value.Str("embeddedClientId"))) || isTrue(getValue(getValue(request, Value.Str("extraQueryParameters")), getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("CLIENT_ID")))))
        if (isTrue(orL1)) {
            orL1
        } else {
            Value.from(getValue(authOptions, Value.Str("clientId")))
        }
    })
    var requestScopes: Value =
        Value.arrayFrom(listOf(Value.from((run {
            val orL2 = Value.from(getValue(request, Value.Str("scopes")))
            if (isTrue(orL2)) {
                orL2
            } else {
                Value.from(Value.arrayNew())
            }
        })), Value.from((run {
            val orL3 = Value.from(getValue(request, Value.Str("extraScopesToConsent")))
            if (isTrue(orL3)) {
                orL3
            } else {
                Value.from(Value.arrayNew())
            }
        }))))
    addScopes(parameters, requestScopes, getValue(request, Value.Str("correlationId")), Value.Bool(true), getValue(getValue(getValue(getValue(authOptions, Value.Str("authority")), Value.Str("options")), Value.Str("OIDCOptions")), Value.Str("defaultScopes")))
    addResource(parameters, getValue(request, Value.Str("resource")))
    addRedirectUri(parameters, getValue(request, Value.Str("redirectUri")))
    addCorrelationId(parameters, correlationId)
    // add responseMode. If not passed in it defaults to query.
    addResponseMode(parameters, getValue(request, Value.Str("responseMode")))
    // add clientInfo=1
    addClientInfo(parameters)
    // add clidata=1
    addCliData(parameters)
    if (isTrue(getValue(request, Value.Str("prompt")))) {
        addPrompt(parameters, getValue(request, Value.Str("prompt")))
        performanceClient.addFields(run {
            val m196 = Value.mapNew()
            setValue(m196, Value.Str("prompt"), Value.from(getValue(request, Value.Str("prompt"))))
            m196
        }, correlationId)
    }
    if (isTrue(getValue(request, Value.Str("domainHint")))) {
        addDomainHint(parameters, getValue(request, Value.Str("domainHint")))
        performanceClient.addFields(run {
            val m198 = Value.mapNew()
            setValue(m198, Value.Str("domainHintFromRequest"), Value.from(Value.Bool(true)))
            m198
        }, correlationId)
    }
    // Add sid or loginHint with preference for loginHint claim (in request) -> sid -> loginHint (upn/email) -> username of AccountInfo object
    if (!isEqual(getValue(request, Value.Str("prompt")), getValue(PROMPT_VALUE, Value.Str("SELECT_ACCOUNT")))) {
        // AAD will throw if prompt=selectAccount is passed with an account hint
        if (isTrue(getValue(request, Value.Str("sid"))) && isEqual(getValue(request, Value.Str("prompt")), getValue(PROMPT_VALUE, Value.Str("NONE")))) {
            // SessionID is only used in silent calls
            logger.verbose(Value.Str("createAuthCodeUrlQueryString: Prompt is none, adding sid from request"), getValue(request, Value.Str("correlationId")))
            addSid(parameters, getValue(request, Value.Str("sid")))
            performanceClient.addFields(run {
                val m200 = Value.mapNew()
                setValue(m200, Value.Str("sidFromRequest"), Value.from(Value.Bool(true)))
                m200
            }, correlationId)
        } else if (isTrue(getValue(request, Value.Str("account")))) {
            val accountSid: Value = extractAccountSid(getValue(request, Value.Str("account")))
            var accountLoginHintClaim: Value = extractLoginHint(getValue(request, Value.Str("account")))
            if (isTrue(accountLoginHintClaim) && isTrue(getValue(request, Value.Str("domainHint")))) {
                logger.warning(Value.Str("AuthorizationCodeClient.createAuthCodeUrlQueryString: \"domainHint\" param is set, skipping opaque \"login_hint\" claim. Please consider not passing domainHint"), getValue(request, Value.Str("correlationId")))
                accountLoginHintClaim = Value.Null
            }
            // If loginHint claim is present, use it over sid/username
            if (isTrue(accountLoginHintClaim)) {
                logger.verbose(Value.Str("createAuthCodeUrlQueryString: login_hint claim present on account"), getValue(request, Value.Str("correlationId")))
                addLoginHint(parameters, accountLoginHintClaim)
                performanceClient.addFields(run {
                    val m202 = Value.mapNew()
                    setValue(m202, Value.Str("loginHintFromClaim"), Value.from(Value.Bool(true)))
                    m202
                }, correlationId)
                val tryResult =
                    tsTry({
                        var clientInfo: Value = buildClientInfoFromHomeAccountId(getValue(getValue(request, Value.Str("account")), Value.Str("homeAccountId")))
                        addCcsOid(parameters, clientInfo)
                    })
                if (tryResult != null) {
                    logger.verbose(Value.Str("createAuthCodeUrlQueryString: Could not parse home account ID for CCS Header"), getValue(request, Value.Str("correlationId")))
                }
            } else if (isTrue(accountSid) && isEqual(getValue(request, Value.Str("prompt")), getValue(PROMPT_VALUE, Value.Str("NONE")))) {
                //
                // If account and loginHint are provided, we will check account first for sid before adding loginHint
                // SessionId is only used in silent calls
                //
                logger.verbose(Value.Str("createAuthCodeUrlQueryString: Prompt is none, adding sid from account"), getValue(request, Value.Str("correlationId")))
                addSid(parameters, accountSid)
                performanceClient.addFields(run {
                    val m204 = Value.mapNew()
                    setValue(m204, Value.Str("sidFromClaim"), Value.from(Value.Bool(true)))
                    m204
                }, correlationId)
                val tryResult1 =
                    tsTry({
                        var clientInfo: Value = buildClientInfoFromHomeAccountId(getValue(getValue(request, Value.Str("account")), Value.Str("homeAccountId")))
                        addCcsOid(parameters, clientInfo)
                    })
                if (tryResult1 != null) {
                    logger.verbose(Value.Str("createAuthCodeUrlQueryString: Could not parse home account ID for CCS Header"), getValue(request, Value.Str("correlationId")))
                }
            } else if (isTrue(getValue(request, Value.Str("loginHint")))) {
                logger.verbose(Value.Str("createAuthCodeUrlQueryString: Adding login_hint from request"), getValue(request, Value.Str("correlationId")))
                addLoginHint(parameters, getValue(request, Value.Str("loginHint")))
                addCcsUpn(parameters, getValue(request, Value.Str("loginHint")))
                performanceClient.addFields(run {
                    val m206 = Value.mapNew()
                    setValue(m206, Value.Str("loginHintFromRequest"), Value.from(Value.Bool(true)))
                    m206
                }, correlationId)
            } else if (isTrue(getValue(getValue(request, Value.Str("account")), Value.Str("username")))) {
                // Fallback to account username if provided
                logger.verbose(Value.Str("createAuthCodeUrlQueryString: Adding login_hint from account"), getValue(request, Value.Str("correlationId")))
                addLoginHint(parameters, getValue(getValue(request, Value.Str("account")), Value.Str("username")))
                performanceClient.addFields(run {
                    val m208 = Value.mapNew()
                    setValue(m208, Value.Str("loginHintFromUpn"), Value.from(Value.Bool(true)))
                    m208
                }, correlationId)
                val tryResult2 =
                    tsTry({
                        var clientInfo: Value = buildClientInfoFromHomeAccountId(getValue(getValue(request, Value.Str("account")), Value.Str("homeAccountId")))
                        addCcsOid(parameters, clientInfo)
                    })
                if (tryResult2 != null) {
                    logger.verbose(Value.Str("createAuthCodeUrlQueryString: Could not parse home account ID for CCS Header"), getValue(request, Value.Str("correlationId")))
                }
            }
        } else if (isTrue(getValue(request, Value.Str("loginHint")))) {
            logger.verbose(Value.Str("createAuthCodeUrlQueryString: No account, adding login_hint from request"), getValue(request, Value.Str("correlationId")))
            addLoginHint(parameters, getValue(request, Value.Str("loginHint")))
            addCcsUpn(parameters, getValue(request, Value.Str("loginHint")))
            performanceClient.addFields(run {
                val m210 = Value.mapNew()
                setValue(m210, Value.Str("loginHintFromRequest"), Value.from(Value.Bool(true)))
                m210
            }, correlationId)
        }
    } else {
        logger.verbose(Value.Str("createAuthCodeUrlQueryString: Prompt is select_account, ignoring account hints"), getValue(request, Value.Str("correlationId")))
    }
    if (isTrue(getValue(request, Value.Str("nonce")))) {
        addNonce(parameters, getValue(request, Value.Str("nonce")))
    }
    if (isTrue(getValue(request, Value.Str("state")))) {
        addState(parameters, getValue(request, Value.Str("state")))
    }
    if (isTrue(getValue(request, Value.Str("embeddedClientId")))) {
        addBrokerParameters(parameters, getValue(authOptions, Value.Str("clientId")), getValue(authOptions, Value.Str("redirectUri")))
    }
    addClaims(parameters, getValue(request, Value.Str("correlationId")), getValue(request, Value.Str("claims")), getValue(authOptions, Value.Str("clientCapabilities")), getValue(request, Value.Str("skipBrokerClaims")), Value.Null)
    // If extraQueryParameters includes instanceAware its value will be added when extraQueryParameters are added
    if (isTrue(getValue(authOptions, Value.Str("instanceAware"))) && isTrue((!isTrue(getValue(request, Value.Str("extraQueryParameters"))) || !isTrue((contains(objectKeys(getValue(request, Value.Str("extraQueryParameters"))), getValue(AAD_SERVER_PARAM_KEYS_NS, Value.Str("INSTANCE_AWARE")))))))) {
        addInstanceAware(parameters)
    }
    if (isTrue(getValue(request, Value.Str("popupOriginCheckDone")))) {
        addPopupOriginCheckDone(parameters)
    }
    return parameters
}

/**
 * * Returns authorize endpoint with given request parameters in the query string
 * * @param authority
 * * @param requestParameters
 * * @returns
 * * @internal
 */
public fun getAuthorizeUrl(authority: Value, requestParameters: Value): Value {
    val queryString: Value = mapToQueryString(requestParameters)
    return UrlString.appendQueryString(getValueK(authority, "authorizationEndpoint"), queryString)
}

/**
 * * Handles the hash fragment response from public client code request. Returns a code response used by
 * * the client to exchange for a token in acquireToken.
 * * @param serverParams
 * * @param cachedState
 * * @param correlationId
 */
public fun getAuthorizationCodePayload(serverParams: Value, cachedState: Value, correlationId: Value): Value {
    // Get code response
    validateAuthorizationResponse(serverParams, cachedState, correlationId)
    // throw when there is no auth code in the response
    if (!isTrue(getValue(serverParams, Value.Str("code")))) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("authorizationCodeMissingFromServerResponse")), correlationId, Value.Null))
    }
    return serverParams
}

/**
 * * Function which validates server authorization code response.
 * * @param serverResponseHash
 * * @param requestState
 * * @param correlationId
 */
public fun validateAuthorizationResponse(serverResponse: Value, requestState: Value, correlationId: Value) {
    if (!isTrue(getValue(serverResponse, Value.Str("state"))) || !isTrue(requestState)) {
        jsThrow((if (isTrue(getValue(serverResponse, Value.Str("state")))) {
            createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("stateNotFound")), correlationId, Value.Str("Cached State"))
        } else {
            createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("stateNotFound")), correlationId, Value.Str("Server State"))
        }))
    }
    var decodedServerResponseState: Value = Value.Null
    var decodedRequestState: Value = Value.Null
    val tryResult =
        tsTry({
            decodedServerResponseState = decodeURIComponent(getValue(serverResponse, Value.Str("state")))
        })
    if (tryResult != null) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("invalidState")), correlationId, Value.Null))
    }
    val tryResult1 =
        tsTry({
            decodedRequestState = decodeURIComponent(requestState)
        })
    if (tryResult1 != null) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("invalidState")), correlationId, Value.Null))
    }
    if (!isEqual(decodedServerResponseState, decodedRequestState)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("stateMismatch")), correlationId, Value.Null))
    }
    // Check for error
    if (isTrue(getValue(serverResponse, Value.Str("error"))) || isTrue(getValue(serverResponse, Value.Str("error_description"))) || isTrue(getValue(serverResponse, Value.Str("suberror")))) {
        val serverErrorNo: Value = parseServerErrorNo(serverResponse)
        if (isTrue(isInteractionRequiredError(getValue(serverResponse, Value.Str("error")), getValue(serverResponse, Value.Str("error_description")), getValue(serverResponse, Value.Str("suberror"))))) {
            jsThrow(Value.from(InteractionRequiredAuthError.new(listOf(Value.from(run {
                val orL = Value.from(getValue(serverResponse, Value.Str("error")))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(Value.Str(""))
                }
            }), Value.from(run {
                val orL1 = Value.from(getValue(serverResponse, Value.Str("correlation_id")))
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(correlationId)
                }
            }), Value.from(getValue(serverResponse, Value.Str("error_description"))), Value.from(getValue(serverResponse, Value.Str("suberror"))), Value.from(run {
                val orL2 = Value.from(getValue(serverResponse, Value.Str("timestamp")))
                if (isTrue(orL2)) {
                    orL2
                } else {
                    Value.from(Value.Str(""))
                }
            }), Value.from(run {
                val orL3 = Value.from(getValue(serverResponse, Value.Str("trace_id")))
                if (isTrue(orL3)) {
                    orL3
                } else {
                    Value.from(Value.Str(""))
                }
            }), Value.from(run {
                val orL4 = Value.from(getValue(serverResponse, Value.Str("claims")))
                if (isTrue(orL4)) {
                    orL4
                } else {
                    Value.from(Value.Str(""))
                }
            }), Value.from(serverErrorNo)))))
        }
        jsThrow(Value.from(ServerError.new(listOf(Value.from(run {
            val orL5 = Value.from(getValue(serverResponse, Value.Str("error")))
            if (isTrue(orL5)) {
                orL5
            } else {
                Value.from(Value.Str(""))
            }
        }), Value.from(run {
            val orL6 = Value.from(getValue(serverResponse, Value.Str("correlation_id")))
            if (isTrue(orL6)) {
                orL6
            } else {
                Value.from(correlationId)
            }
        }), Value.from(getValue(serverResponse, Value.Str("error_description"))), Value.from(getValue(serverResponse, Value.Str("suberror"))), Value.from(serverErrorNo)))))
    }
}

/**
 * * Get server error No from the errorUri
 * * @param serverResponse
 * * @returns
 */
public fun parseServerErrorNo(serverResponse: Value): Value {
    val errorCodePrefix: Value = Value.Str("code=")
    val errorCodePrefixIndex: Value = getValue(serverResponse, Value.Str("error_uri")).lastIndexOf(errorCodePrefix)
    return Value.from((if (isTrue(errorCodePrefixIndex) && isGreaterThanOrEqual(errorCodePrefixIndex, Value.Int(0L))) {
        getValue(serverResponse, Value.Str("error_uri")).substring(add(errorCodePrefixIndex, Value.Int(errorCodePrefix.len().toLong())))
    } else {
        Value.Null
    }))
}

/**
 * * Helper to get sid from account. Returns null if idTokenClaims are not present or sid is not present.
 * * @param account
 */
public fun extractAccountSid(account: Value): Value =
    run {
        val orL = Value.from(getValue(getValue(account, Value.Str("idTokenClaims")), Value.Str("sid")))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(Value.Null)
        }
    }

public fun extractLoginHint(account: Value): Value =
    Value.from(run {
        val orL = Value.from(isTrue(getValue(account, Value.Str("loginHint"))) || isTrue(getValue(getValue(account, Value.Str("idTokenClaims")), Value.Str("login_hint"))))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(Value.Null)
        }
    })

public val AUTHORIZE_NS: Value = Value.mapNew()
