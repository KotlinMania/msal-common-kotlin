// port-lint: source request/BaseAuthRequest.rs
package io.github.kotlinmania.msal.common.request.baseauthrequest

import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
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
 * * BaseAuthRequest
 */
public typealias BaseAuthRequest = Value

/**
 * * Helper to enforce resource parameter presence in token requests when isMcp is set in the configuration.
 * * If resource parameter is set in both the request and in extraQueryParameters or extraParameters, an error will be thrown.
 * * This is used for MCP flows.
 * * @param isMcp - Flag indicating if application is an MCP app, from configuration
 * * @param request - Auth request
 */
public fun enforceResourceParameter(isMcp: Value, request: Value) {
    if (!(isMcp.asBool() == true)) {
        return
    }
    if (isTrue(getValue(request, Value.Str("resource"))) && isTrue((isTrue(containsResourceParam(getValue(request, Value.Str("extraParameters")))) || isTrue(containsResourceParam(getValue(request, Value.Str("extraQueryParameters"))))))) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("misplacedResourceParam")), run {
            val orL = Value.from(getValue(request, Value.Str("correlationId")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.Str(""))
            }
        }, Value.Null))
    }
    if (!isTrue(getValue(request, Value.Str("resource")))) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("resourceParameterRequired")), run {
            val orL1 = Value.from(getValue(request, Value.Str("correlationId")))
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Str(""))
            }
        }, Value.Null))
    }
}

public fun containsResourceParam(params: Value): Value {
    if (!isTrue(params)) {
        return Value.Bool(false)
    }
    return params.hasOwnProperty(Value.Str("resource"))
}
