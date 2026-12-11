// port-lint: source account/ClientInfo.rs
package io.github.kotlinmania.msal.common.account.clientinfo

import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.utils.constants.CONSTANTS_NS
import io.github.kotlinmania.rustlang.core.slice.asArray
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
 * * Client info object which consists of:
 * * uid: user id
 * * utid: tenant id
 * * xmsTdbr: optional, only for non-US tenants
 */
public typealias ClientInfo = Value

/**
 * * Function to build a client info object from server clientInfo string
 * * @param rawClientInfo
 * * @param crypto
 */
public fun buildClientInfo(rawClientInfo: Value, base64Decode: Value): Value {
    if (!isTrue(rawClientInfo)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("clientInfoEmptyError")), Value.Str(""), Value.Null))
    }
    var tryRet2: Value = Value.Null
    var tryDidRet2: Boolean = false
    val tryResult =
        tsTry(closure@{
            var decodedClientInfo: Value = base64Decode(rawClientInfo)
            tryRet2 = Value.from(jsonParse(decodedClientInfo))
            tryDidRet2 = true
            return@closure Value.Null
        })
    if (tryResult != null) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("clientInfoDecodingError")), Value.Str(""), Value.Null))
    }
    if (tryDidRet2) {
        return tryRet2
    }
    return Value.Null
}

/**
 * * Function to build a client info object from cached homeAccountId string
 * * @param homeAccountId
 */
public fun buildClientInfoFromHomeAccountId(homeAccountId: Value): Value {
    if (!isTrue(homeAccountId)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("clientInfoDecodingError")), Value.Str(""), Value.Null))
    }
    val clientInfoParts: Value = split(homeAccountId, getValue(CONSTANTS_NS, Value.Str("CLIENT_INFO_SEPARATOR")))
    return run {
        val m15 = Value.mapNew()
        setValue(m15, Value.Str("uid"), Value.from(((clientInfoParts
            .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)))
        setValue(m15, Value.Str("utid"), Value.from((if (isLessThan(Value.Int(clientInfoParts.len().toLong()), Value.Int(2L))) {
            Value.Str("")
        } else {
            ((clientInfoParts
                .asArray())?.let({ arr -> arr.get(1) }) ?: Value.Null)
        })))
        m15
    }
}
