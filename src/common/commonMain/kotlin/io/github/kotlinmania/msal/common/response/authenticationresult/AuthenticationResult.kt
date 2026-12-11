// port-lint: source response/AuthenticationResult.rs
package io.github.kotlinmania.msal.common.response.authenticationresult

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
 * * Result returned from the authority's token endpoint.
 * * - uniqueId               - `oid` or `sub` claim from ID token
 * * - tenantId               - `tid` claim from ID token
 * * - scopes                 - Scopes that are validated for the respective token
 * * - account                - An account object representation of the currently signed-in user
 * * - idToken                - Id token received as part of the response
 * * - idTokenClaims          - MSAL-relevant ID token claims
 * * - accessToken            - Access token or SSH certificate received as part of the response
 * * - dpopProof              - DPoP proof JWT to send with the access token for resource requests
 * * - fromCache              - Boolean denoting whether token came from cache
 * * - expiresOn              - Javascript Date object representing relative expiration of access token
 * * - extExpiresOn           - Javascript Date object representing extended relative expiration of access token in case of server outage
 * * - refreshOn              - Javascript Date object representing relative time until an access token must be refreshed
 * * - state                  - Value passed in by user in request
 * * - familyId               - Family ID identifier, usually only used for refresh tokens
 * * - requestId              - Request ID returned as part of the response
 */
public typealias AuthenticationResult = Value
