// port-lint: source utils/ProtocolUtils.rs
package io.github.kotlinmania.msal.common.utils.protocolutils

import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.msal.common.utils.constants.RESOURCE_DELIM
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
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
 * * Appends user state with random guid, or returns random guid.
 * * @param cryptoObj
 * * @param userState
 * * @param meta
 * * @param correlationId
 */
public fun setRequestState(cryptoObj: Value, userState: Value, meta: Value, correlationId: Value): Value {
    val libraryState: Value = generateLibraryState(cryptoObj, correlationId, meta)
    return (if (isTrue(userState)) {
        Value.strFrom(RustAllocString.from("$libraryState$RESOURCE_DELIM$userState"))
    } else {
        libraryState.clone()
    })
}

/**
 * * Generates the state value used by the common library.
 * * @param cryptoObj
 * * @param correlationId
 * * @param meta
 */
public fun generateLibraryState(cryptoObj: Value, correlationId: Value, meta: Value): Value {
    if (!isTrue(cryptoObj)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("noCryptoObject")), correlationId, Value.Null))
    }
    // Create a state object containing a unique id and the timestamp of the request creation
    var stateObj: Value = run {
        val m343 = Value.mapNew()
        setValue(m343, Value.Str("id"), Value.from(invokeMethod((cryptoObj), "createNewGuid", listOf())))
        m343
    }
    if (isTrue(meta)) {
        setValue(stateObj, Value.Str("meta"), meta)
    }
    val stateString: Value = jsonStringify(stateObj)
    return invokeMethod((cryptoObj), "base64Encode", listOf(Value.from(stateString)))
}

/**
 * * Parses the state into the RequestStateObject, which contains the LibraryState info and the state passed by the user.
 * * @param base64Decode
 * * @param state
 * * @param correlationId
 */
public fun parseRequestState(base64Decode: Value, state: Value, correlationId: Value): Value {
    if (!isTrue(base64Decode)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("noCryptoObject")), correlationId, Value.Null))
    }
    if (!isTrue(state)) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("invalidState")), correlationId, Value.Null))
    }
    var tryRet14: Value = Value.Null
    var tryDidRet14: Boolean = false
    val tryResult =
        tsTry(closure@{
            // Split the state between library state and user passed state and decode them separately
            var splitState: Value = split(state, RESOURCE_DELIM)
            var libraryState: Value =
                ((splitState
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
            var userState: Value =
                (if (isGreaterThan(Value.Int(splitState.len().toLong()), Value.Int(1L))) {
                    join(slice(splitState, Value.Int(1L), Value.Null), RESOURCE_DELIM)
                } else {
                    Value.Str("")
                })
            var libraryStateString: Value = base64Decode(libraryState)
            var libraryStateObj: Value = jsonParse(libraryStateString)
            tryRet14 = Value.from(run {
                val m344 = Value.mapNew()
                setValue(m344, Value.Str("userRequestState"), Value.from(run {
                    val orL = Value.from(userState)
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.Str(""))
                    }
                }))
                setValue(m344, Value.Str("libraryState"), Value.from(libraryStateObj.clone()))
                m344
            })
            tryDidRet14 = true
            return@closure Value.Null
        })
    if (tryResult != null) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("invalidState")), correlationId, Value.Null))
    }
    if (tryDidRet14) {
        return tryRet14
    }
    return Value.Null
}

public val PROTOCOL_UTILS_NS: Value = Value.mapNew()
