// port-lint: source crypto/ICrypto.rs
package io.github.kotlinmania.msal.common.crypto.icrypto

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
 * * PKCE code verifier and challenge pair used by authorization code flows.
 */
public typealias PkceCodes = Value

/**
 * * Parameters used by crypto implementations to build signed HTTP request
 * * proof-of-possession tokens.
 */
public typealias SignedHttpRequestParameters = Value

/**
 * * Shared JOSE algorithm literals used by MSAL package internals.
 * * @internal
 */
public val JSON_WEB_TOKEN_ALGORITHMS: Value =
    run {
        val m138 = Value.mapNew()
        setValue(m138, Value.Str("ES256"), Value.from(Value.Str("ES256")))
        setValue(m138, Value.Str("RS256"), Value.from(Value.Str("RS256")))
        m138
    }

/**
 * * Interface for crypto functions used by library
 */
public interface ICrypto {
    public fun createNewGuid(): RustAllocString

    public fun base64Encode(input: RustAllocString): RustAllocString

    public fun base64Decode(input: RustAllocString): RustAllocString

    public fun base64UrlEncode(input: RustAllocString): RustAllocString

    public fun encodeKid(inputKid: RustAllocString): RustAllocString

    public fun removeTokenBindingKey(kid: RustAllocString, correlationId: RustAllocString)

    public fun clearKeystore(correlationId: RustAllocString): Boolean

    public fun signTokenBindingJwt(header: Value, payload: Value, kid: RustAllocString, correlationId: RustAllocString): RustAllocString

    public fun hashString(plainText: RustAllocString): RustAllocString
}

/**
 * * Default crypto implementation used when a platform-specific implementation has
 * * not been provided.
 */
public val DEFAULT_CRYPTO_IMPLEMENTATION: Value =
    run {
        val m139 = Value.mapNew()
        setValue(m139, Value.Str("createNewGuid"), Value.from({
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
        }))
        setValue(m139, Value.Str("base64Decode"), Value.from({
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
        }))
        setValue(m139, Value.Str("base64Encode"), Value.from({
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
        }))
        setValue(m139, Value.Str("base64UrlEncode"), Value.from({
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
        }))
        setValue(m139, Value.Str("encodeKid"), Value.from({
            jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("methodNotImplemented")), Value.Str(""), Value.Null))
        }))
        setValue(m139, Value.Str("removeTokenBindingKey"), Value.Null)
        setValue(m139, Value.Str("clearKeystore"), Value.Null)
        setValue(m139, Value.Str("signTokenBindingJwt"), Value.Null)
        setValue(m139, Value.Str("hashString"), Value.Null)
        m139
    }
