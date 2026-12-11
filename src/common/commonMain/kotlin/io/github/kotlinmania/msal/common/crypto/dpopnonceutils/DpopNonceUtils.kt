// port-lint: source crypto/DpopNonceUtils.rs
package io.github.kotlinmania.msal.common.crypto.dpopnonceutils

import io.github.kotlinmania.msal.common.error.clientconfigurationerror.createClientConfigurationError
import io.github.kotlinmania.msal.common.error.clientconfigurationerrorcodes.CLIENT_CONFIGURATION_ERROR_CODES_NS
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
 * * Validates that a DPoP nonce is a non-empty string and returns the opaque
 * * value unchanged.
 * * @internal
 */
public fun validateDpopNonce(nonce: Value, correlationId: Value): Value {
    var correlationId1 = correlationId
    if (isNull(correlationId1)) {
        correlationId1 = Value.from(Value.Str(""))
    }
    if (
        !when (nonce) {
            is Value.Str -> true
            else -> false
        } || isEqual(Value.Int(nonce.len().toLong()), Value.Int(0L))
    ) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidDpopNonce")), correlationId1))
    }
    return nonce
}

/**
 * * Returns the normalized HTTPS origin used to scope a resource-server nonce.
 * * @internal
 */
public fun canonicalizeDpopResourceServer(resourceRequestUri: Value, correlationId: Value): Value {
    var correlationId1 = correlationId
    if (isNull(correlationId1)) {
        correlationId1 = Value.from(Value.Str(""))
    }
    if (
        !when (resourceRequestUri) {
            is Value.Str -> true
            else -> false
        } || !isTrue(Value.Str("/^https:\\/\\//i").test(resourceRequestUri))
    ) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidDpopHtu")), correlationId1))
    }
    var parsedUrl: Value = Value.Null
    val tryResult =
        tsTry({
            parsedUrl = Value.urlNew(listOf(Value.from(resourceRequestUri)))
        })
    if (tryResult != null) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidDpopHtu")), correlationId1))
    }
    if (!isEqual(getValue(parsedUrl, Value.Str("protocol")), Value.Str("https:")) || isEqual(getValue(parsedUrl, Value.Str("origin")), Value.Str("null")) || !isTrue(getValue(parsedUrl, Value.Str("hostname"))) || isTrue(getValue(parsedUrl, Value.Str("username"))) || isTrue(getValue(parsedUrl, Value.Str("password")))) {
        jsThrow(createClientConfigurationError(getValue(CLIENT_CONFIGURATION_ERROR_CODES_NS, Value.Str("invalidDpopHtu")), correlationId1))
    }
    return getValue(parsedUrl, Value.Str("origin"))
}
