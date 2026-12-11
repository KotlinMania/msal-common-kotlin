// port-lint: source crypto/IDpopNonceProvider.rs
package io.github.kotlinmania.msal.common.crypto.idpopnonceprovider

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

//
// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.
//

/**
 * * Provides the latest resource-server DPoP nonce for proof generation.
 * * @internal
 */
public interface IDpopNonceProvider {
    public fun getDpopNonce(resourceRequestUri: RustAllocString, correlationId: RustAllocString?): RustAllocString?
}
