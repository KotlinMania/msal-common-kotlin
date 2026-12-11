// port-lint: source network/ResponseHeaders.rs
package io.github.kotlinmania.msal.common.network.responseheaders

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
// Track only our normalized copies, never caller-owned mutable inputs.
public val NORMALIZED_HEADER_RECORDS: Value = Value.setNew()

/**
 * * Creates a lowercase-keyed snapshot without changing header values or the input.
 * * Reuses snapshots produced by this function to avoid repeated normalization.
 * * @internal
 */
public fun normalizeResponseHeaders(headers: Value): Value {
    if (isTrue(NORMALIZED_HEADER_RECORDS.has(headers))) {
        return headers
    }
    var normalized: Value =
        Object.fromEntries(
            Object.entries(headers).map({ p0: Value ->
                var name: Value = getValue(p0, Value.Int(0L))
                var value: Value = getValue(p0, Value.Int(1L))
                Value.arrayFrom(listOf(Value.from(toLowerCase(name)), Value.from(value)))
            }),
        )
    NORMALIZED_HEADER_RECORDS.add(normalized)
    return normalized
}

/**
 * * Reads a response header case-insensitively.
 * * Normalized snapshots are never scanned, even when a header is missing.
 * * @internal
 */
public fun getResponseHeader(headers: Value, name: Value): Value {
    val key: Value = toLowerCase(name)
    if (isTrue(headers.hasOwnProperty(key))) {
        return getValue(headers, key)
    }
    if (isTrue(NORMALIZED_HEADER_RECORDS.has(headers))) {
        return Value.Null
    }
    val headerName: Value = objectKeys(headers).find({ header: Value -> isEqual(toLowerCase(header), key) })
    return Value.from((if ((headerName == Value.Null)) {
        Value.Null
    } else {
        getValue(headers, headerName)
    }))
}
