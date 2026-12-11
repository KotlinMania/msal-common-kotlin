// port-lint: source error/CacheErrorCodes.rs
package io.github.kotlinmania.msal.common.error.cacheerrorcodes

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
public val CACHE_QUOTA_EXCEEDED: Value = Value.Str("cache_quota_exceeded")

public val CACHE_ERROR_UNKNOWN: Value = Value.Str("cache_error_unknown")

public val CACHE_ERROR_CODES_NS: Value =
    run {
        val m = Value.mapNew()
        setValue(m, Value.Str("cacheQuotaExceeded"), Value.from(CACHE_QUOTA_EXCEEDED.clone()))
        setValue(m, Value.Str("cacheErrorUnknown"), Value.from(CACHE_ERROR_UNKNOWN.clone()))
        m
    }
