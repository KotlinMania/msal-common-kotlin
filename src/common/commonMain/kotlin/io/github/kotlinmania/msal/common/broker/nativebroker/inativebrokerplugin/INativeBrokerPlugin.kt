// port-lint: source broker/nativeBroker/INativeBrokerPlugin.rs
package io.github.kotlinmania.msal.common.broker.nativebroker.inativebrokerplugin

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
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

public open class INativeBrokerPlugin(
    public var isBrokerAvailable: Boolean,
    public var tsData: Value,
) {
    public open fun clone(): INativeBrokerPlugin = INativeBrokerPlugin(isBrokerAvailable, tsData)

    override fun toString(): String = "INativeBrokerPlugin(isBrokerAvailable=$isBrokerAvailable, tsData=$tsData)"

    public companion object
}

public interface INativeBrokerPluginMethods {
    public fun setLogger(loggerOptions: Value)

    public fun getAccountById(accountId: RustAllocString, correlationId: RustAllocString): Value

    public fun getAllAccounts(clientId: RustAllocString, correlationId: RustAllocString): Vec<Value, Global>

    public fun acquireTokenSilent(request: Value): Value

    public fun acquireTokenInteractive(request: Value, windowHandle: Vec<UByte, Global>?): Value

    public fun signOut(request: Value)
}
