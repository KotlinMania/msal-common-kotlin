// port-lint: source crypto/ITokenBindingKeyManager.rs
package io.github.kotlinmania.msal.common.crypto.itokenbindingkeymanager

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
 * * Parameters used by token-binding key managers to provision browser-managed
 * * token-binding keys. Callers own the protocol policy (key type and JOSE
 * * algorithm); implementations generate, store, retrieve, and use the requested
 * * key material by key identifier.
 */
public typealias TokenBindingKeyProvisioningParameters = Value

/**
 * * Internal key lifecycle abstraction for browser token-binding keys.
 * * @internal
 */
public interface ITokenBindingKeyManager {
    public fun provisionTokenBindingKey(request: Value): RustAllocString

    public fun removeTokenBindingKey(kid: RustAllocString, correlationId: RustAllocString)

    public fun hasTokenBindingKey(kid: RustAllocString, correlationId: RustAllocString): Boolean

    public fun isTokenBindingKeyPersisted(kid: RustAllocString, correlationId: RustAllocString): Boolean

    public fun getTokenBindingPublicKeyJwk(kid: RustAllocString, correlationId: RustAllocString): Value
}

/**
 * * Default token-binding key manager used when a platform-specific implementation
 * * has not been provided.
 * * @internal
 */
public val DEFAULT_TOKEN_BINDING_KEY_MANAGER: Value =
    run {
        val m140 = Value.mapNew()
        setValue(m140, Value.Str("provisionTokenBindingKey"), Value.Null)
        setValue(m140, Value.Str("removeTokenBindingKey"), Value.Null)
        setValue(m140, Value.Str("getTokenBindingPublicKeyJwk"), Value.Null)
        m140
    }
