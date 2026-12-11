// port-lint: source utils/TimeUtils.rs
package io.github.kotlinmania.msal.common.utils.timeutils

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
 * * Utility functions for managing date and time operations.
 *
 * * return the current time in Unix time (seconds).
 */
public fun nowSeconds(): Value = mathRound(divide(Value.dateNew(listOf()).getTime(), Value.Int(1000L)))

/**
 * * Converts JS Date object to seconds
 * * @param date Date
 */
public fun toSecondsFromDate(date: Value): Value = divide(date.getTime(), Value.Int(1000L))

/**
 * * Convert seconds to JS Date object. Seconds can be in a number or string format or undefined (will still return a date).
 * * @param seconds
 */
public fun toDateFromSeconds(seconds: Value): Value {
    if (isTrue(seconds)) {
        return Value.from(Value.dateNew(listOf(Value.from(multiply(toJsNumber(seconds), Value.Int(1000L))))))
    }
    return Value.from(Value.dateNew(listOf()))
}

/**
 * * check if a token is expired based on given UTC time in seconds.
 * * @param expiresOn
 */
public fun isTokenExpired(expiresOn: Value, offset: Value): Value {
    // check for access token expiry
    var expirationSec: Value = run {
        val orL = Value.from(toJsNumber(expiresOn))
        if (isTrue(orL)) {
            orL
        } else {
            Value.from(Value.Int(0L))
        }
    }
    val offsetCurrentTimeSec: Value = add(nowSeconds(), offset)
    return Value.from(isGreaterThan(offsetCurrentTimeSec, expirationSec))
}

/**
 * * Checks if a cache entry is expired based on the last updated time and cache retention days.
 * * @param lastUpdatedAt
 * * @param cacheRetentionDays
 * * @returns
 */
public fun isCacheExpired(lastUpdatedAt: Value, cacheRetentionDays: Value): Value {
    val cacheExpirationTimestamp: Value = add(toJsNumber(lastUpdatedAt), multiply(multiply(multiply(multiply(cacheRetentionDays, Value.Int(24L)), Value.Int(60L)), Value.Int(60L)), Value.Int(1000L)))
    return Value.from(isGreaterThan(Value.Int(dateNowMs()), cacheExpirationTimestamp))
}

/**
 * * If the current time is earlier than the time that a token was cached at, we must discard the token
 * * i.e. The system clock was turned back after acquiring the cached token
 * * @param cachedAt
 * * @param offset
 */
public fun wasClockTurnedBack(cachedAt: Value): Value {
    val cachedAtSec: Value = toJsNumber(cachedAt)
    return Value.from(isGreaterThan(cachedAtSec, nowSeconds()))
}

/**
 * * Waits for t number of milliseconds
 * * @param t number
 * * @param value T
 */
public fun delay(t: Value, value: Value): Value = Value.from(Promise.new(listOf(Value.from({ resolve: Value -> setTimeout({ resolve(value) }, t) }))))

public val TIME_UTILS_NS: Value = Value.mapNew()
