// port-lint: source response/ServerAuthorizationTokenResponse.rs
package io.github.kotlinmania.msal.common.response.serverauthorizationtokenresponse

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
 * * Deserialized response object from server authorization code request.
 * * - tokenType: Indicates the token type value. Can be either Bearer or pop.
 * * - scope: The scopes that the accessToken is valid for.
 * * - expiresIn: How long the access token is valid (in seconds).
 * * - refreshIn: Duration afer which a token should be renewed, regardless of expiration.
 * * - extExpiresIn: How long the access token is valid (in seconds) if the server isn't responding.
 * * - accessToken: The requested access token. The app can use this token to authenticate to the secured resource, such as a web API.
 * * - refreshToken: An OAuth 2.0 refresh token. The app can use this token acquire additional access tokens after the current access token expires.
 * * - idToken: A JSON Web Token (JWT). The app can decode the segments of this token to request information about the user who signed in.
 * * - keyId: A string that uniquely identifies a public key that the request is bound to.
 * *
 * * In case of error:
 * * - error: An error code string that can be used to classify types of errors that occur, and can be used to react to errors.
 * * - errorDescription: A specific error message that can help a developer identify the root cause of an authentication error.
 * * - errorCodes: A list of STS-specific error codes that can help in diagnostics.
 * * - timestamp: The time at which the error occurred.
 * * - traceId: A unique identifier for the request that can help in diagnostics.
 * * - correlationId: A unique identifier for the request that can help in diagnostics across components.
 * * - status: the network request's response status
 */
public typealias ServerAuthorizationTokenResponse = Value
