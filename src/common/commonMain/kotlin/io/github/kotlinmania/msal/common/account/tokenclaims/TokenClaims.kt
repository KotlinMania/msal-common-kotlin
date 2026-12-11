// port-lint: source account/TokenClaims.rs
package io.github.kotlinmania.msal.common.account.tokenclaims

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
 * * Type which describes Id Token claims known by MSAL.
 */
public typealias TokenClaims = Value

/**
 * * Gets tenantId from available ID token claims to set as credential realm with the following precedence:
 * * 1. tid - if the token is acquired from an Azure AD tenant tid will be present
 * * 2. tfp - if the token is acquired from a modern B2C tenant tfp should be present
 * * 3. acr - if the token is acquired from a legacy B2C tenant acr should be present
 * * Downcased to match the realm case-insensitive comparison requirements
 * * @param idTokenClaims
 * * @returns
 */
public fun getTenantIdFromIdTokenClaims(idTokenClaims: Value): Value {
    if (isTrue(idTokenClaims)) {
        var tenantId: Value = run {
            val orL = Value.from(isTrue(getValue(idTokenClaims, Value.Str("tid"))) || isTrue(getValue(idTokenClaims, Value.Str("tfp"))))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(idTokenClaims, Value.Str("acr")))
            }
        }
        return run {
            val orL1 = Value.from(tenantId)
            if (isTrue(orL1)) {
                orL1
            } else {
                Value.from(Value.Null)
            }
        }
    }
    return Value.Null
}
