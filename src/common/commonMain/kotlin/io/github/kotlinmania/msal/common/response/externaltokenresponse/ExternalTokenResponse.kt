// port-lint: source response/ExternalTokenResponse.rs
package io.github.kotlinmania.msal.common.response.externaltokenresponse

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
 * * Response object used for loading external tokens to cache.
 * * - tokenType: Indicates the token type value. The only type that Azure AD supports is Bearer.
 * * - scope: The scopes that the accessToken is valid for.
 * * - expiresIn: How long the access token is valid (in seconds).
 * * - idToken: A JSON Web Token (JWT). The app can decode the segments of this token to request information about the user who signed in.
 * * - refreshToken: An OAuth 2.0 refresh token. The app can use this token acquire additional access tokens after the current access token expires.
 * * - accessToken: The requested access token. The app can use this token to authenticate to the secured resource, such as a web API.
 * * - clientInfo: Client info object
 */
public typealias ExternalTokenResponse = Value
