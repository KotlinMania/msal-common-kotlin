// port-lint: source network/RequestThumbprint.rs
package io.github.kotlinmania.msal.common.network.requestthumbprint

import io.github.kotlinmania.msal.common.cache.utils.cachehelpers.serializeAttributeTokens
import io.github.kotlinmania.rustlang.core.clone.clone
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
 * * Type representing a unique request thumbprint.
 */
public typealias RequestThumbprint = Value

public fun getRequestThumbprint(clientId: Value, request: Value, homeAccountId: Value): Value =
    run {
        val m194 = Value.mapNew()
        setValue(m194, Value.Str("clientId"), Value.from(clientId.clone()))
        setValue(m194, Value.Str("authority"), Value.from(getValue(request, Value.Str("authority"))))
        setValue(m194, Value.Str("scopes"), Value.from(getValue(request, Value.Str("scopes"))))
        setValue(m194, Value.Str("homeAccountIdentifier"), Value.from(homeAccountId.clone()))
        setValue(m194, Value.Str("claims"), Value.from(getValue(request, Value.Str("claims"))))
        setValue(m194, Value.Str("authenticationScheme"), Value.from(getValue(request, Value.Str("authenticationScheme"))))
        setValue(m194, Value.Str("resourceRequestMethod"), Value.from(getValue(request, Value.Str("resourceRequestMethod"))))
        setValue(m194, Value.Str("resourceRequestUri"), Value.from(getValue(request, Value.Str("resourceRequestUri"))))
        setValue(m194, Value.Str("shrClaims"), Value.from(getValue(request, Value.Str("shrClaims"))))
        setValue(m194, Value.Str("sshKid"), Value.from(getValue(request, Value.Str("sshKid"))))
        setValue(m194, Value.Str("embeddedClientId"), Value.from(run {
            val orL = Value.from(getValue(request, Value.Str("embeddedClientId")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(getValue(getValue(request, Value.Str("extraParameters")), Value.Str("clientId")))
            }
        }))
        setValue(m194, Value.Str("resource"), Value.from(getValue(request, Value.Str("resource"))))
        setValue(m194, Value.Str("attributeTokens"), Value.from(serializeAttributeTokens(getValue(request, Value.Str("attributeTokens")))))
        m194
    }
