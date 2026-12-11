// port-lint: source error/AuthErrorCodes.rs
package io.github.kotlinmania.msal.common.error.autherrorcodes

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
 * * AuthErrorMessage class containing string constants used by error codes and messages.
 */
public val UNEXPECTED_ERROR: Value = Value.Str("unexpected_error")

public val POST_REQUEST_FAILED: Value = Value.Str("post_request_failed")

public val AUTH_ERROR_CODES_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("unexpectedError"), Value.from(UNEXPECTED_ERROR.clone()))
        setValue(m, Value.Str("postRequestFailed"), Value.from(POST_REQUEST_FAILED.clone()))
        m
    }
