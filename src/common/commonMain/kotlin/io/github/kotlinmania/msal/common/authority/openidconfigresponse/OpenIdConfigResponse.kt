// port-lint: source authority/OpenIdConfigResponse.rs
package io.github.kotlinmania.msal.common.authority.openidconfigresponse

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
 * * Tenant Discovery Response which contains the relevant OAuth endpoints and data needed for authentication and authorization.
 */
public typealias OpenIdConfigResponse = Value

public fun isOpenIdConfigResponse(response: Value): Value =
    Value.from((run {
        val andL = Value.from(isTrue(response.hasOwnProperty(Value.Str("authorization_endpoint"))) && isTrue(response.hasOwnProperty(Value.Str("token_endpoint"))) && isTrue(response.hasOwnProperty(Value.Str("issuer"))))
        if (isTrue(andL)) {
            Value.from(response.hasOwnProperty(Value.Str("jwks_uri")))
        } else {
            andL
        }
    }))
