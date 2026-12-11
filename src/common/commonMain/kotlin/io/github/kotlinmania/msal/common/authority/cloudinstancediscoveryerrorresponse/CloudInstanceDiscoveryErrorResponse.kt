// port-lint: source authority/CloudInstanceDiscoveryErrorResponse.rs
package io.github.kotlinmania.msal.common.authority.cloudinstancediscoveryerrorresponse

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
 * * The OpenID Configuration Endpoint Response type. Used by the authority class to get relevant OAuth endpoints.
 */
public typealias CloudInstanceDiscoveryErrorResponse = Value

public fun isCloudInstanceDiscoveryErrorResponse(response: Value): Value =
    (run {
        val andL = Value.from(response.hasOwnProperty(Value.Str("error")))
        if (isTrue(andL)) {
            Value.from(response.hasOwnProperty(Value.Str("error_description")))
        } else {
            andL
        }
    })
