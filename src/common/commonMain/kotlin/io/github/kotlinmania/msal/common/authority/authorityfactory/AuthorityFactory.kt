// port-lint: source authority/AuthorityFactory.rs
package io.github.kotlinmania.msal.common.authority.authorityfactory

import io.github.kotlinmania.msal.common.authority.authority.Authority
import io.github.kotlinmania.msal.common.authority.authority.formatAuthorityUri
import io.github.kotlinmania.msal.common.error.clientautherror.createClientAuthError
import io.github.kotlinmania.msal.common.error.clientautherrorcodes.CLIENT_AUTH_ERROR_CODES_NS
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
 * * Create an authority object of the correct type based on the url
 * * Performs basic authority validation - checks to see if the authority is of a valid type (i.e. aad, b2c, adfs)
 * *
 * * Also performs endpoint discovery.
 * *
 * * @param authorityUri
 * * @param networkClient
 * * @param cacheManager
 * * @param authorityOptions
 * * @param logger
 * * @param correlationId
 * * @param performanceClient
 * * @internal
 */
public fun createDiscoveredInstance(authorityUri: Value, networkClient: Value, cacheManager: Value, authorityOptions: Value, logger: Value, correlationId: Value, performanceClient: Value): Value {
    val authorityUriFinal: Value = Authority.transformCIAMAuthority(formatAuthorityUri(authorityUri), correlationId)
    // Initialize authority and perform discovery endpoint check.
    var acquireTokenAuthority =
        Authority.new(listOf(
            Value.from(authorityUriFinal),
            Value.from(networkClient),
            Value.from(cacheManager),
            Value.from(authorityOptions),
            Value.from(logger),
            Value.from(correlationId),
            Value.from(performanceClient),
        ))
    var tryRet7: Value = Value.Null
    var tryDidRet7: Boolean = false
    val tryResult =
        tsTry(closure@{
            invokeMethod((acquireTokenAuthority), "resolveEndpointsAsync", listOf())
            tryRet7 = Value.from(acquireTokenAuthority)
            tryDidRet7 = true
            return@closure Value.Null
        })
    if (tryResult != null) {
        jsThrow(createClientAuthError(getValue(CLIENT_AUTH_ERROR_CODES_NS, Value.Str("endpointResolutionError")), correlationId, Value.Null))
    }
    if (tryDidRet7) {
        return tryRet7
    }
    return Value.Null
}

public val AUTHORITY_FACTORY_NS: Value = Value.mapNew()
