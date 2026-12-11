// port-lint: source network/INetworkModule.rs
package io.github.kotlinmania.msal.common.network.inetworkmodule

import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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
 * * Options allowed by network request APIs.
 */
public typealias NetworkRequestOptions = Value

/**
 * * Client network interface to send backend requests.
 * * @interface
 */
public interface INetworkModule {
    public fun sendGetRequestAsync(url: RustAllocString, options: Value, timeout: Double?): Value

    public fun sendPostRequestAsync(url: RustAllocString, options: Value): Value
}

public val STUBBED_NETWORK_MODULE: Value =
    run {
        val m193 = Value.mapNew()
        setValue(m193, Value.Str("sendGetRequestAsync"), Value.from(closure@{
            return@closure Promise.reject(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
        }))
        setValue(m193, Value.Str("sendPostRequestAsync"), Value.from(closure1@{
            return@closure1 Promise.reject(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
        }))
        m193
    }
