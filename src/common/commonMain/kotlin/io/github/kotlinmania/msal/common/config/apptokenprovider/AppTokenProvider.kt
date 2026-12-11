// port-lint: source config/AppTokenProvider.rs
package io.github.kotlinmania.msal.common.config.apptokenprovider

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
 * * Extensibility interface, which allows the app developer to return a token, based on the passed-in parameters, instead of fetching tokens from
 * * the Identity Provider (AAD).
 * * Developers need to construct and return an AppTokenProviderResult object back to MSAL. MSAL will cache the token response
 * * in the same way it would do if the result were comming from AAD.
 * * This extensibility point is only defined for the clientCredential flow, i.e. acquireTokenByClientCredential and
 * * meant for Azure SDK to enhance Managed Identity support.
 */
public open class IAppTokenProvider(
    public var tsData: Value,
) {
    public open fun clone(): IAppTokenProvider = IAppTokenProvider(tsData)

    override fun toString(): String = "IAppTokenProvider(tsData=$tsData)"

    public companion object
}

/**
 * * Input object for the IAppTokenProvider extensiblity. MSAL will create this object, which can be used
 * * to help create an AppTokenProviderResult.
 * *
 * * - correlationId           - the correlation Id associated with the request
 * * - tenantId                - the tenant Id for which the token must be provided
 * * - scopes                  - the scopes for which the token must be provided
 * * - claims                  - any extra claims that the token must satisfy
 */
public typealias AppTokenProviderParameters = Value

/**
 * * Output object for IAppTokenProvider extensiblity.
 * *
 * * - accessToken            - the actual access token, typically in JWT format, that satisfies the request data AppTokenProviderParameters
 * * - expiresInSeconds       - how long the tokens has before expiry, in seconds. Similar to the "expiresIn" field in an AAD token response.
 * * - refreshInSeconds       - how long the token has before it should be proactively refreshed. Similar to the "refreshIn" field in an AAD token response.
 */
public typealias AppTokenProviderResult = Value
