// port-lint: source authority/ProtocolMode.rs
package io.github.kotlinmania.msal.common.authority.protocolmode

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
 * * Protocol modes supported by MSAL.
 */
public val PROTOCOL_MODE: Value =
    run {
        val m52 = Value.mapNew()
        setValue(m52, Value.Str("AAD"), Value.from(Value.Str("AAD")))
        setValue(m52, Value.Str("OIDC"), Value.from(Value.Str("OIDC")))
        setValue(m52, Value.Str("EAR"), Value.from(Value.Str("EAR")))
        m52
    }
