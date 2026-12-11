// port-lint: source error/InteractionRequiredAuthErrorCodes.rs
package io.github.kotlinmania.msal.common.error.interactionrequiredautherrorcodes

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

//
// Copyright (c) Microsoft Corporation. All rights reserved.
// Licensed under the MIT License.
//

/**
 * * MSAL-defined interaction required error code indicating no tokens are found in cache.
 * * @public
 */
public val NO_TOKENS_FOUND: Value = Value.Str("no_tokens_found")

/**
 * * MSAL-defined error code indicating a native account is unavailable on the platform.
 * * @public
 */
public val NATIVE_ACCOUNT_UNAVAILABLE: Value = Value.Str("native_account_unavailable")

/**
 * * MSAL-defined error code indicating the refresh token has expired and user interaction is needed.
 * * @public
 */
public val REFRESH_TOKEN_EXPIRED: Value = Value.Str("refresh_token_expired")

/**
 * * MSAL-defined error code indicating UI/UX is not allowed (e.g., blocked by policy), requiring alternate interaction.
 * * @public
 */
public val UI_NOT_ALLOWED: Value = Value.Str("ui_not_allowed")

/**
 * * Server-originated error code indicating interaction is required to complete the request.
 * * @public
 */
public val INTERACTION_REQUIRED: Value = Value.Str("interaction_required")

/**
 * * Server-originated error code indicating user consent is required.
 * * @public
 */
public val CONSENT_REQUIRED: Value = Value.Str("consent_required")

/**
 * * Server-originated error code indicating user login is required.
 * * @public
 */
public val LOGIN_REQUIRED: Value = Value.Str("login_required")

/**
 * * Server-originated error code indicating the token is invalid or corrupted.
 * * @public
 */
public val BAD_TOKEN: Value = Value.Str("bad_token")

/**
 * * Server-originated error code indicating the user is in an interrupted state and interaction is required.
 * * @public
 */
public val INTERRUPTED_USER: Value = Value.Str("interrupted_user")

public val INTERACTION_REQUIRED_AUTH_ERROR_CODES_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("noTokensFound"), Value.from(NO_TOKENS_FOUND.clone()))
        setValue(m, Value.Str("nativeAccountUnavailable"), Value.from(NATIVE_ACCOUNT_UNAVAILABLE.clone()))
        setValue(m, Value.Str("refreshTokenExpired"), Value.from(REFRESH_TOKEN_EXPIRED.clone()))
        setValue(m, Value.Str("uiNotAllowed"), Value.from(UI_NOT_ALLOWED.clone()))
        setValue(m, Value.Str("interactionRequired"), Value.from(INTERACTION_REQUIRED.clone()))
        setValue(m, Value.Str("consentRequired"), Value.from(CONSENT_REQUIRED.clone()))
        setValue(m, Value.Str("loginRequired"), Value.from(LOGIN_REQUIRED.clone()))
        setValue(m, Value.Str("badToken"), Value.from(BAD_TOKEN.clone()))
        setValue(m, Value.Str("interruptedUser"), Value.from(INTERRUPTED_USER.clone()))
        m
    }
