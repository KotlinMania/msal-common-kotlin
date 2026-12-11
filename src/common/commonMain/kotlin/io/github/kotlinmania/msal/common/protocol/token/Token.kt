// port-lint: source protocol/Token.rs
package io.github.kotlinmania.msal.common.protocol.token

import io.github.kotlinmania.msal.common.account.ccscredential.CCS_CREDENTIAL_TYPE
import io.github.kotlinmania.msal.common.account.clientinfo.buildClientInfoFromHomeAccountId
import io.github.kotlinmania.msal.common.crypto.dpopproofgenerator.DpopProofGenerator
import io.github.kotlinmania.msal.common.error.autherror.AuthError
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.network.responseheaders.getResponseHeader
import io.github.kotlinmania.msal.common.network.responseheaders.normalizeResponseHeaders
import io.github.kotlinmania.msal.common.network.throttlingutils.ThrottlingUtils
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addBrokerParameters
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addCorrelationId
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.addExtraParameters
import io.github.kotlinmania.msal.common.request.requestparameterbuilder.instrumentBrokerParams
import io.github.kotlinmania.msal.common.utils.constants.AUTHENTICATION_SCHEME
import io.github.kotlinmania.msal.common.utils.constants.HEADER_NAMES
import io.github.kotlinmania.msal.common.utils.constants.URL_FORM_CONTENT_TYPE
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

/**
 * * Creates default headers for requests to token endpoint
 */
public fun createTokenRequestHeaders(logger: Value, preventCorsPreflight: Value, ccsCred: Value): Value {
    val headers: Value = Value.mapNew()
    addElementToObject(headers, getValue(HEADER_NAMES, Value.Str("CONTENT_TYPE")), URL_FORM_CONTENT_TYPE.clone())
    if (!(preventCorsPreflight.asBool() == true) && isTrue(ccsCred)) {
        run {
            val matchVal = (getValue(ccsCred, Value.Str("type")))
            when {
                matchVal == (getValue(CCS_CREDENTIAL_TYPE, Value.Str("HOME_ACCOUNT_ID"))) -> {
                    val tryResult =
                        tsTry({
                            var clientInfo: Value = buildClientInfoFromHomeAccountId(getValue(ccsCred, Value.Str("credential")))
                            addElementToObject(headers, getValue(HEADER_NAMES, Value.Str("CCS_HEADER")), Value.strFrom(RustAllocString.from("Oid:" + (getValue(clientInfo, Value.Str("uid"))) + "@" + (getValue(clientInfo, Value.Str("utid"))))))
                        })
                    if (tryResult != null) {
                        val tryErr = tryResult
                        val e: Value = tryErr.clone()
                        logger.verbose(Value.strFrom(RustAllocString.from("Could not parse home account ID for CCS Header: '$e'")), Value.Str(""))
                    }
                }
                matchVal == (getValue(CCS_CREDENTIAL_TYPE, Value.Str("UPN"))) -> {
                    addElementToObject(headers, getValue(HEADER_NAMES, Value.Str("CCS_HEADER")), Value.strFrom(RustAllocString.from("UPN: " + (getValue(ccsCred, Value.Str("credential"))))))
                }
                else -> {}
            }
        }
    }
    return Value.Map(headers)
}

/**
 * * Adds the DPoP proof header for token endpoint requests when DPoP is requested.
 * * @internal
 */
public fun addDpopTokenProofHeader(headers: Value, request: Value, tokenEndpoint: Value, cryptoUtils: Value, tokenBindingKeyManager: Value) {
    if (!isEqual(getValue(request, Value.Str("authenticationScheme")), getValue(AUTHENTICATION_SCHEME, Value.Str("DPOP")))) {
        return
    }
    val dpopProofGenerator = DpopProofGenerator.new(listOf(Value.from(cryptoUtils), Value.from(tokenBindingKeyManager)))
    val keyId: Value = getValue(request, Value.Str("dpopJkt"))
    if (!isTrue(trim(keyId))) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("keyIdMissing")), getValue(request, Value.Str("correlationId")), Value.Null))
    }
    addElementToObject(headers, getValue(HEADER_NAMES, Value.Str("DPOP")), invokeMethod((dpopProofGenerator), "generateTokenProof", listOf(Value.from(run {
        val m212 = Value.mapNew()
        setValue(m212, Value.Str("tokenEndpoint"), Value.from(tokenEndpoint.clone()))
        m212
    }), Value.from(keyId), Value.from(getValue(request, Value.Str("correlationId"))))))
}

/**
 * * Creates query string for the /token request
 * * @param request
 */
public fun createTokenQueryParameters(request: Value, clientId: Value, redirectUri: Value, performanceClient: Value): Value {
    val parameters = Value.mapNew()
    if (isTrue(getValue(request, Value.Str("embeddedClientId")))) {
        addBrokerParameters(parameters, clientId, redirectUri)
    }
    if (isTrue(getValue(request, Value.Str("extraQueryParameters")))) {
        addExtraParameters(parameters, getValue(request, Value.Str("extraQueryParameters")))
    }
    addCorrelationId(parameters, getValue(request, Value.Str("correlationId")))
    instrumentBrokerParams(parameters, getValue(request, Value.Str("correlationId")), performanceClient)
    return mapToQueryString(parameters)
}

/**
 * * Http post to token endpoint
 * * @param tokenEndpoint
 * * @param queryString
 * * @param headers
 * * @param thumbprint
 * * @internal
 */
public fun executePostToTokenEndpoint(tokenEndpoint: Value, queryString: Value, headers: Value, thumbprint: Value, correlationId: Value, cacheManager: Value, networkClient: Value, logger: Value, performanceClient: Value, serverTelemetryManager: Value): Value {
    var response: Value =
        sendPostRequest(thumbprint, tokenEndpoint, run {
            val m213 = Value.mapNew()
            setValue(m213, Value.Str("body"), Value.from(queryString.clone()))
            setValue(m213, Value.Str("headers"), Value.from(headers.clone()))
            m213
        }, correlationId, cacheManager, networkClient, logger, performanceClient)
    if (isTrue(serverTelemetryManager) && isLessThan(getValue(response, Value.Str("status")), Value.Int(500L)) && !isEqual(getValue(response, Value.Str("status")), Value.Int(429L))) {
        // Telemetry data successfully logged by server, clear Telemetry cache
        invokeMethod((serverTelemetryManager), "clearTelemetryCache", listOf())
    }
    return response
}

/**
 * * Wraps sendPostRequestAsync with necessary preflight and postflight logic
 * * @param thumbprint - Request thumbprint for throttling
 * * @param tokenEndpoint - Endpoint to make the POST to
 * * @param options - Body and Headers to include on the POST request
 * * @param correlationId - CorrelationId for telemetry
 * * @param cacheManager - Cache manager instance
 * * @param networkClient - Network module instance
 * * @param logger - Logger instance
 * * @param performanceClient - Performance client instance
 * * @internal
 */
public fun sendPostRequest(thumbprint: Value, tokenEndpoint: Value, options: Value, correlationId: Value, cacheManager: Value, networkClient: Value, logger: Value, performanceClient: Value): Value {
    ThrottlingUtils.preProcess(cacheManager, thumbprint, correlationId)
    var response: Value = Value.Null
    val tryResult =
        tsTry({
            response = invokeMethod((networkClient), "sendPostRequestAsync", listOf(Value.from(tokenEndpoint), Value.from(run {
                val m216 = Value.mapNew()
                mergeObject(m216, (options))
                setValue(m216, Value.Str("correlationId"), Value.from(correlationId.clone()))
                setValue(m216, Value.Str("performanceClient"), Value.from(performanceClient.clone()))
                m216
            })))
            var responseHeaders: Value =
                normalizeResponseHeaders(run {
                    val orL = Value.from(getValue(response, Value.Str("headers")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.mapNew())
                    }
                })
            response = run {
                val m219 = Value.mapNew()
                mergeObject(m219, (response))
                setValue(m219, Value.Str("headers"), Value.from(responseHeaders.clone()))
                m219
            }
            performanceClient.addFields(run {
                val m220 = Value.mapNew()
                setValue(m220, Value.Str("refreshTokenSize"), Value.from(run {
                    val orL1 = Value.from(Value.Int(getValue(getValue(response, Value.Str("body")), Value.Str("refresh_token")).len().toLong()))
                    if (isTrue(orL1)) {
                        orL1
                    } else {
                        Value.from(Value.Int(0L))
                    }
                }))
                setValue(m220, Value.Str("httpVerToken"), Value.from(run {
                    val orL2 = Value.from(getValue(responseHeaders, getValue(HEADER_NAMES, Value.Str("X_MS_HTTP_VERSION"))))
                    if (isTrue(orL2)) {
                        orL2
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                setValue(m220, Value.Str("requestId"), Value.from(run {
                    val orL3 = Value.from(getValue(responseHeaders, getValue(HEADER_NAMES, Value.Str("X_MS_REQUEST_ID"))))
                    if (isTrue(orL3)) {
                        orL3
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                m220
            }, correlationId)
        })
    if (tryResult != null) {
        val tryErr = tryResult
        val e: Value = tryErr.clone()
        if (isTrue(isInstance(e, Value.Str("NetworkError")))) {
            var responseHeaders: Value =
                (if (isTrue(getValue(e, Value.Str("responseHeaders")))) {
                    normalizeResponseHeaders(getValue(e, Value.Str("responseHeaders")))
                } else {
                    Value.Null
                })
            if (isTrue(responseHeaders)) {
                performanceClient.addFields(run {
                    val m222 = Value.mapNew()
                    setValue(m222, Value.Str("httpVerToken"), Value.from(run {
                        val orL = Value.from(getValue(responseHeaders, getValue(HEADER_NAMES, Value.Str("X_MS_HTTP_VERSION"))))
                        if (isTrue(orL)) {
                            orL
                        } else {
                            Value.from(Value.Str(""))
                        }
                    }))
                    setValue(m222, Value.Str("requestId"), Value.from(run {
                        val orL1 = Value.from(getValue(responseHeaders, getValue(HEADER_NAMES, Value.Str("X_MS_REQUEST_ID"))))
                        if (isTrue(orL1)) {
                            orL1
                        } else {
                            Value.from(Value.Str(""))
                        }
                    }))
                    setValue(m222, Value.Str("contentTypeHeader"), Value.from(run {
                        val orL2 = Value.from(getResponseHeader(responseHeaders, getValue(HEADER_NAMES, Value.Str("CONTENT_TYPE"))))
                        if (isTrue(orL2)) {
                            orL2
                        } else {
                            Value.from(Value.Null)
                        }
                    }))
                    setValue(m222, Value.Str("contentLengthHeader"), Value.from(run {
                        val orL3 = Value.from(getResponseHeader(responseHeaders, getValue(HEADER_NAMES, Value.Str("CONTENT_LENGTH"))))
                        if (isTrue(orL3)) {
                            orL3
                        } else {
                            Value.from(Value.Null)
                        }
                    }))
                    setValue(m222, Value.Str("httpStatus"), Value.from(getValue(e, Value.Str("httpStatus"))))
                    m222
                }, correlationId)
            }
            jsThrow(getValue(e, Value.Str("error")))
        }
        if (isTrue(isInstance(e, AuthError))) {
            jsThrow(e)
        } else {
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("networkError")), correlationId, Value.Null))
        }
    }
    ThrottlingUtils.postProcess(cacheManager, thumbprint, response, correlationId)
    return response
}

public val TOKEN_NS: Value = Value.mapNew()
