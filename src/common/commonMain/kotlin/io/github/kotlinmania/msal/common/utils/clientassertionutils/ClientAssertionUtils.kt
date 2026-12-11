// port-lint: source utils/ClientAssertionUtils.rs
package io.github.kotlinmania.msal.common.utils.clientassertionutils

import io.github.kotlinmania.rustlang.core.clone.clone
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

public fun getClientAssertion(clientAssertion: Value, clientId: Value, tokenEndpoint: Value, fmiPath: Value): Value {
    if (
        when (clientAssertion) {
            is Value.Str -> true
            else -> false
        }
    ) {
        return clientAssertion
    } else {
        var config: Value = run {
            val m304 = Value.mapNew()
            setValue(m304, Value.Str("clientId"), Value.from(clientId.clone()))
            setValue(m304, Value.Str("tokenEndpoint"), Value.from(tokenEndpoint.clone()))
            setValue(m304, Value.Str("fmiPath"), Value.from(fmiPath.clone()))
            m304
        }
        return clientAssertion(config)
    }
    return Value.Null
}

public val CLIENT_ASSERTION_UTILS_NS: Value = Value.mapNew()
