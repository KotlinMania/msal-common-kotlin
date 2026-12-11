// port-lint: source error/JoseHeaderErrorCodes.rs
package io.github.kotlinmania.msal.common.error.joseheadererrorcodes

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
public val MISSING_KID_ERROR: Value = Value.Str("missing_kid_error")

public val MISSING_ALG_ERROR: Value = Value.Str("missing_alg_error")

public val MISSING_JWK_ERROR: Value = Value.Str("missing_jwk_error")

public val INVALID_JWK_ERROR: Value = Value.Str("invalid_jwk_error")

public val JOSE_HEADER_ERROR_CODES_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("missingKidError"), Value.from(MISSING_KID_ERROR.clone()))
        setValue(m, Value.Str("missingAlgError"), Value.from(MISSING_ALG_ERROR.clone()))
        setValue(m, Value.Str("missingJwkError"), Value.from(MISSING_JWK_ERROR.clone()))
        setValue(m, Value.Str("invalidJwkError"), Value.from(INVALID_JWK_ERROR.clone()))
        m
    }
