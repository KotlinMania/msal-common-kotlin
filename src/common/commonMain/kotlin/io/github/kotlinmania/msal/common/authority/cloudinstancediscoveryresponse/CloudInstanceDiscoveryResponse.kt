// port-lint: source authority/CloudInstanceDiscoveryResponse.rs
package io.github.kotlinmania.msal.common.authority.cloudinstancediscoveryresponse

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
 * * The OpenID Configuration Endpoint Response type. Used by the authority class to get relevant OAuth endpoints.
 */
public typealias CloudInstanceDiscoveryResponse = Value

public fun isCloudInstanceDiscoveryResponse(response: Value): Value =
    (run {
        val andL = Value.from(response.hasOwnProperty(Value.Str("tenant_discovery_endpoint")))
        if (isTrue(andL)) {
            Value.from(response.hasOwnProperty(Value.Str("metadata")))
        } else {
            andL
        }
    })
