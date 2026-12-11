// port-lint: source account/AuthToken.rs
package io.github.kotlinmania.msal.common.account.authtoken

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
 * * Extract token by decoding the rawToken
 * *
 * * @param encodedToken
 */
public fun extractTokenClaims(encodedToken: Value, base64Decode: Value, correlationId: Value): Value {
    val jswPayload: Value = getJWSPayload(encodedToken, correlationId)
    var tryRet1: Value = Value.Null
    var tryDidRet1: Boolean = false
    val tryResult =
        tsTry(closure@{
            // base64Decode() should throw an error if there is an issue
            var base64Decoded: Value = base64Decode(jswPayload)
            tryRet1 = Value.from(jsonParse(base64Decoded))
            tryDidRet1 = true
            return@closure Value.Null
        })
    if (tryResult != null) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenParsingError")), correlationId, Value.Null))
    }
    if (tryDidRet1) {
        return tryRet1
    }
    return Value.Null
}

/**
 * * Check if the signinState claim contains "kmsi"
 * * @param idTokenClaims
 * * @returns
 */
public fun isKmsi(idTokenClaims: Value): Value {
    if (!isTrue(getValue(idTokenClaims, Value.Str("signin_state")))) {
        return Value.Bool(false)
    }
    val kmsiClaims: Value = Value.arrayFrom(listOf(Value.from(Value.Str("kmsi")), Value.from(Value.Str("dvc_dmjd"))))
    // There are some cases where kmsi may not be returned but persistent storage is still OK - allow dvcDmjd as well
    return getValue(idTokenClaims, Value.Str("signin_state")).some({ value: Value -> Value.Bool(contains(kmsiClaims, toLowerCase(trim(value)))) })
}

/**
 * * decode a JWT
 * *
 * * @param authToken
 */
public fun getJWSPayload(authToken: Value, correlationId: Value): Value {
    if (!isTrue(authToken)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("nullOrEmptyToken")), correlationId, Value.Null))
    }
    val tokenPartsRegex: Value = Value.Str("/^([^\\.\\s]*)\\.([^\\.\\s]+)\\.([^\\.\\s]*)\$/")
    val matches: Value = tokenPartsRegex.exec(authToken)
    if (!isTrue(matches) || isLessThan(getArrayLength(matches), Value.Int(4L))) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("tokenParsingError")), correlationId, Value.Null))
    }
    return getValue(matches, Value.Int(2L))
}

public val AUTH_TOKEN_NS: Value = Value.mapNew()
